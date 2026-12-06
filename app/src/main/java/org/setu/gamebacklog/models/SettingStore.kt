package org.setu.gamebacklog.models

import android.content.Context
import androidx.core.content.edit

// Persists user settings (currently the theme) in SharedPreferences
class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val steamId: String? get() = prefs.getString(KEY_STEAM_ID, null)
    val steamName: String? get() = prefs.getString(KEY_STEAM_NAME, null)
    val steamAvatarUrl: String? get() = prefs.getString(KEY_STEAM_AVATAR, null)

    fun linkSteam(id: String, name: String?, avatarUrl: String?) = prefs.edit {
        putString(KEY_STEAM_ID, id)
        putString(KEY_STEAM_NAME, name)
        putString(KEY_STEAM_AVATAR, avatarUrl)
    }

    fun unlinkSteam() = prefs.edit {
        remove(KEY_STEAM_ID)
        remove(KEY_STEAM_NAME)
        remove(KEY_STEAM_AVATAR)
    }

    var themeMode: ThemeMode
        get() {
            val saved = prefs.getString(KEY_THEME, null)
            return ThemeMode.entries.firstOrNull { it.name == saved } ?: ThemeMode.SYSTEM
        }
        set(value) = prefs.edit { putString(KEY_THEME, value.name) }

    companion object {
        private const val PREFS_NAME = "settings_prefs"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_STEAM_ID = "steam_id"
        private const val KEY_STEAM_NAME = "steam_name"
        private const val KEY_STEAM_AVATAR = "steam_avatar"
    }
}