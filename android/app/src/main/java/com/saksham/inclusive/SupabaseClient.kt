package com.saksham.inclusive

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

sealed class AuthResult {
    data class Success(val account: UserAccount) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

data class PlatformData(
    val creators: List<CreatorProfile>,
    val posts: List<ShowcasePost>,
    val workshops: List<WorkshopItem>
)

object SupabaseClient {
    private const val SUPABASE_URL = "https://zxntflvkycbvnrmyoaqm.supabase.co"
    private const val SUPABASE_ANON_KEY =
        "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Inp4bnRmbHZreWNidm5ybXlvYXFtIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTY5MTcwMDQsImV4cCI6MjExMjQ5MzAwNH0.Paynb0o80P7575TUoHjWWwR9VZxnF25LBv8M2PIRnpI"

    private val avatarCache = ConcurrentHashMap<String, ImageBitmap>()

    suspend fun loadAvatar(url: String): ImageBitmap? {
        if (url.isBlank()) return null
        avatarCache[url]?.let { return it }
        return withContext(Dispatchers.IO) {
            runCatching {
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 5000
                    readTimeout = 5000
                }
                conn.inputStream.use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            }.getOrNull()?.also { bmp ->
                avatarCache[url] = bmp
            }
        }
    }

    suspend fun fetchPlatformData(): PlatformData? = withContext(Dispatchers.IO) {
        runCatching {
            val profilesJson = JSONArray(get("/rest/v1/profiles?select=*,offerings(*)"))
            val postsJson = JSONArray(get("/rest/v1/showcase_posts?select=*"))
            val workshopsJson = JSONArray(get("/rest/v1/workshops?select=*"))

            val palette = listOf(0xFF0EA5E9L, 0xFF10B981L, 0xFFF59E0BL, 0xFF8B5CF6L)
            val creators = buildList {
                for (i in 0 until profilesJson.length()) {
                    val obj = profilesJson.getJSONObject(i)
                    val name = obj.getString("name")
                    val initials = name.split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .joinToString("") { it.first().uppercase() }

                    val offeringsArr = obj.optJSONArray("offerings") ?: JSONArray()
                    val offerings = buildList {
                        for (j in 0 until offeringsArr.length()) {
                            val o = offeringsArr.getJSONObject(j)
                            add(
                                Offering(
                                    id = o.getString("id"),
                                    title = o.getString("title"),
                                    type = o.getString("offering_type"),
                                    priceLabel = o.getString("price_label"),
                                    description = o.getString("description")
                                )
                            )
                        }
                    }

                    add(
                        CreatorProfile(
                            id = obj.getString("id"),
                            name = name,
                            handle = obj.getString("handle"),
                            role = obj.getString("role"),
                            location = obj.getString("location"),
                            bio = obj.getString("bio"),
                            skills = obj.optJSONArray("skills").toStringList(),
                            accessibilityTags = obj.optJSONArray("accessibility_tags").toStringList(),
                            initials = initials,
                            avatarColorHex = palette[i % palette.size],
                            avatarUrl = obj.optString("avatar_url", ""),
                            offerings = offerings
                        )
                    )
                }
            }

            val posts = buildList {
                for (i in 0 until postsJson.length()) {
                    val obj = postsJson.getJSONObject(i)
                    add(
                        ShowcasePost(
                            id = obj.getString("id"),
                            creatorId = obj.getString("creator_id"),
                            title = obj.getString("title"),
                            caption = obj.getString("caption"),
                            categoryTag = obj.getString("category_tag"),
                            audioDescription = obj.getString("audio_description"),
                            videoUrl = obj.getString("video_url"),
                            likesCount = obj.optInt("likes_count", 0),
                            durationLabel = "0:10"
                        )
                    )
                }
            }

            val workshops = buildList {
                for (i in 0 until workshopsJson.length()) {
                    val obj = workshopsJson.getJSONObject(i)
                    add(
                        WorkshopItem(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            hostName = obj.getString("host_name"),
                            creatorId = obj.optString("creator_id", ""),
                            dateLabel = obj.getString("date_label"),
                            format = obj.getString("format"),
                            summary = obj.getString("summary"),
                            isFree = obj.optBoolean("is_free", true)
                        )
                    )
                }
            }

            if (creators.isEmpty()) null else PlatformData(creators, posts, workshops)
        }.getOrNull()
    }

    suspend fun signInWithEmail(email: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        runCatching {
            val body = JSONObject()
                .put("email", email.trim())
                .put("password", password)
                .toString()
            val (code, resp) = post("/auth/v1/token?grant_type=password", body)
            val json = JSONObject(resp)
            if (code in 200..299 && json.has("access_token")) {
                val userObj = json.getJSONObject("user")
                val userId = userObj.optString("id", "")
                val meta = userObj.optJSONObject("user_metadata")
                val name = meta?.optString("name")?.takeIf { it.isNotBlank() }
                    ?: email.substringBefore("@").replaceFirstChar { it.uppercase() }
                val roleStr = meta?.optString("role", "customer")?.lowercase() ?: "customer"
                val role = if (roleStr == "creator") UserRole.CREATOR else UserRole.CUSTOMER
                AuthResult.Success(UserAccount(name = name, contact = email.trim(), role = role, id = userId))
            } else {
                val msg = json.optString("error_description")
                    .ifBlank { json.optString("msg") }
                    .ifBlank { "Invalid email or password" }
                AuthResult.Error(msg)
            }
        }.getOrElse { AuthResult.Error("Network error. Check your internet connection.") }
    }

    suspend fun signUpWithEmail(
        name: String,
        email: String,
        password: String,
        role: UserRole
    ): AuthResult = withContext(Dispatchers.IO) {
        runCatching {
            val meta = JSONObject()
                .put("name", name.trim())
                .put("role", if (role == UserRole.CREATOR) "creator" else "customer")
            val body = JSONObject()
                .put("email", email.trim())
                .put("password", password)
                .put("data", meta)
                .toString()
            val (code, resp) = post("/auth/v1/signup", body)
            val json = JSONObject(resp)
            if (code in 200..299) {
                val userId = json.optJSONObject("user")?.optString("id", "") ?: json.optString("id", "")
                AuthResult.Success(UserAccount(name = name.trim(), contact = email.trim(), role = role, id = userId))
            } else {
                val msg = json.optString("msg")
                    .ifBlank { json.optString("error_description") }
                    .ifBlank { "Could not create account" }
                AuthResult.Error(msg)
            }
        }.getOrElse { AuthResult.Error("Network error. Check your internet connection.") }
    }

    suspend fun uploadShowcaseVideo(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return@runCatching null
            val fileName = "vid_${System.currentTimeMillis()}.mp4"
            val conn = (URL("$SUPABASE_URL/storage/v1/object/showcase-videos/$fileName").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 20000
                readTimeout = 30000
                setRequestProperty("apikey", SUPABASE_ANON_KEY)
                setRequestProperty("Authorization", "Bearer $SUPABASE_ANON_KEY")
                setRequestProperty("Content-Type", "video/mp4")
                setRequestProperty("x-upsert", "true")
            }
            conn.outputStream.use { it.write(bytes) }
            if (conn.responseCode in 200..299) {
                "$SUPABASE_URL/storage/v1/object/public/showcase-videos/$fileName"
            } else {
                null
            }
        }.getOrNull()
    }

    suspend fun createShowcasePost(
        user: UserAccount,
        title: String,
        caption: String,
        categoryTag: String,
        audioDescription: String,
        videoUrl: String
    ): Result<Pair<CreatorProfile, ShowcasePost>> = withContext(Dispatchers.IO) {
        runCatching {
            val creatorId = user.id.ifBlank { java.util.UUID.randomUUID().toString() }
            val handle = "@" + user.name.lowercase().replace(Regex("[^a-z0-9]"), "_").take(18)

            // Ensure creator profile exists in Supabase
            val profileBody = JSONObject()
                .put("id", creatorId)
                .put("name", user.name)
                .put("handle", handle)
                .put("role", "Creator on Chuvadu")
                .put("location", "India")
                .put("bio", "Sharing skills, crafts, and inclusive stories on Chuvadu.")
                .put("skills", JSONArray().put(categoryTag))
                .put("accessibility_tags", JSONArray().put("Community Creator"))
                .toString()

            post("/rest/v1/profiles?on_conflict=id", profileBody, prefer = "resolution=merge-duplicates,return=representation")

            val postBody = JSONObject()
                .put("creator_id", creatorId)
                .put("title", title.trim())
                .put("caption", caption.trim())
                .put("category_tag", categoryTag)
                .put("audio_description", audioDescription.ifBlank { caption.trim() })
                .put("video_url", videoUrl.trim())
                .put("likes_count", 0)
                .toString()

            val (code, resp) = post("/rest/v1/showcase_posts", postBody, prefer = "return=representation")
            if (code !in 200..299) {
                error("Could not publish post ($code)")
            }

            val inserted = JSONArray(resp).getJSONObject(0)
            val initials = user.name.split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") { it.first().uppercase() }
                .ifBlank { "C" }

            val creator = ChuvaduRepository.creatorById(creatorId) ?: CreatorProfile(
                id = creatorId,
                name = user.name,
                handle = handle,
                role = "Creator on Chuvadu",
                location = "India",
                bio = "Sharing skills, crafts, and inclusive stories on Chuvadu.",
                skills = listOf(categoryTag),
                accessibilityTags = listOf("Community Creator"),
                initials = initials,
                avatarColorHex = 0xFF0EA5E9L,
                offerings = emptyList()
            )

            val newPost = ShowcasePost(
                id = inserted.getString("id"),
                creatorId = creatorId,
                title = inserted.getString("title"),
                caption = inserted.getString("caption"),
                categoryTag = inserted.getString("category_tag"),
                audioDescription = inserted.getString("audio_description"),
                videoUrl = inserted.getString("video_url"),
                likesCount = 0,
                durationLabel = "0:10"
            )

            creator to newPost
        }
    }

    suspend fun deleteShowcasePost(postId: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL("$SUPABASE_URL/rest/v1/showcase_posts?id=eq.$postId").openConnection() as HttpURLConnection).apply {
                requestMethod = "DELETE"
                connectTimeout = 6000
                readTimeout = 6000
                setRequestProperty("apikey", SUPABASE_ANON_KEY)
                setRequestProperty("Authorization", "Bearer $SUPABASE_ANON_KEY")
            }
            conn.responseCode in 200..299
        }.getOrDefault(false)
    }

    private fun post(path: String, jsonBody: String, prefer: String? = null): Pair<Int, String> {
        val conn = (URL("$SUPABASE_URL$path").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 7000
            readTimeout = 7000
            setRequestProperty("apikey", SUPABASE_ANON_KEY)
            setRequestProperty("Authorization", "Bearer $SUPABASE_ANON_KEY")
            setRequestProperty("Content-Type", "application/json")
            if (prefer != null) setRequestProperty("Prefer", prefer)
        }
        conn.outputStream.use { it.write(jsonBody.toByteArray()) }
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        return code to text
    }

    private fun get(path: String): String {
        val conn = (URL("$SUPABASE_URL$path").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 6000
            readTimeout = 6000
            setRequestProperty("apikey", SUPABASE_ANON_KEY)
            setRequestProperty("Authorization", "Bearer $SUPABASE_ANON_KEY")
        }
        return conn.inputStream.bufferedReader().use { it.readText() }
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) add(optString(i))
        }
    }
}
