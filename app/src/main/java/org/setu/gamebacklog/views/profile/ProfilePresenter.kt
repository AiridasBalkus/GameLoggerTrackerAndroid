package org.setu.gamebacklog.views.profile

import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import org.setu.gamebacklog.BuildConfig
import org.setu.gamebacklog.R
import org.setu.gamebacklog.models.AppData
import org.setu.gamebacklog.models.steam.SteamApi
import org.setu.gamebacklog.models.steam.SteamImporter
import org.setu.gamebacklog.models.steam.SteamProfileInput
import timber.log.Timber
import java.io.IOException

// Profile Presenter in MVP architecture: handles Steam profile linking, fetching animated avatars, and importing game libraries
class ProfilePresenter(private val view: ProfileView) {

    // Steam API service client initialized with API key from BuildConfig
    private val steamApi = SteamApi(BuildConfig.STEAM_API_KEY)

    init {
        // Initialize view display based on saved Steam linkage state in AppData settings
        val settings = AppData.settings
        if (settings.steamId == null) view.showNotLinked()
        else view.showLinked(settings.steamName, settings.steamAvatarUrl)
    }

    // Parses raw profile input, resolves vanity URL if needed, fetches Steam player info, and saves linked profile
    fun doLinkSteam(rawInput: String) {
        // Check that Steam API key is available in build configuration
        if (BuildConfig.STEAM_API_KEY.isBlank()) {
            view.showMessage(R.string.steam_no_key)
            return
        }
        val input = SteamProfileInput.parse(rawInput)
        if (input is SteamProfileInput.Invalid) {
            view.showInputError(R.string.steam_invalid_input)
            return
        }
        view.showLoading(true)
        view.lifecycleScope.launch {
            try {
                // Resolve vanity URL or use SteamID64 directly
                val steamId = when (input) {
                    is SteamProfileInput.Id -> input.steamId
                    is SteamProfileInput.Vanity -> steamApi.resolveVanityUrl(input.name)
                    SteamProfileInput.Invalid -> null
                }
                val player = steamId?.let { steamApi.getPlayer(it) }
                if (steamId == null || player == null) {
                    view.showInputError(R.string.steam_profile_not_found)
                    return@launch
                }
                // Attempt to fetch animated avatar URL falling back to standard avatar URL
                val avatarUrl = steamApi.getAnimatedAvatarUrl(steamId) ?: player.avatarfull
                AppData.settings.linkSteam(steamId, player.personaname, avatarUrl)
                Timber.i("Steam account linked (animated avatar: ${avatarUrl != player.avatarfull})")
                view.showLinked(player.personaname, avatarUrl)
            } catch (e: IOException) {
                Timber.w(e, "Steam linking failed")
                view.showMessage(R.string.steam_network_error)
            } finally {
                view.showLoading(false)
            }
        }
    }

    // Fetches owned games for linked Steam account and passes them to SteamImporter for repository update
    fun doImportLibrary() {
        val steamId = AppData.settings.steamId ?: return
        view.showLoading(true)
        view.lifecycleScope.launch {
            try {
                val owned = steamApi.getOwnedGames(steamId)
                when {
                    owned == null -> view.showMessage(R.string.steam_private_profile)
                    owned.isEmpty() -> view.showMessage(R.string.steam_empty_library)
                    else -> {
                        val result = SteamImporter.import(AppData.games, owned)
                        Timber.i("Steam library imported: $result")
                        view.showImportResult(result.added, result.updated)
                    }
                }
            } catch (e: IOException) {
                Timber.w(e, "Steam import failed")
                view.showMessage(R.string.steam_network_error)
            } finally {
                view.showLoading(false)
            }
        }
    }

    // Unlinks Steam account in AppData settings and updates view layout
    fun doUnlinkSteam() {
        AppData.settings.unlinkSteam()
        Timber.i("Steam account unlinked")
        view.showNotLinked()
    }

    // Closes profile view activity
    fun doReturn() {
        view.finish()
    }
}
