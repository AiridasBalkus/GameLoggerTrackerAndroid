package org.setu.gamebacklog

import android.content.Context
import org.setu.gamebacklog.models.GameJSONStore
import org.setu.gamebacklog.models.GameStore
import java.io.File

object AppData {

    lateinit var games: GameStore
        private set

    fun initialize(context: Context) {
        val file = File(context.filesDir, "games.json")
        games = GameJSONStore(file)
    }
}