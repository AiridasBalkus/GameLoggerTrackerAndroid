package org.setu.gamebacklog.models

import android.content.Context
import java.io.File

object AppData {

    lateinit var games: GameStore
        private set
    lateinit var settings: SettingsStore
        private set
    fun initialize(context: Context) {
        val file = File(context.filesDir, "games.json")
        games = GameJSONStore(file)
        settings = SettingsStore(context)
    }
}