package com.saksham.inclusive

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

object SupabaseAuth {
    suspend fun signInWithEmail(email: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        runCatching {
            val body = JSONObject()
                .put("email", email.trim())
                .put("password", password)
                .toString()
            val (code, resp) = SupabaseClient.post("/auth/v1/token?grant_type=password", body)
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
            val (code, resp) = SupabaseClient.post("/auth/v1/signup", body)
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
}
