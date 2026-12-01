package org.setu.gamebacklog.views.main

import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.setu.gamebacklog.R
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

// Main menu View activity in MVP architecture: binds UI widgets and forwards all user interaction events to MainPresenter
class MainView : AppCompatActivity() {

    // Reference to the presenter handling business logic and navigation for the main dashboard
    private lateinit var presenter: MainPresenter

    // TextView components for rendering backlog count summary metrics
    private lateinit var totalText: TextView
    private lateinit var playingText: TextView
    private lateinit var completedText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        // Enable edge-to-edge transparent system bar layout rendering
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Apply window insets to add system status/navigation bar padding to main root view
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Bind summary statistics counter TextViews from XML layout
        totalText = findViewById(R.id.statTotalCount)
        playingText = findViewById(R.id.statPlayingCount)
        completedText = findViewById(R.id.statCompletedCount)

        // Instantiate presenter attached to this View activity
        presenter = MainPresenter(this)

        // Delegate main menu navigation and action button click events to the presenter
        findViewById<Button>(R.id.viewGamesButton).setOnClickListener { presenter.doShowGameList() }
        findViewById<Button>(R.id.addGameButton).setOnClickListener { presenter.doAddGame() }
        findViewById<Button>(R.id.statsButton).setOnClickListener { presenter.doShowStatistics() }
        findViewById<Button>(R.id.settingsButton).setOnClickListener { presenter.doShowSettings() }
        findViewById<ImageButton>(R.id.profileButton).setOnClickListener { presenter.doShowProfile() }
    }

    override fun onResume() {
        super.onResume()
        // Request updated game backlog summary statistics from presenter whenever activity resumes
        presenter.doLoadStats()
    }

    // Displays updated summary stat counts (total games, currently playing, and completed games) in UI counters
    fun showStats(total: Int, playing: Int, completed: Int) {
        totalText.text = total.toString()
        playingText.text = playing.toString()
        completedText.text = completed.toString()
    }

    // Displays a short Toast message using a string resource ID passed from the presenter
    fun showMessage(@StringRes messageRes: Int) {
        Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show()
    }
}