package org.setu.gamebacklog.models

import androidx.appcompat.app.AppCompatDelegate

// App theme options, each mapped to the AppCompat night-mode constant it applies
enum class ThemeMode(val nightMode: Int) {
    LIGHT(AppCompatDelegate.MODE_NIGHT_NO),
    DARK(AppCompatDelegate.MODE_NIGHT_YES),
    SYSTEM(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
}