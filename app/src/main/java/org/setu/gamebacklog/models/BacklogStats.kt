package org.setu.gamebacklog.models

// Summary numbers for the statistics screen, calculated from the full game list
data class BacklogStats(
    val total: Int,
    val countByStatus: Map<GameStatus, Int>,
    val totalHours: Int,
    val averageRating: Double?,   // null when no game has been rated yet
    val completionPercent: Int
) {
    companion object {
        fun from(games: List<GameModel>): BacklogStats {
            val counts = GameStatus.entries.associateWith { status ->
                games.count { it.status == status }
            }
            // Rating 0 means "not rated", so it's left out of the average
            val rated = games.filter { it.rating > 0 }
            // Wishlist games aren't owned yet, so they don't count against completion
            val owned = games.size - (counts[GameStatus.WISHLIST] ?: 0)
            val completed = counts[GameStatus.COMPLETED] ?: 0

            return BacklogStats(
                total = games.size,
                countByStatus = counts,
                totalHours = games.sumOf { it.playtimeHours },
                averageRating = if (rated.isEmpty()) null else rated.map { it.rating }.average(),
                completionPercent = if (owned == 0) 0 else completed * 100 / owned
            )
        }
    }
}