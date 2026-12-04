package org.setu.gamebacklog.views.settings

import androidx.appcompat.app.AppCompatDelegate
import org.setu.gamebacklog.R
import org.setu.gamebacklog.models.AppData
import org.setu.gamebacklog.models.ThemeMode
import timber.log.Timber

// Settings Presenter in MVP architecture: manages app theme preferences, dynamic night mode switching, and backlog data reset actions
class SettingsPresenter(private val view: SettingsView) {

    init {
        // Initialize view UI with currently active theme mode stored in AppData settings
        view.showTheme(AppData.settings.themeMode)
    }

    // Queries game repository count and updates view counter display
    fun doLoadGameCount() {
        view.showGameCount(AppData.games.findAll().size)
    }

    // Updates saved theme preference in AppData settings and applies default night mode across the application
    fun doSetTheme(mode: ThemeMode) {
        if (mode == AppData.settings.themeMode) return
        AppData.settings.themeMode = mode
        AppCompatDelegate.setDefaultNightMode(mode.nightMode)
        Timber.i("Theme changed to $mode")
    }

    // Requests view to display confirmation dialog before wiping all game records from backlog
    fun doRequestDeleteAll() {
        val count = AppData.games.findAll().size
        if (count == 0) {
            view.showMessage(R.string.nothing_to_delete)
            return
        }
        view.showDeleteAllConfirmation(count)
    }

    // Wipes all game records from repository and updates view with deletion summary and zero counter
    fun doDeleteAll() {
        val deleted = AppData.games.deleteAll()
        Timber.i("Deleted all games ($deleted)")
        view.showAllDeleted(deleted)
        view.showGameCount(0)
    }

    // Logs deletion cancellation action
    fun doCancelDeleteAll() {
        Timber.d("Delete all cancelled")
    }

    // Closes settings view activity
    fun doReturn() {
        view.finish()
    }
}
