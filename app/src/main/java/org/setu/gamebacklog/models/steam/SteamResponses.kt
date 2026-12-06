package org.setu.gamebacklog.models.steam

import com.google.gson.annotations.SerializedName

// Data transfer objects for deserializing Steam Web API JSON responses using Gson

// Response wrapper for ISteamUser/ResolveVanityURL API endpoint
data class VanityResponse(val response: VanityResult = VanityResult())
data class VanityResult(val steamid: String? = null, val success: Int = 0)

// Response wrapper for ISteamUser/GetPlayerSummaries API endpoint
data class PlayerSummariesResponse(val response: PlayerList = PlayerList())
data class PlayerList(val players: List<SteamPlayer> = emptyList())
data class SteamPlayer(
    val steamid: String = "",
    val personaname: String? = null,
    val avatarfull: String? = null
)

// Response wrapper for IPlayerService/GetOwnedGames API endpoint
data class OwnedGamesResponse(val response: OwnedGames = OwnedGames())
data class OwnedGames(
    @SerializedName("game_count") val gameCount: Int? = null,
    val games: List<SteamGame>? = null
)
data class SteamGame(
    val appid: Long = 0L,
    val name: String? = null,
    @SerializedName("playtime_forever") val playtimeForever: Int = 0 // Playtime accumulated in minutes
)
data class AnimatedAvatarResponse(val response: AnimatedAvatarResult = AnimatedAvatarResult())
data class AnimatedAvatarResult(val avatar: AnimatedAvatar? = null)
data class AnimatedAvatar(
    @SerializedName("image_large") val imageLarge: String? = null,
    @SerializedName("image_small") val imageSmall: String? = null
)
