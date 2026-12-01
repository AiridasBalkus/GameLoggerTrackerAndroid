package org.setu.gamebacklog.views.gamelist

import org.setu.gamebacklog.models.GameModel

interface GameListener {
    fun onGameClick(game: GameModel)
    fun onGameLongClick(game: GameModel): Boolean

}