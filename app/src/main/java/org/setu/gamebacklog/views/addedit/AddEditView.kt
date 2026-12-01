package org.setu.gamebacklog.views.addedit

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import coil3.load
import coil3.request.crossfade
import coil3.request.error
import coil3.request.fallback
import coil3.request.placeholder
import org.setu.gamebacklog.models.AppData
import org.setu.gamebacklog.R
import org.setu.gamebacklog.models.GameModel
import org.setu.gamebacklog.models.GameStatus
import timber.log.Timber

// Activity for creating a new game entry or editing an existing game record in the backlog
class AddEditView : AppCompatActivity() {

    // UI input fields for entering game details
    private lateinit var titleInput: EditText
    private lateinit var platformInput: EditText
    private lateinit var statusSpinner: Spinner
    private lateinit var ratingBar: RatingBar
    private lateinit var playtimeInput: EditText
    private lateinit var notesInput: EditText

    // Holds the unique ID of the game being edited, or null if creating a new game entry
    private var editingId: Long? = null

    // UI elements and URI string state for selecting and displaying game cover art
    private lateinit var coverPreview: ImageView
    private lateinit var coverButton: Button
    private var selectedCoverUri: String? = null

    // Activity Result Launcher to pick cover art image from device gallery using OpenDocument contract
    private val coverPicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            // Exit early if user cancels image selection
            if (uri == null) {
                Timber.d("Cover picker cancelled")
                return@registerForActivityResult
            }
            // Request persistable read permission so the app retains access to the image URI after reboot
            try {
                contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: SecurityException) {
                Timber.w(e, "Persistable permission not granted for cover image")
            }
            // Store selected URI string and refresh cover ImageView preview
            selectedCoverUri = uri.toString()
            showCover()
            Timber.d("Cover selected")
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Enable edge-to-edge layout for modern transparent system bar rendering
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_edit)

        // Apply system window insets (status bar and navigation bar padding) to root layout
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Bind form input views from layout XML
        titleInput = findViewById(R.id.titleInput)
        platformInput = findViewById(R.id.platformInput)
        statusSpinner = findViewById(R.id.statusSpinner)
        ratingBar = findViewById(R.id.ratingBar)
        playtimeInput = findViewById(R.id.playTimeInput)
        notesInput = findViewById(R.id.notesInput)
        coverPreview = findViewById(R.id.coverPreview)
        coverButton = findViewById(R.id.coverImageButton)

        // Configure dropdown options and adapter for game status selection
        setupStatusSpinner()

        // Set click listener for save button to perform validation and save entry
        findViewById<Button>(R.id.saveButton).setOnClickListener {
            saveGame()
        }

        // Set click listener for cancel button to close activity without saving changes
        findViewById<Button>(R.id.cancelButton).setOnClickListener {
            finish()
        }

        // Set click listener on cover button to open system image picker
        coverButton.setOnClickListener {
            coverPicker.launch(arrayOf("image/*"))
        }

        // Retrieve game ID from Intent extras to determine if activity is in edit mode
        editingId = intent.getLongExtra("id", -1L).takeIf { it != -1L }

        // If editing an existing game, update title header, save button label, and load game data into form
        editingId?.let { id ->
            findViewById<TextView>(R.id.formTitle).setText(R.string.edit_game_title)
            findViewById<Button>(R.id.saveButton).setText(R.string.save_changes)
            loadExistingGame(id)
        }
    }

    // Loads cover image into ImageView using Coil 3 library with placeholders and updates button text
    private fun showCover() {
        coverPreview.load(selectedCoverUri) {
            crossfade(true)
            placeholder(R.drawable.ic_controller)
            error(R.drawable.ic_controller)
            fallback(R.drawable.ic_controller)
        }
        // Toggle button text based on whether a cover image is currently selected
        coverButton.setText(
            if (selectedCoverUri == null) R.string.add_cover_art else R.string.change_cover_art
        )
    }

    // Populates GameStatus dropdown spinner with user-visible status labels and defaults to BACKLOG
    private fun setupStatusSpinner() {
        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            GameStatus.entries.map { it.label }
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        statusSpinner.adapter = spinnerAdapter
        // Default new game entries to BACKLOG status
        statusSpinner.setSelection(GameStatus.BACKLOG.ordinal)
    }

    // Fetches existing game from repository by ID and populates all form controls
    private fun loadExistingGame(id: Long) {
        val game = AppData.games.findOne(id)
        // Show error Toast and close activity if game ID does not exist in repository
        if (game == null) {
            Timber.w("Edit failed: game id=$id not found")
            Toast.makeText(this, R.string.game_not_found, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        Timber.d("Loaded game id=${game.id} for editing")
        // Populate text inputs and UI controls with game details
        titleInput.setText(game.title)
        platformInput.setText(game.platform)
        statusSpinner.setSelection(game.status.ordinal)
        ratingBar.rating = game.rating.toFloat()
        playtimeInput.setText(game.playtimeHours.toString())
        notesInput.setText(game.notes)
        selectedCoverUri = game.coverUri
        // Render cover image preview
        showCover()
    }

    // Validates form inputs, constructs GameModel object, and creates or updates repository record
    private fun saveGame() {
        val title = titleInput.text.toString().trim()

        // Validate that title is non-empty before saving
        if (title.isEmpty()) {
            Timber.w("Validation failed: title is empty")
            titleInput.error = getString(R.string.error_title_required)
            return
        }

        // Parse and validate playtime hours input (defaults to 0 if blank)
        val playtimeText = playtimeInput.text.toString().trim()
        val playtime = if (playtimeText.isEmpty()) 0 else playtimeText.toIntOrNull()

        // Show inline error if user entered non-numeric text in playtime field
        if (playtime == null) {
            Timber.w("Validation failed: invalid playtime '$playtimeText'")
            playtimeInput.error = getString(R.string.error_playtime_invalid)
            return
        }

        // Build GameModel object from current form values
        val game = GameModel(
            title = title,
            platform = platformInput.text.toString().trim(),
            status = GameStatus.entries[statusSpinner.selectedItemPosition],
            rating = ratingBar.rating.toInt(),
            playtimeHours = playtime,
            notes = notesInput.text.toString().trim(),
            coverUri = selectedCoverUri
        )

        try {
            val currentId = editingId
            if (currentId == null) {
                // Add new game record to AppData repository
                AppData.games.create(game)
                Timber.i("Game added id=${game.id}, status=${game.status}")
                Toast.makeText(this, R.string.game_added, Toast.LENGTH_SHORT).show()
            } else {
                // Update existing game record in AppData repository
                game.id = currentId
                if (AppData.games.update(game)) {
                    Timber.i("Game updated id=${game.id}, status=${game.status}")
                    Toast.makeText(this, R.string.game_updated, Toast.LENGTH_SHORT).show()
                } else {
                    Timber.w("Update failed: game id=$currentId not found")
                    Toast.makeText(this, R.string.game_not_found, Toast.LENGTH_SHORT).show()
                }
            }
            // Close activity and return to previous screen
            finish()
        } catch (e: IllegalArgumentException) {
            // Handle model domain validation exceptions (e.g. invalid rating or playtime constraints)
            Timber.w("Validation failed: ${e.message}")
            Toast.makeText(this, e.message ?: getString(R.string.error_check_values), Toast.LENGTH_LONG).show()
        }
    }
}
