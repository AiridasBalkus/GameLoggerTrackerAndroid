package org.setu.gamebacklog.models

data class GameModel (
    var id: Long = 0L,
    var title: String = "",
    var platform: String = "",
    var status: GameStatus = GameStatus.BACKLOG,
    var rating: Int = 0,
    var playtimeHours: Int = 0,
    var notes: String = "",
    var coverUri: String? = null,
    var steamAppId: Long? = null
) {
    fun validate() {
        require(title.isNotBlank()) { "Title must not be empty." }
        require(rating in 0..5) { "Rating must be between 0 and 5." }
        require(playtimeHours >= 0) { "Playtime can't be negative." }
    }
}