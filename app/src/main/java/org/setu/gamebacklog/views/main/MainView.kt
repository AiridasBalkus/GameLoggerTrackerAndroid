package org.setu.gamebacklog.views.main

import android.content.res.ColorStateList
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
import coil3.load
import coil3.request.crossfade
import coil3.request.error
import coil3.request.placeholder
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.color.MaterialColors
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.navigation.NavigationView
import org.setu.gamebacklog.R

// Main menu View activity in MVP architecture: binds dashboard buttons, handles drawer navigation, updates summary stats, and renders user profile avatars
class MainView : AppCompatActivity() {

    // Reference to the presenter handling business logic and navigation for the main dashboard
    private lateinit var presenter: MainPresenter

    // TextView components for rendering backlog count summary metrics
    private lateinit var totalText: TextView
    private lateinit var playingText: TextView
    private lateinit var completedText: TextView
    private lateinit var toolbarAvatar: ShapeableImageView
    private lateinit var navHeaderAvatar: ShapeableImageView
    private lateinit var navHeaderTitle: TextView

    // Navigation drawer container
    private lateinit var drawerLayout: DrawerLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        // Must run before super.onCreate: shows splash screen before switching to main theme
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

        // Bind summary statistics counter TextViews and DrawerLayout from XML layout
        totalText = findViewById(R.id.statTotalCount)
        playingText = findViewById(R.id.statPlayingCount)
        completedText = findViewById(R.id.statCompletedCount)
        drawerLayout = findViewById(R.id.drawerLayout)

        // Instantiate presenter attached to this View activity
        presenter = MainPresenter(this)

        // Setup MaterialToolbar navigation icon and profile action view
        setupToolbar()

        // Setup NavigationView drawer header and item selection listeners
        setupDrawer()

        // Delegate main menu button click events to the presenter
        findViewById<Button>(R.id.viewGamesButton).setOnClickListener { presenter.doShowGameList() }
        findViewById<Button>(R.id.addGameButton).setOnClickListener { presenter.doAddGame() }
        findViewById<Button>(R.id.statsButton).setOnClickListener { presenter.doShowStatistics() }
        findViewById<Button>(R.id.settingsButton).setOnClickListener { presenter.doShowSettings() }
    }

    override fun onResume() {
        super.onResume()
        // Request updated game backlog summary statistics and profile info from presenter whenever activity resumes
        presenter.doLoadStats()
        presenter.doLoadProfile()
    }

    // Configures toolbar navigation click to open navigation drawer and binds custom profile avatar action view
    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { drawerLayout.openDrawer(GravityCompat.START) }

        // Bind custom action view for circular profile avatar in toolbar
        val profileView = toolbar.menu.findItem(R.id.actionProfile).actionView!!
        toolbarAvatar = profileView.findViewById(R.id.toolbarAvatar)
        profileView.setOnClickListener { presenter.doShowProfile() }

        // Handle menu item clicks for toolbar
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

    // Configures NavigationView drawer header views, item selection listeners, and predictive back callback
    private fun setupDrawer() {
        val header = findViewById<NavigationView>(R.id.navView).getHeaderView(0)
        navHeaderAvatar = header.findViewById(R.id.navHeaderAvatar)
        navHeaderTitle = header.findViewById(R.id.navHeaderTitle)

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

        // Close navigation drawer when back button is pressed if drawer is open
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

    // Loads and displays linked Steam account profile avatar and persona name in toolbar and drawer header
    fun showSteamProfile(name: String?, avatarUrl: String?) {
        // Clear tint filters to render full-color profile avatar image
        toolbarAvatar.imageTintList = null
        toolbarAvatar.load(avatarUrl) {
            crossfade(true)
            placeholder(R.drawable.ic_account)
            error(R.drawable.ic_account)
        }

        navHeaderAvatar.imageTintList = null
        navHeaderAvatar.load(avatarUrl) {
            crossfade(true)
            placeholder(R.drawable.ic_controller)
            error(R.drawable.ic_controller)
        }
        navHeaderTitle.text = name ?: getString(R.string.app_title)
    }

    // Resets toolbar avatar and drawer header to default unlinked theme vector icons
    fun showNoSteamProfile() {
        toolbarAvatar.setImageResource(R.drawable.ic_account)
        toolbarAvatar.imageTintList = ColorStateList.valueOf(
            MaterialColors.getColor(toolbarAvatar, com.google.android.material.R.attr.colorPrimary)
        )

        navHeaderAvatar.setImageResource(R.drawable.ic_controller)
        navHeaderAvatar.imageTintList = ColorStateList.valueOf(
            MaterialColors.getColor(navHeaderAvatar, com.google.android.material.R.attr.colorOnPrimaryContainer)
        )
        navHeaderTitle.setText(R.string.app_title)
    }
}
