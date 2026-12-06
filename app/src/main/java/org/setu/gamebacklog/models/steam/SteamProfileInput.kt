package org.setu.gamebacklog.models.steam

// Sealed interface representing parsed Steam profile input types: explicit SteamID64, custom vanity name, or invalid input
sealed interface SteamProfileInput {
    // Represents a direct 17-digit SteamID64
    data class Id(val steamId: String) : SteamProfileInput
    // Represents a custom vanity profile name or custom vanity URL string
    data class Vanity(val name: String) : SteamProfileInput
    // Represents an unrecognized or invalid profile input string
    data object Invalid : SteamProfileInput

    companion object {
        // Regular expressions for matching SteamID64, profile URLs, custom vanity URLs, and vanity names
        private val ID = Regex("""^\d{17}$""")
        private val PROFILES_URL = Regex("""steamcommunity\.com/profiles/(\d{17})""")
        private val ID_URL = Regex("""steamcommunity\.com/id/([^/?#]+)""")
        private val VANITY = Regex("""^[A-Za-z0-9_-]{2,32}$""")

        // Parses a raw input string into a structured SteamProfileInput type
        fun parse(raw: String): SteamProfileInput {
            val input = raw.trim()
            PROFILES_URL.find(input)?.let { return Id(it.groupValues[1]) }
            ID_URL.find(input)?.let { return Vanity(it.groupValues[1]) }
            if (ID.matches(input)) return Id(input)
            if (VANITY.matches(input)) return Vanity(input)
            return Invalid
        }
    }
}
