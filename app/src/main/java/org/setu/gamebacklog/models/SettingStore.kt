package org.setu.gamebacklog.models

import android.content.Context
import androidx.core.content.edit

// Persists user settings (currently the theme) in SharedPreferences
class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var themeMode: ThemeMode
        get() {
            val saved = prefs.getString(KEY_THEME, null)
            return ThemeMode.entries.firstOrNull { it.name == saved } ?: ThemeMode.SYSTEM
        }
        set(value) = prefs.edit { putString(KEY_THEME, value.name) }

    companion object {
        private const val PREFS_NAME = "settings_prefs"
        private const val KEY_THEME = "theme_mode"
    }
}