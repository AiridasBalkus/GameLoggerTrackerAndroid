package org.setu.gamebacklog.models.steam

import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

// Client for making HTTP requests to Steam Web API endpoints on the IO coroutine dispatcher
class SteamApi(private val apiKey: String) {
    // Gson instance for deserializing JSON API response bodies
    private val gson = Gson()

    // Resolves a custom Steam profile URL vanity name into a SteamID64, returning null if not found
    suspend fun resolveVanityUrl(name: String): String? {
        val json = get("ISteamUser/ResolveVanityURL/v1/", mapOf("vanityurl" to name))
        val result = gson.fromJson(json, VanityResponse::class.java).response
        return if (result.success == 1) result.steamid else null
    }

    // Retrieves player summary details (persona name and full avatar URL) for a SteamID64
    suspend fun getPlayer(steamId: String): SteamPlayer? {
        val json = get("ISteamUser/GetPlayerSummaries/v2/", mapOf("steamids" to steamId))
        return gson.fromJson(json, PlayerSummariesResponse::class.java).response.players.firstOrNull()
    }

    // Retrieves list of games owned by a Steam account, or null if game details are set to private
    suspend fun getOwnedGames(steamId: String): List<SteamGame>? {
        val json = get(
            "IPlayerService/GetOwnedGames/v1/",
            mapOf(
                "steamid" to steamId,
                "include_appinfo" to "1",
                "include_played_free_games" to "1"
            )
        )
        val owned = gson.fromJson(json, OwnedGamesResponse::class.java).response
        if (owned.gameCount == null) return null
        return owned.games.orEmpty()
    }

    // Helper method performing HTTP GET requests with query parameters and API key on Dispatchers.IO
    private suspend fun get(path: String, params: Map<String, String>): String =
        withContext(Dispatchers.IO) {
            // Build URL query string with encoded parameter values
            val query = (params + ("key" to apiKey)).entries.joinToString("&") { (k, v) ->
                "$k=${URLEncoder.encode(v, "UTF-8")}"
            }
            val connection = URL("$BASE_URL$path?$query").openConnection() as HttpURLConnection
            connection.connectTimeout = 10_000
            connection.readTimeout = 15_000
            try {
                val code = connection.responseCode
                // Log endpoint call without revealing API key in query string
                Timber.d("Steam $path -> HTTP $code")
                if (code != HttpURLConnection.HTTP_OK) throw IOException("Steam API returned HTTP $code")
                connection.inputStream.bufferedReader().use { it.readText() }
            } finally {
                connection.disconnect()
            }
        }

    companion object {
        // Base URL endpoint for official Steam Web API
        private const val BASE_URL = "https://api.steampowered.com/"
    }
}
