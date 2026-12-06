package org.setu.gamebacklog.views.main

import android.content.Intent
import org.setu.gamebacklog.models.AppData
import org.setu.gamebacklog.R
import org.setu.gamebacklog.models.GameStatus
import org.setu.gamebacklog.views.addedit.AddEditView
import org.setu.gamebacklog.views.gamelist.GameListView
import org.setu.gamebacklog.views.settings.SettingsView
import org.setu.gamebacklog.views.statistics.StatisticsView
import timber.log.Timber

// Main menu Presenter in MVP architecture: calculates backlog summary statistics and handles navigation and UI events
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

    // Placeholder navigation handlers for future Statistics
    fun doShowStatistics() {
        view.startActivity(Intent(view, StatisticsView::class.java))
    }
    fun doShowSettings() {
        view.startActivity(Intent(view, SettingsView::class.java))
    }

    // Placeholder navigation handler for user profile screen
    fun doShowProfile() {
        Timber.d("Profile tapped (placeholder)")
        view.showMessage(R.string.accounts_coming_soon)
    }

    // Helper method to display a generic 'coming soon' Toast message via the view
    private fun showComingSoon() {
        Timber.d("Placeholder feature tapped")
        view.showMessage(R.string.coming_soon)
    }
}
