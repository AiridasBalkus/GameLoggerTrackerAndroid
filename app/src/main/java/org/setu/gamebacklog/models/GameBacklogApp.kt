package org.setu.gamebacklog.models

import android.app.Application
import timber.log.Timber

class GameBacklogApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Timber.plant(Timber.DebugTree())
        AppData.initialize(this)
        Timber.i("Game Backlog Tracker started")
    }
}