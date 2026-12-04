package org.setu.gamebacklog.views.addedit

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import coil3.load
import coil3.request.crossfade
import coil3.request.error
import coil3.request.fallback
import coil3.request.placeholder
import com.google.android.material.appbar.MaterialToolbar
import org.setu.gamebacklog.R
import org.setu.gamebacklog.models.GameModel
import org.setu.gamebacklog.models.GameStatus

// Add/edit View activity in MVP architecture: binds form UI widgets, delegates user actions to AddEditPresenter, and updates view state
class AddEditView : AppCompatActivity() {

    // Reference to the presenter handling business logic and storage operations for form
    private lateinit var presenter: AddEditPresenter

    // UI form widgets
    private lateinit var toolbar: MaterialToolbar
    private lateinit var titleInput: EditText
    private lateinit var platformInput: EditText
    private lateinit var statusSpinner: Spinner
    private lateinit var ratingBar: RatingBar
    private lateinit var playtimeInput: EditText
    private lateinit var notesInput: EditText
    private lateinit var coverPreview: ImageView
    private lateinit var coverButton: Button
    private lateinit var saveButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Enable edge-to-edge layout rendering for status and navigation bars
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_edit)

        // Apply window insets to provide appropriate system bar padding to root layout
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Bind UI form views from XML layout
        toolbar = findViewById(R.id.toolbar)
        titleInput = findViewById(R.id.titleInput)
        platformInput = findViewById(R.id.platformInput)
        statusSpinner = findViewById(R.id.statusSpinner)
        ratingBar = findViewById(R.id.ratingBar)
        playtimeInput = findViewById(R.id.playTimeInput)
        notesInput = findViewById(R.id.notesInput)
        coverPreview = findViewById(R.id.coverPreview)
        coverButton = findViewById(R.id.coverImageButton)
        saveButton = findViewById(R.id.saveButton)

        // Populate dropdown options for game status spinner
        setupStatusSpinner()

        // Instantiate presenter attached to this View activity
        presenter = AddEditPresenter(this)
        toolbar.setNavigationOnClickListener { presenter.doCancel() }

        // Delegate save button click event to presenter with form field values
        saveButton.setOnClickListener {
            presenter.doSave(
                title = titleInput.text.toString(),
                platform = platformInput.text.toString(),
                status = GameStatus.entries[statusSpinner.selectedItemPosition],
                rating = ratingBar.rating.toInt(),
                playtimeText = playtimeInput.text.toString(),
                notes = notesInput.text.toString()
            )
        }

        // Delegate cancel button click event to presenter
        findViewById<Button>(R.id.cancelButton).setOnClickListener { presenter.doCancel() }

        // Delegate cover image button click event to presenter
        coverButton.setOnClickListener { presenter.doSelectCover() }
    }

    // Configures status spinner adapter with GameStatus values and sets default selection to BACKLOG
    private fun setupStatusSpinner() {
        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            GameStatus.entries.map { it.label }
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        statusSpinner.adapter = spinnerAdapter
        statusSpinner.setSelection(GameStatus.BACKLOG.ordinal)
    }

    // Updates screen header title and save button text when editing an existing game
    fun showEditMode() {
        toolbar.setTitle(R.string.edit_game_title)
        saveButton.setText(R.string.save_changes)
    }

    // Populates form input fields with existing game data
    fun showGame(game: GameModel) {
        titleInput.setText(game.title)
        platformInput.setText(game.platform)
        statusSpinner.setSelection(game.status.ordinal)
        ratingBar.rating = game.rating.toFloat()
        playtimeInput.setText(game.playtimeHours.toString())
        notesInput.setText(game.notes)
    }

    // Renders cover image preview using Coil 3 and updates cover button text
    fun showCover(coverUri: String?) {
        coverPreview.load(coverUri) {
            crossfade(true)
            placeholder(R.drawable.ic_controller)
            error(R.drawable.ic_controller)
            fallback(R.drawable.ic_controller)
        }
        coverButton.setText(
            if (coverUri == null) R.string.add_cover_art else R.string.change_cover_art
        )
    }

    // Sets inline validation error on game title input field
    fun showTitleError() {
        titleInput.error = getString(R.string.error_title_required)
    }

    // Sets inline validation error on playtime input field
    fun showPlaytimeError() {
        playtimeInput.error = getString(R.string.error_playtime_invalid)
    }

    // Displays short Toast message from string resource ID
    fun showMessage(@StringRes messageRes: Int) {
        Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show()
    }

    // Displays long Toast message from String message text
    fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    companion object {
        // Intent extra key for passing game ID to edit
        const val EXTRA_GAME_ID = "id"
    }
}
