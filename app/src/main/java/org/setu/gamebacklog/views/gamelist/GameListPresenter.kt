package org.setu.gamebacklog.views.gamelist

import android.content.Context
import android.content.Intent
import androidx.core.content.edit
import org.setu.gamebacklog.models.AppData
import org.setu.gamebacklog.R
import org.setu.gamebacklog.models.GameModel
import org.setu.gamebacklog.models.GameStatus
import org.setu.gamebacklog.models.SortOption
import org.setu.gamebacklog.views.addedit.AddEditView
import timber.log.Timber

// Game list Presenter in MVP architecture: holds search, status filter, and sort state, filters game repository, and handles delete logic
class GameListPresenter(private val view: GameListView) {

    // SharedPreferences reference for persisting selected sort option across app sessions
    private val prefs = view.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // Current user search filter query string
    private var searchQuery = ""

    // Current user selected status filter, or null if showing all statuses
    private var statusFilter: GameStatus? = null

    // Currently active sorting criteria loaded from SharedPreferences
    private var sortOption = loadSortOption()

    init {
        // Initialize the view's sort button label text with the loaded sort option
        view.showSortLabel(sortOption)
    }

    // Queries game repository, applies active status filter and search query, sorts items, and updates view state
    fun doRefresh() {
        val allGames = AppData.games.findAll()

        // Filter games matching both selected status chip and search query string
        val games = allGames.filter { game ->
            val matchesStatus = statusFilter == null || game.status == statusFilter
            val matchesSearch = searchQuery.isEmpty() ||
                    game.title.contains(searchQuery, ignoreCase = true) ||
                    game.platform.contains(searchQuery, ignoreCase = true)
            matchesStatus && matchesSearch
        }.sortedWith(sortOption.comparator)

        // Pass filtered and sorted games list to view along with library empty state flag
        view.showGames(games, libraryEmpty = allGames.isEmpty())
        Timber.d("Showing ${games.size}/${allGames.size} games, filter=$statusFilter, query='$searchQuery', sort=$sortOption")
    }

    // Updates active search query filter string and triggers list refresh
    fun doSearch(query: String) {
        searchQuery = query.trim()
        doRefresh()
    }

    // Updates active status filter selection and triggers list refresh
    fun doFilter(status: GameStatus?) {
        statusFilter = status
        doRefresh()
    }

    // Requests view to open sorting options popup menu
    fun doOpenSortMenu() {
        view.showSortMenu(sortOption)
    }

    // Persists selected sort option to SharedPreferences, updates button label, and refreshes list
    fun doSort(option: SortOption) {
        sortOption = option
        prefs.edit { putString(KEY_SORT, option.name) }
        view.showSortLabel(option)
        doRefresh()
        Timber.d("Sort changed to $option")
    }

    // Launches AddEditView activity to create a new game record
    fun doAddGame() {
        view.startActivity(Intent(view, AddEditView::class.java))
    }

    // Launches AddEditView activity in edit mode for the selected game record
    fun doEditGame(game: GameModel) {
        val intent = Intent(view, AddEditView::class.java)
        intent.putExtra(AddEditView.EXTRA_GAME_ID, game.id)
        view.startActivity(intent)
        Timber.d("Editing game id=${game.id}")
    }

    // Triggers deletion confirmation dialog prompt in view for chosen game
    fun doRequestDelete(game: GameModel) {
        view.showDeleteConfirmation(game)
    }

    // Deletes selected game from AppData repository and notifies view with status message
    fun doDelete(game: GameModel) {
        if (AppData.games.delete(game.id)) {
            Timber.i("Deleted game id=${game.id}")
            view.showMessage(view.getString(R.string.game_deleted, game.title))
            doRefresh()
        } else {
            Timber.w("Delete failed, id=${game.id} not found")
            view.showMessage(R.string.game_not_found)
        }
    }

    // Logs deletion cancellation action
    fun doCancelDelete(game: GameModel) {
        Timber.d("Delete cancelled id=${game.id}")
    }

    // Finishes activity view and returns to previous screen
    fun doReturn() {
        view.finish()
    }

    // Loads saved sort option from SharedPreferences, defaulting to RECENT if not saved
    private fun loadSortOption(): SortOption {
        val saved = prefs.getString(KEY_SORT, null)
        return SortOption.entries.firstOrNull { it.name == saved } ?: SortOption.RECENT
    }

    companion object {
        // Preference file name and key constant for sort option storage
        private const val PREFS_NAME = "game_list_prefs"
        private const val KEY_SORT = "sort_option"
    }
}
