package org.setu.gamebacklog.models

import androidx.annotation.ColorRes
import org.setu.gamebacklog.R

enum class GameStatus(val label: String, @ColorRes val colorRes: Int) {
    WISHLIST("Wishlist", R.color.status_wishlist),
    BACKLOG("Backlog", R.color.status_backlog),
    PLAYING("Playing", R.color.status_playing),
    COMPLETED("Completed", R.color.status_completed),
    DROPPED("Dropped", R.color.status_dropped)
}