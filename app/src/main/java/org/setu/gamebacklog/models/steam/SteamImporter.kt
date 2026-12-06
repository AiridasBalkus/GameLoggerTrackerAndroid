package org.setu.gamebacklog.models.steam

import org.setu.gamebacklog.models.GameModel
import org.setu.gamebacklog.models.GameStatus
import org.setu.gamebacklog.models.GameStore

// Data class encapsulating the counts of newly added games and updated playtime entries after an import operation
data class ImportResult(val added: Int, val updated: Int)

// Handles transforming fetched Steam games into backlog GameModel records, adding new items and updating playtime for existing entries
object SteamImporter {

    // Default platform tag assigned to games imported from Steam
    const val STEAM_PLATFORM = "PC (Steam)"

    // Imports a list of Steam games into the GameStore repository, returning an ImportResult summary
    fun import(store: GameStore, steamGames: List<SteamGame>): ImportResult {
        // Build map of existing games in backlog indexed by their Steam AppID
        val alreadyImported = store.findAll()
            .filter { it.steamAppId != null }
            .associateBy { it.steamAppId }

        val newGames = mutableListOf<GameModel>()
        var updated = 0

        steamGames.forEach { steamGame ->
            val title = steamGame.name?.trim().orEmpty()
            if (title.isEmpty()) return@forEach
            // Convert playtime from minutes to total hours
            val hours = steamGame.playtimeForever / 60

            val existing = alreadyImported[steamGame.appid]
            if (existing == null) {
                // Construct new GameModel record for unimported Steam game
                newGames += GameModel(
                    title = title,
                    platform = STEAM_PLATFORM,
                    status = GameStatus.BACKLOG,
                    playtimeHours = hours,
                    coverUri = coverUrl(steamGame.appid),
                    steamAppId = steamGame.appid
                )
            } else if (hours > existing.playtimeHours) {
                // Update playtime on existing game record while preserving user's status, rating, and notes
                store.update(existing.copy(playtimeHours = hours))
                updated++
            }
        }
        // Batch insert newly created game models into repository
        store.createAll(newGames)
        return ImportResult(added = newGames.size, updated = updated)
    }

    // Constructs official Steam CDN cover art header image URL for a given AppID
    fun coverUrl(appId: Long) = "https://cdn.cloudflare.steamstatic.com/steam/apps/$appId/header.jpg"
}
