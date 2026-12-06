package org.setu.gamebacklog.views.main

import android.content.Intent
import org.setu.gamebacklog.R
import org.setu.gamebacklog.models.AppData
import org.setu.gamebacklog.models.GameStatus
import org.setu.gamebacklog.views.addedit.AddEditView
import org.setu.gamebacklog.views.gamelist.GameListView
import org.setu.gamebacklog.views.profile.ProfileView
import org.setu.gamebacklog.views.settings.SettingsView
import org.setu.gamebacklog.views.statistics.StatisticsView
import timber.log.Timber

// Main menu Presenter in MVP architecture: calculates backlog summary statistics, loads user profile state, and handles navigation
class MainPresenter(private val view: MainView) {

    // Queries repository for all games, calculates status counts, and passes formatted values to the view
    fun doLoadStats() {
        val games = AppData.games.findAll()
        val playing = games.count { it.status == GameStatus.PLAYING }
        val completed = games.count { it.status == GameStatus.COMPLETED }
        view.showStats(games.size, playing, completed)
        Timber.d("Stats updated: total=${games.size}, playing=$playing, completed=$completed")
    }

    // Navigates to the GameListView activity to show full list of backlog games
    fun doShowGameList() {
        view.startActivity(Intent(view, GameListView::class.java))
    }

    // Navigates to the AddEditView activity to create a new game record
    fun doAddGame() {
        view.startActivity(Intent(view, AddEditView::class.java))
    }

    // Navigates to the StatisticsView activity to display backlog analytics
    fun doShowStatistics() {
        view.startActivity(Intent(view, StatisticsView::class.java))
    }

    // Navigates to the SettingsView activity to manage app options and themes
    fun doShowSettings() {
        view.startActivity(Intent(view, SettingsView::class.java))
    }

    // Navigates to the ProfileView activity to manage user profile and Steam linking
    fun doShowProfile() {
        view.startActivity(Intent(view, ProfileView::class.java))
    }

    // Checks saved Steam linkage settings and instructs view to render profile avatar or default icon
    fun doLoadProfile() {
        val settings = AppData.settings
        if (settings.steamId == null) {
            view.showNoSteamProfile()
        } else {
            view.showSteamProfile(settings.steamName, settings.steamAvatarUrl)
        }
    }

    // Helper method to display a generic 'coming soon' Toast message via the view
    private fun showComingSoon() {
        Timber.d("Placeholder feature tapped")
        view.showMessage(R.string.coming_soon)
    }
}
