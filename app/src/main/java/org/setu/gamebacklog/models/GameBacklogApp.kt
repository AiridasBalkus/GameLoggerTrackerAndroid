package org.setu.gamebacklog.models

import android.app.Application
import timber.log.Timber
import androidx.appcompat.app.AppCompatDelegate

class GameBacklogApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Timber.plant(Timber.DebugTree())
        AppData.initialize(this)
        AppCompatDelegate.setDefaultNightMode(AppData.settings.themeMode.nightMode)
        Timber.i("Game Backlog Tracker started")
    }
}