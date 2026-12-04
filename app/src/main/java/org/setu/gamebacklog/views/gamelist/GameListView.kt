package org.setu.gamebacklog.views.gamelist

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.StringRes
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import org.setu.gamebacklog.R
import org.setu.gamebacklog.models.GameModel
import org.setu.gamebacklog.models.GameStatus
import org.setu.gamebacklog.models.SortOption
import com.google.android.material.appbar.MaterialToolbar

// Game list View activity in MVP architecture: binds UI controls, delegates search/filter/sort events to GameListPresenter, and renders game adapter items
class GameListView : AppCompatActivity(), GameListener {

    // Reference to presenter handling business logic and state for game list
    private lateinit var presenter: GameListPresenter
    // UI widgets
    private lateinit var adapter: GameAdapter
    private lateinit var emptyText: TextView
    private lateinit var sortButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_list)

        // Bind empty state TextView and sort Button from layout XML
        emptyText = findViewById(R.id.emptyText)
        sortButton = findViewById(R.id.sortButton)

        // Set up RecyclerView adapter and layout manager
        adapter = GameAdapter(games = emptyList(), listener = this)
        val recyclerView = findViewById<RecyclerView>(R.id.gamesRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Instantiate presenter attached to this View activity
        presenter = GameListPresenter(this)

        // Delegate return button click event to presenter
        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { presenter.doReturn() }

        // Delegate add game button click event to presenter
        findViewById<Button>(R.id.listAddButton).setOnClickListener { presenter.doAddGame() }

        // Forward search text input changes to presenter
        findViewById<TextInputEditText>(R.id.searchInput).doAfterTextChanged { text ->
            presenter.doSearch(text?.toString().orEmpty())
        }

        // Forward filter chip selections to presenter
        findViewById<ChipGroup>(R.id.filterChips).setOnCheckedStateChangeListener { _, checkedIds ->
            presenter.doFilter(statusForChip(checkedIds.firstOrNull()))
        }

        // Forward sort button click event to presenter
        sortButton.setOnClickListener { presenter.doOpenSortMenu() }
    }

    override fun onResume() {
        super.onResume()
        // Refresh game list data whenever activity resumes
        presenter.doRefresh()
    }

    // Handles game item click callback by delegating to presenter for editing
    override fun onGameClick(game: GameModel) = presenter.doEditGame(game)

    // Handles game item long-press callback by delegating to presenter for deletion
    override fun onGameLongClick(game: GameModel): Boolean {
        presenter.doRequestDelete(game)
        return true
    }

    // Updates RecyclerView adapter dataset and toggles empty state view visibility and text
    fun showGames(games: List<GameModel>, libraryEmpty: Boolean) {
        adapter.updateGames(games)
        emptyText.visibility = if (games.isEmpty()) View.VISIBLE else View.GONE
        emptyText.setText(if (libraryEmpty) R.string.empty_list else R.string.no_matches)
    }

    // Updates sort button label text with the active sort option name
    fun showSortLabel(option: SortOption) {
        sortButton.text = getString(R.string.sort_button_label, getString(option.labelRes))
    }

    // Displays PopupMenu with available sorting choices and marks current selection checked
    fun showSortMenu(current: SortOption) {
        val popup = PopupMenu(this, sortButton)
        popup.menuInflater.inflate(R.menu.menu_sort, popup.menu)

        // Identify checked popup menu item based on current sort option
        val checkedId = when (current) {
            SortOption.TITLE -> R.id.sortTitle
            SortOption.RATING -> R.id.sortRating
            SortOption.PLAYTIME -> R.id.sortPlaytime
            SortOption.RECENT -> R.id.sortRecent
        }
        popup.menu.findItem(checkedId).isChecked = true

        // Delegate menu item selection to presenter
        popup.setOnMenuItemClickListener { item ->
            val selected = when (item.itemId) {
                R.id.sortTitle -> SortOption.TITLE
                R.id.sortRating -> SortOption.RATING
                R.id.sortPlaytime -> SortOption.PLAYTIME
                R.id.sortRecent -> SortOption.RECENT
                else -> return@setOnMenuItemClickListener false
            }
            presenter.doSort(selected)
            true
        }
        popup.show()
    }

    // Shows Material confirmation dialog prompt before executing game deletion
    fun showDeleteConfirmation(game: GameModel) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_dialog_title)
            .setMessage(getString(R.string.delete_dialog_message, game.title))
            .setPositiveButton(R.string.delete) { _, _ -> presenter.doDelete(game) }
            .setNegativeButton(R.string.cancel) { _, _ -> presenter.doCancelDelete(game) }
            .show()
    }

    // Displays short Toast message from string resource ID
    fun showMessage(@StringRes messageRes: Int) {
        Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show()
    }

    // Displays short Toast message from String text
    fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    // Converts checked layout chip view ID into corresponding GameStatus enum value
    private fun statusForChip(chipId: Int?): GameStatus? = when (chipId) {
        R.id.chipPlaying -> GameStatus.PLAYING
        R.id.chipBacklog -> GameStatus.BACKLOG
        R.id.chipCompleted -> GameStatus.COMPLETED
        R.id.chipWishlist -> GameStatus.WISHLIST
        R.id.chipDropped -> GameStatus.DROPPED
        else -> null
    }
}
