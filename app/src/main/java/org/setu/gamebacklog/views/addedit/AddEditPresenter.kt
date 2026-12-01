package org.setu.gamebacklog.views.addedit

import android.content.Intent
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import org.setu.gamebacklog.models.AppData
import org.setu.gamebacklog.R
import org.setu.gamebacklog.models.GameModel
import org.setu.gamebacklog.models.GameStatus
import timber.log.Timber

// Add/edit Presenter in MVP architecture: manages form state, cover selection result contract, input validation, and repository persistence
class AddEditPresenter(private val view: AddEditView) {

    // ID of the game record being edited, or null if creating a new entry
    private var editingId: Long? = null

    // Holds the selected cover image URI string
    private var coverUri: String? = null

    // Activity Result Launcher for launching system document picker to select cover image
    private val coverPicker: ActivityResultLauncher<Array<String>>

    init {
        // Register activity result launcher during presenter initialization before activity start lifecycle state
        coverPicker = view.registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri: Uri? -> onCoverPicked(uri) }

        // Extract game ID extra from intent to determine whether creating or editing
        editingId = view.intent
            .getLongExtra(AddEditView.EXTRA_GAME_ID, -1L)
            .takeIf { it != -1L }

        // If editing existing game, load game model details into presenter state and view
        editingId?.let { loadGame(it) }
    }

    // Triggers system document picker for image files
    fun doSelectCover() {
        coverPicker.launch(arrayOf("image/*"))
    }

    // Logs cancellation and closes the view
    fun doCancel() {
        Timber.d("Add/edit cancelled")
        view.finish()
    }

    // Validates form input fields and saves new or updated game record to repository
    fun doSave(
        title: String,
        platform: String,
        status: GameStatus,
        rating: Int,
        playtimeText: String,
        notes: String
    ) {
        // Validate required title field
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) {
            Timber.w("Validation failed: title is empty")
            view.showTitleError()
            return
        }

        // Parse and validate numeric playtime hours input (defaults to 0 if blank)
        val trimmedPlaytime = playtimeText.trim()
        val playtime = if (trimmedPlaytime.isEmpty()) 0 else trimmedPlaytime.toIntOrNull()
        if (playtime == null) {
            Timber.w("Validation failed: invalid playtime '$trimmedPlaytime'")
            view.showPlaytimeError()
            return
        }

        // Build game model object with gathered user input values
        val game = GameModel(
            title = trimmedTitle,
            platform = platform.trim(),
            status = status,
            rating = rating,
            playtimeHours = playtime,
            notes = notes.trim(),
            coverUri = coverUri
        )

        try {
            val currentId = editingId
            if (currentId == null) {
                // Create new game record in AppData repository
                AppData.games.create(game)
                Timber.i("Game added id=${game.id}, status=${game.status}")
                view.showMessage(R.string.game_added)
            } else {
                // Update existing game record in AppData repository
                game.id = currentId
                if (AppData.games.update(game)) {
                    Timber.i("Game updated id=${game.id}, status=${game.status}")
                    view.showMessage(R.string.game_updated)
                } else {
                    Timber.w("Update failed: game id=$currentId not found")
                    view.showMessage(R.string.game_not_found)
                }
            }
            // Close view upon successful save operation
            view.finish()
        } catch (e: IllegalArgumentException) {
            // Handle model validation errors (e.g. invalid rating or playtime constraints)
            Timber.w("Validation failed: ${e.message}")
            view.showMessage(e.message ?: view.getString(R.string.error_check_values))
        }
    }

    // Loads existing game model from repository and updates view controls
    private fun loadGame(id: Long) {
        val game = AppData.games.findOne(id)
        // Show error message and close view if game ID was not found in repository
        if (game == null) {
            Timber.w("Edit failed: game id=$id not found")
            view.showMessage(R.string.game_not_found)
            view.finish()
            return
        }
        Timber.d("Loaded game id=${game.id} for editing")
        coverUri = game.coverUri
        view.showEditMode()
        view.showGame(game)
        view.showCover(coverUri)
    }

    // Handles result callback from cover picker document launcher
    private fun onCoverPicked(uri: Uri?) {
        // Exit early if user cancelled image picker dialog
        if (uri == null) {
            Timber.d("Cover picker cancelled")
            return
        }
        // Attempt to gain persistable URI read permission for chosen image
        try {
            view.contentResolver.takePersistableUriPermission(
                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (e: SecurityException) {
            Timber.w(e, "Persistable permission not granted for cover image")
        }
        // Update stored URI string and refresh view cover art preview
        coverUri = uri.toString()
        view.showCover(coverUri)
        Timber.d("Cover selected")
    }
}
