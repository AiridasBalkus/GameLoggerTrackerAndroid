package org.setu.gamebacklog.models

import java.util.concurrent.atomic.AtomicLong
import timber.log.Timber

class GameMemStore : GameStore {
    private val games = ArrayList<GameModel>()
    private val lastId = AtomicLong(0L)

    override fun findAll(): List<GameModel>{
        Timber.d("findAll: ${games.size} games")
        return games
    }
    override fun findOne(id: Long): GameModel? {
        return games.find{g -> g.id == id}
    }
    override fun create(game: GameModel) {
        game.id = lastId.incrementAndGet()
        games.add(game)
        Timber.d("Store created game id=${game.id}")
    }

    override fun update(game: GameModel): Boolean {
        val foundGame = findOne(game.id)
        return if (foundGame != null) {
            foundGame.title = game.title
            foundGame.platform = game.platform
            foundGame.status = game.status
            foundGame.rating = game.rating
            foundGame.playtimeHours = game.playtimeHours
            foundGame.notes = game.notes
            Timber.d("Store updated game id=${game.id}")
            true
        }else{
            Timber.w("Store update: id=${game.id} not found")
            false
        }
    }

    override fun delete(id: Long): Boolean {
        val foundGame = findOne(id)
        return if(foundGame != null){
            games.remove(foundGame)
            Timber.d("Store deleted game id=$id")
            true
        }else{
            Timber.w("Store delete: id=$id not found")
            false
        }
    }
    override fun deleteAll(): Int {
        val count = games.size
        games.clear()
        lastId.set(0L)
        Timber.d("Store deleted all $count games")
        return count
    }
    override fun createAll(newGames: List<GameModel>) {
        newGames.forEach { it.validate() }       // check them all first, so a bad game doesn't leave a half-import
        newGames.forEach { game ->
            game.id = lastId.incrementAndGet()
            games.add(game)
        }
        Timber.d("JSON store created ${newGames.size} games")
    }
}