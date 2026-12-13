package com.saksham.inclusive

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

object SupabaseStorage {
    suspend fun uploadShowcaseVideo(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return@runCatching null
            val fileName = "vid_${System.currentTimeMillis()}.mp4"
            val url = "${SupabaseClient.SUPABASE_URL}/storage/v1/object/showcase-videos/$fileName"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 20000
                readTimeout = 30000
                setRequestProperty("apikey", SupabaseClient.SUPABASE_ANON_KEY)
                setRequestProperty("Authorization", "Bearer ${SupabaseClient.SUPABASE_ANON_KEY}")
                setRequestProperty("Content-Type", "video/mp4")
                setRequestProperty("x-upsert", "true")
            }
            conn.outputStream.use { it.write(bytes) }
            if (conn.responseCode in 200..299) {
                "${SupabaseClient.SUPABASE_URL}/storage/v1/object/public/showcase-videos/$fileName"
            } else {
                null
            }
        }.getOrNull()
    }

    suspend fun uploadAvatarImage(context: Context, uri: Uri, userId: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return@runCatching null
            val fileName = "${userId.ifBlank { "user_${System.currentTimeMillis()}" }}.jpg"
            val url = "${SupabaseClient.SUPABASE_URL}/storage/v1/object/avatars/$fileName"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 15000
                readTimeout = 20000
                setRequestProperty("apikey", SupabaseClient.SUPABASE_ANON_KEY)
                setRequestProperty("Authorization", "Bearer ${SupabaseClient.SUPABASE_ANON_KEY}")
                setRequestProperty("Content-Type", "image/jpeg")
                setRequestProperty("x-upsert", "true")
            }
            conn.outputStream.use { it.write(bytes) }
            if (conn.responseCode in 200..299) {
                SupabaseClient.clearAvatarCache()
                "${SupabaseClient.SUPABASE_URL}/storage/v1/object/public/avatars/$fileName?t=${System.currentTimeMillis()}"
            } else {
                null
            }
        }.getOrNull()
    }
}
