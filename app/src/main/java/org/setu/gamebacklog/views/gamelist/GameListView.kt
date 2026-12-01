package org.setu.gamebacklog.views.gamelist

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import org.setu.gamebacklog.views.addedit.AddEditView
import org.setu.gamebacklog.models.AppData
import org.setu.gamebacklog.R
import org.setu.gamebacklog.models.GameModel
import org.setu.gamebacklog.models.GameStatus
import org.setu.gamebacklog.models.SortOption
import timber.log.Timber

// Activity displaying the list of games with search, status filtering, and sorting
class GameListView : AppCompatActivity(), GameListener {

    private lateinit var adapter: GameAdapter
    private lateinit var emptyText: TextView
    private var searchQuery = ""
    private var statusFilter: GameStatus? = null
    private lateinit var prefs: SharedPreferences
    private lateinit var sortButton: Button
    private var sortOption = SortOption.RECENT

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_list)

        // Initialize views and preferences
        emptyText = findViewById(R.id.emptyText)
        prefs = getSharedPreferences("game_list_prefs", MODE_PRIVATE)
        sortOption = loadSortOption()

        // Set up RecyclerView adapter and layout manager
        adapter = GameAdapter(games = AppData.games.findAll(), listener = this)

        val recyclerView = findViewById<RecyclerView>(R.id.gamesRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Return button listener
        findViewById<Button>(R.id.returnButton).setOnClickListener {
            finish()
        }

        // Add game button listener
        findViewById<Button>(R.id.listAddButton).setOnClickListener {
            startActivity(Intent(this, AddEditView::class.java))
        }

        // Search input text change listener
        findViewById<TextInputEditText>(R.id.searchInput).doAfterTextChanged { text ->
            searchQuery = text?.toString()?.trim().orEmpty()
            refreshList()
        }

        // Filter chips selection listener
        findViewById<ChipGroup>(R.id.filterChips).setOnCheckedStateChangeListener { _, checkedIds ->
            statusFilter = when (checkedIds.firstOrNull()) {
                R.id.chipPlaying -> GameStatus.PLAYING
                R.id.chipBacklog -> GameStatus.BACKLOG
                R.id.chipCompleted -> GameStatus.COMPLETED
                R.id.chipWishlist -> GameStatus.WISHLIST
                R.id.chipDropped -> GameStatus.DROPPED
                else -> null
            }
            refreshList()
        }
        // Sort button configuration
        sortButton = findViewById(R.id.sortButton)
        sortButton.setOnClickListener { showSortMenu() }
        updateSortButtonLabel()

        // Calls list load on start
        refreshList()
    }

    // Handles game tap to edit
    override fun onGameClick(game: GameModel) = editGame(game)

    // Handles game long-press to delete
    override fun onGameLongClick(game: GameModel): Boolean {
        confirmDelete(game)
        return true
    }

    override fun onResume() {
        super.onResume()
        // Refresh list on resume
        if (::adapter.isInitialized) {
            refreshList()
        }
    }

    // Filters, sorts, and updates the displayed list of games
    private fun refreshList() {
        val allGames = AppData.games.findAll()

        val games = allGames.filter { game ->
            val matchesStatus = statusFilter == null || game.status == statusFilter
            val matchesSearch = searchQuery.isEmpty() ||
                    game.title.contains(searchQuery, ignoreCase = true) ||
                    game.platform.contains(searchQuery, ignoreCase = true)
            matchesStatus && matchesSearch
        }.sortedWith(sortOption.comparator)

        adapter.updateGames(games)

        // Toggle empty text view visibility
        emptyText.visibility = if (games.isEmpty()) View.VISIBLE else View.GONE
        emptyText.setText(if (allGames.isEmpty()) R.string.empty_list else R.string.no_matches)
        Timber.d("Showing ${games.size}/${allGames.size} games, filter=$statusFilter, query='$searchQuery', sort=$sortOption")
    }

    // Opens edit screen for selected game
    private fun editGame(game: GameModel) {
        val intent = Intent(this, AddEditView::class.java)
        intent.putExtra("id", game.id)
        startActivity(intent)
        Timber.d("Editing game id=${game.id}")
    }

    // Shows confirmation dialog before deleting game
    private fun confirmDelete(game: GameModel) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_dialog_title)
            .setMessage(getString(R.string.delete_dialog_message, game.title))
            .setPositiveButton(R.string.delete) { _, _ ->
                deleteGame(game)
            }
            .setNegativeButton(R.string.cancel) { _, _ -> Timber.d("Delete cancelled id=${game.id}") }
            .show()
    }

    // Removes game from storage and refreshes list
    private fun deleteGame(game: GameModel) {
        if (AppData.games.delete(game.id)) {
            refreshList()
            Toast.makeText(this, getString(R.string.game_deleted, game.title), Toast.LENGTH_SHORT).show()
            Timber.i("Deleted game id=${game.id}")
        } else {
            Toast.makeText(this, R.string.game_not_found, Toast.LENGTH_SHORT).show()
            Timber.w("Delete failed, id=${game.id} not found")
        }
    }

    // Shows popup menu for sorting options
    private fun showSortMenu() {
        val popup = PopupMenu(this, sortButton)
        popup.menuInflater.inflate(R.menu.menu_sort, popup.menu)

        // Set checked item in popup menu based on current sort option
        val checkedId = when (sortOption) {
            SortOption.TITLE -> R.id.sortTitle
            SortOption.RATING -> R.id.sortRating
            SortOption.PLAYTIME -> R.id.sortPlaytime
            SortOption.RECENT -> R.id.sortRecent
        }
        popup.menu.findItem(checkedId).isChecked = true

        popup.setOnMenuItemClickListener { item ->
            val selected = when (item.itemId) {
                R.id.sortTitle -> SortOption.TITLE
                R.id.sortRating -> SortOption.RATING
                R.id.sortPlaytime -> SortOption.PLAYTIME
                R.id.sortRecent -> SortOption.RECENT
                else -> return@setOnMenuItemClickListener false
            }
            setSortOption(selected)
            true
        }
        popup.show()
    }

    // Updates active sort option and saves to preferences
    private fun setSortOption(option: SortOption) {
        sortOption = option
        prefs.edit { putString(KEY_SORT, option.name) }
        updateSortButtonLabel()
        refreshList()
        Timber.d("Sort changed to $option")
    }

    // Loads saved sort option from preferences
    private fun loadSortOption(): SortOption {
        val saved = prefs.getString(KEY_SORT, null)
        return SortOption.entries.firstOrNull { it.name == saved } ?: SortOption.RECENT
    }

    // Updates label text on sort button
    private fun updateSortButtonLabel() {
        sortButton.text = getString(R.string.sort_button_label, getString(sortOption.labelRes))
    }

    companion object {
        private const val KEY_SORT = "sort_option"
    }
}
