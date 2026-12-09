package com.saksham.inclusive

import android.content.Context

class PrefsManager(context: Context) {
    private val prefs = context.getSharedPreferences("saksham_prefs", Context.MODE_PRIVATE)

    var highContrast: Boolean
        get() = prefs.getBoolean("high_contrast", false)
        set(value) = prefs.edit().putBoolean("high_contrast", value).apply()

    var simpleView: Boolean
        get() = prefs.getBoolean("simple_view", false)
        set(value) = prefs.edit().putBoolean("simple_view", value).apply()

    var fontScale: Float
        get() = prefs.getFloat("font_scale", 1.0f).coerceIn(0.85f, 1.5f)
        set(value) = prefs.edit().putFloat("font_scale", value.coerceIn(0.85f, 1.5f)).apply()

    var savedIds: Set<String>
        get() = prefs.getStringSet("saved_ids", emptySet())?.toSet() ?: emptySet()
        set(value) = prefs.edit().putStringSet("saved_ids", value).apply()

    fun toggleSaved(id: String): Set<String> {
        val updated = savedIds.toMutableSet()
        if (!updated.add(id)) {
            updated.remove(id)
        }
        savedIds = updated
        return updated
    }
}
