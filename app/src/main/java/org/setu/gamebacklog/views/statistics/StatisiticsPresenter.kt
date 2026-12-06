package org.setu.gamebacklog.views.statistics

import org.setu.gamebacklog.models.AppData
import org.setu.gamebacklog.models.BacklogStats
import timber.log.Timber

// Statistics Presenter in MVP architecture: loads games from repository, computes backlog statistics, and updates view state
class StatisticsPresenter(private val view: StatisticsView) {

    // Calculates summary statistics from repository games or instructs view to render empty state layout
    fun doLoadStats() {
        val games = AppData.games.findAll()
        if (games.isEmpty()) {
            Timber.d("Statistics: no games, showing empty state")
            view.showEmpty()
            return
        }
        val stats = BacklogStats.from(games)
        Timber.d("Statistics: $stats")
        view.showStats(stats)
    }

    // Finishes statistics view activity
    fun doReturn() {
        view.finish()
    }
}
