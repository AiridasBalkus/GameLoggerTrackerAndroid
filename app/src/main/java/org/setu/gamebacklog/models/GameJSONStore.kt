package org.setu.gamebacklog.models

import com.google.gson.GsonBuilder
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import timber.log.Timber
import java.io.File
import java.util.concurrent.atomic.AtomicLong

class GameJSONStore(private val file: File) : GameStore {
    private val games = ArrayList<GameModel>()
    private val lastId = AtomicLong(0L)

    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()
    init {
        load()
    }
    override fun findAll(): List<GameModel> {
        return games
    }

    override fun findOne(id: Long): GameModel? {
        return games.find { g -> g.id == id }
    }

    override fun create(game: GameModel) {
        game.validate()
        game.id = lastId.incrementAndGet()
        games.add(game)
        save()
        Timber.d("JSON store created game id=${game.id}")
    }
    override fun update(game: GameModel): Boolean {
        game.validate()
        val foundGame = findOne(game.id)
        return if (foundGame != null) {
            foundGame.title = game.title
            foundGame.platform = game.platform
            foundGame.status = game.status
            foundGame.rating = game.rating
            foundGame.playtimeHours = game.playtimeHours
            foundGame.notes = game.notes
            foundGame.coverUri = game.coverUri
            save()
            Timber.d("JSON store updated game id=${game.id}")
            true
        } else {
            Timber.w("JSON store update: id=${game.id} not found")
            false
        }
    }

    override fun delete(id: Long): Boolean {
        val foundGame = findOne(id)
        return if (foundGame != null) {
            games.remove(foundGame)
            save()
            Timber.d("JSON store deleted game id=$id")
            true
        } else {
            Timber.w("JSON store delete: id=$id not found")
            false
        }
    }
    override fun deleteAll(): Int {
        val count = games.size
        games.clear()
        lastId.set(0L)
        save()
        Timber.d("JSON store deleted all $count games")
        return count
    }

    private fun load() {
        if (!file.exists()) {
            Timber.i("No saved games file yet, starting empty")
            return
        }
        try {
            val type = object : TypeToken<ArrayList<GameModel>>() {}.type
            val loaded: ArrayList<GameModel> =
                gson.fromJson(file.readText(), type) ?: arrayListOf()

            games.clear()
            games.addAll(loaded)
            lastId.set(games.maxOfOrNull { it.id } ?: 0L)
            Timber.i("Loaded ${games.size} games from ${file.name}")
        } catch (e: JsonSyntaxException) {
            Timber.e(e, "games.json is corrupted, starting with an empty list")
        }
    }

    private fun save() {
        file.parentFile?.mkdirs()
        file.writeText(gson.toJson(games))
        Timber.d("Saved ${games.size} games to ${file.name}")
    }
    override fun createAll(newGames: List<GameModel>) {
        newGames.forEach { it.validate() }       // check them all first, so a bad game doesn't leave a half-import
        newGames.forEach { game ->
            game.id = lastId.incrementAndGet()
            games.add(game)
        }
        save()                                   // one file write instead of one per game
        Timber.d("JSON store created ${newGames.size} games")
    }
}
