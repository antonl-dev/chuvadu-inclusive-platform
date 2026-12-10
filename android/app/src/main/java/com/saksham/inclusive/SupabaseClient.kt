package com.saksham.inclusive

import android.graphics.BitmapFactory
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
                val meta = userObj.optJSONObject("user_metadata")
                val name = meta?.optString("name")?.takeIf { it.isNotBlank() }
                    ?: email.substringBefore("@").replaceFirstChar { it.uppercase() }
                val roleStr = meta?.optString("role", "customer")?.lowercase() ?: "customer"
                val role = if (roleStr == "creator") UserRole.CREATOR else UserRole.CUSTOMER
                AuthResult.Success(UserAccount(name = name, contact = email.trim(), role = role))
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
                AuthResult.Success(UserAccount(name = name.trim(), contact = email.trim(), role = role))
            } else {
                val msg = json.optString("msg")
                    .ifBlank { json.optString("error_description") }
                    .ifBlank { "Could not create account" }
                AuthResult.Error(msg)
            }
        }.getOrElse { AuthResult.Error("Network error. Check your internet connection.") }
    }

    private fun post(path: String, jsonBody: String): Pair<Int, String> {
        val conn = (URL("$SUPABASE_URL$path").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 7000
            readTimeout = 7000
            setRequestProperty("apikey", SUPABASE_ANON_KEY)
            setRequestProperty("Content-Type", "application/json")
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
