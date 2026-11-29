package org.setu.gamebacklog.models

interface GameListener {
    fun onGameClick(game: GameModel)
    fun onGameLongClick(game: GameModel): Boolean

}