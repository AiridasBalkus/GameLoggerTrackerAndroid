package org.setu.gamebacklog.views.settings

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.setu.gamebacklog.R
import org.setu.gamebacklog.models.ThemeMode

// Settings View activity in MVP architecture: binds theme toggle controls, handles delete-all actions, and delegates events to SettingsPresenter
class SettingsView : AppCompatActivity() {

    // Reference to presenter handling settings business logic and theme persistence
    private lateinit var presenter: SettingsPresenter

    // UI widgets
    private lateinit var themeToggle: MaterialButtonToggleGroup
    private lateinit var gameCountText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        // Bind theme toggle button group and game count TextView from layout XML
        themeToggle = findViewById(R.id.themeToggle)
        gameCountText = findViewById(R.id.gameCountText)

        // Instantiate presenter attached to this View activity before attaching toggle listener
        presenter = SettingsPresenter(this)

        // Delegate toolbar navigation back icon click to presenter
        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { presenter.doReturn() }

        // Forward theme selection change events from MaterialButtonToggleGroup to presenter
        themeToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) presenter.doSetTheme(themeForButton(checkedId))
        }

        // Delegate delete-all button click event to presenter
        findViewById<Button>(R.id.deleteAllButton).setOnClickListener { presenter.doRequestDeleteAll() }
    }

    override fun onResume() {
        super.onResume()
        // Load latest backlog game count into view display whenever activity resumes
        presenter.doLoadGameCount()
    }

    // Checks the theme toggle button matching the current ThemeMode enum
    fun showTheme(mode: ThemeMode) {
        themeToggle.check(buttonForTheme(mode))
    }

    // Updates game count text view using plural string resources
    fun showGameCount(count: Int) {
        gameCountText.text = resources.getQuantityString(R.plurals.settings_game_count, count, count)
    }

    // Displays Material confirmation dialog before wiping all games from backlog
    fun showDeleteAllConfirmation(count: Int) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_all_title)
            .setMessage(resources.getQuantityString(R.plurals.delete_all_message, count, count))
            .setPositiveButton(R.string.delete) { _, _ -> presenter.doDeleteAll() }
            .setNegativeButton(R.string.cancel) { _, _ -> presenter.doCancelDeleteAll() }
            .show()
    }

    // Displays Toast notification confirming number of deleted games
    fun showAllDeleted(count: Int) {
        val message = resources.getQuantityString(R.plurals.all_games_deleted, count, count)
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    // Displays Toast message from string resource ID
    fun showMessage(@StringRes messageRes: Int) {
        Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show()
    }

    // Maps checked MaterialButton ID to corresponding ThemeMode enum
    private fun themeForButton(buttonId: Int): ThemeMode = when (buttonId) {
        R.id.themeLight -> ThemeMode.LIGHT
        R.id.themeDark -> ThemeMode.DARK
        else -> ThemeMode.SYSTEM
    }

    // Maps ThemeMode enum to corresponding MaterialButton resource ID
    private fun buttonForTheme(mode: ThemeMode): Int = when (mode) {
        ThemeMode.LIGHT -> R.id.themeLight
        ThemeMode.DARK -> R.id.themeDark
        ThemeMode.SYSTEM -> R.id.themeSystem
    }
}
