package org.setu.gamebacklog

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.RatingBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.setu.gamebacklog.models.GameModel
import org.setu.gamebacklog.models.GameStatus
import timber.log.Timber
import android.content.Intent
import android.net.Uri
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import coil3.load
import coil3.request.crossfade
import coil3.request.error
import coil3.request.fallback
import coil3.request.placeholder

class AddEditActivity : AppCompatActivity() {

    private lateinit var titleInput: EditText
    private lateinit var platformInput: EditText
    private lateinit var statusSpinner: Spinner
    private lateinit var ratingBar: RatingBar
    private lateinit var playtimeInput: EditText
    private lateinit var notesInput: EditText
    private var editingId: Long? = null

    private lateinit var coverPreview: ImageView
    private lateinit var coverButton: Button
    private var selectedCoverUri: String? = null
    private val coverPicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri == null) {
                Timber.d("Cover picker cancelled")
                return@registerForActivityResult
            }
            try {
                contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: SecurityException) {
                Timber.w(e, "Persistable permission not granted for cover image")
            }
            selectedCoverUri = uri.toString()
            showCover()
            Timber.d("Cover selected")
        }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_edit)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        titleInput = findViewById(R.id.titleInput)
        platformInput = findViewById(R.id.platformInput)
        statusSpinner = findViewById(R.id.statusSpinner)
        ratingBar = findViewById(R.id.ratingBar)
        playtimeInput = findViewById(R.id.playTimeInput)
        notesInput = findViewById(R.id.notesInput)
        coverPreview = findViewById(R.id.coverPreview)
        coverButton = findViewById(R.id.coverImageButton)

        setupStatusSpinner()

        findViewById<Button>(R.id.saveButton).setOnClickListener {
            saveGame()
        }
        findViewById<Button>(R.id.cancelButton).setOnClickListener {
            finish()
        }
        coverButton.setOnClickListener {
            coverPicker.launch(arrayOf("image/*"))
        }

        editingId = intent.getLongExtra("id", -1L).takeIf { it != -1L }

        editingId?.let { id ->
            findViewById<TextView>(R.id.formTitle).setText(R.string.edit_game_title)
            findViewById<Button>(R.id.saveButton).setText(R.string.save_changes)
            loadExistingGame(id)

        }
    }
    private fun showCover() {
        coverPreview.load(selectedCoverUri) {
            crossfade(true)
            placeholder(R.drawable.ic_controller)
            error(R.drawable.ic_controller)
            fallback(R.drawable.ic_controller)
        }
        coverButton.setText(
            if (selectedCoverUri == null) R.string.add_cover_art else R.string.change_cover_art
        )
    }
    private fun setupStatusSpinner(){
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, GameStatus.entries.map { it.label }
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        statusSpinner.adapter = spinnerAdapter
        statusSpinner.setSelection(GameStatus.BACKLOG.ordinal)
    }
    private fun loadExistingGame(id: Long) {
        val game = AppData.games.findOne(id)
        if (game == null) {
            Timber.w("Edit failed: game id=$id not found")
            Toast.makeText(this, R.string.game_not_found, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        Timber.d("Loaded game id=${game.id} for editing")
        titleInput.setText(game.title)
        platformInput.setText(game.platform)
        statusSpinner.setSelection(game.status.ordinal)
        ratingBar.rating = game.rating.toFloat()
        playtimeInput.setText(game.playtimeHours.toString())
        notesInput.setText(game.notes)
        selectedCoverUri = game.coverUri
        showCover()
    }
    private fun saveGame(){
        val title = titleInput.text.toString().trim()

        if(title.isEmpty()){
            Timber.w("Validation failed: title is empty")
            titleInput.error = getString(R.string.error_title_required)
            return
        }
        val playtimeText = playtimeInput.text.toString().trim()
        val playtime = if(playtimeText.isEmpty()) 0 else playtimeText.toIntOrNull()

        if(playtime == null){
            Timber.w("Validation failed: invalid playtime '$playtimeText'")
            playtimeInput.error = getString(R.string.error_playtime_invalid)
            return
        }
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
                AppData.games.create(game)
                Timber.i("Game added id=${game.id}, status=${game.status}")
                Toast.makeText(this, R.string.game_added, Toast.LENGTH_SHORT).show()
            } else {
                game.id = currentId
                if (AppData.games.update(game)) {
                    Timber.i("Game updated id=${game.id}, status=${game.status}")
                    Toast.makeText(this, R.string.game_updated, Toast.LENGTH_SHORT).show()
                } else {
                    Timber.w("Update failed: game id=$currentId not found")
                    Toast.makeText(this, R.string.game_not_found, Toast.LENGTH_SHORT).show()
                }
            }
            finish()
        }catch(e : IllegalArgumentException){
            Timber.w("Validation failed: ${e.message}")
            Toast.makeText(this, e.message ?: getString(R.string.error_check_values), Toast.LENGTH_LONG).show()
        }
    }
}