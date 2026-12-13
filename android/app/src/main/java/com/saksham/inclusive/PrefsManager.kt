package com.saksham.inclusive

import android.content.Context

class PrefsManager(context: Context) {
    private val prefs = context.getSharedPreferences("chuvadu_prefs", Context.MODE_PRIVATE)

    var themeMode: ThemeMode
        get() = runCatching {
            val raw = prefs.getString("theme_mode", ThemeMode.WARM_ORANGE.name) ?: ThemeMode.WARM_ORANGE.name
            if (raw == "LIGHT") ThemeMode.WARM_ORANGE else ThemeMode.valueOf(raw)
        }.getOrDefault(ThemeMode.WARM_ORANGE)
        set(value) = prefs.edit().putString("theme_mode", value.name).apply()

    var experienceMode: ExperienceMode
        get() = runCatching {
            ExperienceMode.valueOf(
                prefs.getString("experience_mode", ExperienceMode.STANDARD.name) ?: ExperienceMode.STANDARD.name
            )
        }.getOrDefault(ExperienceMode.STANDARD)
        set(value) = prefs.edit().putString("experience_mode", value.name).apply()

    var autoReadEnabled: Boolean
        get() = prefs.getBoolean("auto_read_enabled", true)
        set(value) = prefs.edit().putBoolean("auto_read_enabled", value).apply()

    var fontScale: Float
        get() = prefs.getFloat("font_scale", 1.0f).coerceIn(0.9f, 1.45f)
        set(value) = prefs.edit().putFloat("font_scale", value.coerceIn(0.9f, 1.45f)).apply()

    var savedPostIds: Set<String>
        get() = prefs.getStringSet("saved_post_ids", emptySet())?.toSet() ?: emptySet()
        set(value) = prefs.edit().putStringSet("saved_post_ids", value).apply()

    var likedPostIds: Set<String>
        get() = prefs.getStringSet("liked_post_ids", emptySet())?.toSet() ?: emptySet()
        set(value) = prefs.edit().putStringSet("liked_post_ids", value).apply()

    var registeredWorkshopIds: Set<String>
        get() = prefs.getStringSet("registered_workshop_ids", emptySet())?.toSet() ?: emptySet()
        set(value) = prefs.edit().putStringSet("registered_workshop_ids", value).apply()

    var hasCompletedOnboarding: Boolean
        get() = prefs.getBoolean("has_completed_onboarding", false)
        set(value) = prefs.edit().putBoolean("has_completed_onboarding", value).apply()

    var currentUser: UserAccount
        get() {
            val id = prefs.getString("user_id", "") ?: ""
            val name = prefs.getString("user_name", "Guest") ?: "Guest"
            val contact = prefs.getString("user_contact", "") ?: ""
            val role = runCatching {
                UserRole.valueOf(prefs.getString("user_role", UserRole.GUEST.name) ?: UserRole.GUEST.name)
            }.getOrDefault(UserRole.GUEST)
            return UserAccount(name = name, contact = contact, role = role, id = id)
        }
        set(value) {
            prefs.edit()
                .putString("user_id", value.id)
                .putString("user_name", value.name)
                .putString("user_contact", value.contact)
                .putString("user_role", value.role.name)
                .apply()
        }

    fun signOut() {
        hasCompletedOnboarding = false
        currentUser = UserAccount(name = "Guest", contact = "", role = UserRole.GUEST)
    }

    fun toggleSavedPost(id: String): Set<String> {
        val updated = savedPostIds.toMutableSet()
        if (!updated.add(id)) updated.remove(id)
        savedPostIds = updated
        return updated
    }

    fun toggleLikedPost(id: String): Set<String> {
        val updated = likedPostIds.toMutableSet()
        if (!updated.add(id)) updated.remove(id)
        likedPostIds = updated
        return updated
    }

    fun toggleWorkshopRegistration(id: String): Set<String> {
        val updated = registeredWorkshopIds.toMutableSet()
        if (!updated.add(id)) updated.remove(id)
        registeredWorkshopIds = updated
        return updated
    }
}
