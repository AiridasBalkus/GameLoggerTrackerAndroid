package org.setu.gamebacklog.views.statistics

import org.setu.gamebacklog.models.AppData
import org.setu.gamebacklog.models.BacklogStats
import timber.log.Timber

// Statistics Presenter: loads the games, calculates the stats and decides between stats and empty state
class StatisticsPresenter(private val view: StatisticsView) {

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

    fun doReturn() {
        view.finish()
    }
}