package org.setu.gamebacklog.views.main

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView
import org.setu.gamebacklog.R

// Main menu View activity in MVP architecture: binds UI widgets and forwards all user interaction events to MainPresenter
class MainView : AppCompatActivity() {

    // Reference to the presenter handling business logic and navigation for the main dashboard
    private lateinit var presenter: MainPresenter

    // TextView components for rendering backlog count summary metrics
    private lateinit var totalText: TextView
    private lateinit var playingText: TextView
    private lateinit var completedText: TextView

    // Navigation drawer container
    private lateinit var drawerLayout: DrawerLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        // Must run before super.onCreate: shows the splash, then switches to the normal app theme
        installSplashScreen()
        super.onCreate(savedInstanceState)
        // Enable edge-to-edge transparent system bar layout rendering
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Apply window insets to add system status/navigation bar padding to the main content
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Bind summary statistics counter TextViews from XML layout
        totalText = findViewById(R.id.statTotalCount)
        playingText = findViewById(R.id.statPlayingCount)
        completedText = findViewById(R.id.statCompletedCount)
        drawerLayout = findViewById(R.id.drawerLayout)

        // Instantiate presenter attached to this View activity
        presenter = MainPresenter(this)

        setupToolbar()
        setupDrawer()

        // Delegate main menu button click events to the presenter
        findViewById<Button>(R.id.viewGamesButton).setOnClickListener { presenter.doShowGameList() }
        findViewById<Button>(R.id.addGameButton).setOnClickListener { presenter.doAddGame() }
        findViewById<Button>(R.id.statsButton).setOnClickListener { presenter.doShowStatistics() }
        findViewById<Button>(R.id.settingsButton).setOnClickListener { presenter.doShowSettings() }
    }

    override fun onResume() {
        super.onResume()
        // Request updated game backlog summary statistics from presenter whenever activity resumes
        presenter.doLoadStats()
    }

    // Hamburger opens the drawer; the profile icon on the right goes to the presenter
    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { drawerLayout.openDrawer(GravityCompat.START) }
        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.actionProfile -> {
                    presenter.doShowProfile()
                    true
                }
                else -> false
            }
        }
    }

    // Drawer items reuse the same presenter methods as the buttons
    private fun setupDrawer() {
        findViewById<NavigationView>(R.id.navView).setNavigationItemSelectedListener { item ->
            drawerLayout.closeDrawer(GravityCompat.START)
            when (item.itemId) {
                R.id.navGames -> presenter.doShowGameList()
                R.id.navAddGame -> presenter.doAddGame()
                R.id.navStatistics -> presenter.doShowStatistics()
                R.id.navSettings -> presenter.doShowSettings()
                R.id.navProfile -> presenter.doShowProfile()
            }
            true
        }

        // Back closes the drawer if it's open, instead of leaving the app
        val closeDrawerOnBack = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                drawerLayout.closeDrawer(GravityCompat.START)
            }
        }
        onBackPressedDispatcher.addCallback(this, closeDrawerOnBack)
        drawerLayout.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerOpened(drawerView: View) {
                closeDrawerOnBack.isEnabled = true
            }

            override fun onDrawerClosed(drawerView: View) {
                closeDrawerOnBack.isEnabled = false
            }
        })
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