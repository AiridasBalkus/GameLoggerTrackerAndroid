package org.setu.gamebacklog.views.profile

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import coil3.load
import coil3.request.crossfade
import coil3.request.error
import coil3.request.placeholder
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import org.setu.gamebacklog.R

// Profile View activity in MVP architecture: manages Steam account linking form UI, displaying linked account info, and triggering library imports
class ProfileView : AppCompatActivity() {

    // Reference to presenter handling Steam API integration and account linkage state
    private lateinit var presenter: ProfilePresenter

    // UI layout widgets
    private lateinit var progress: LinearProgressIndicator
    private lateinit var notLinkedGroup: View
    private lateinit var linkedGroup: View
    private lateinit var steamInputLayout: TextInputLayout
    private lateinit var steamInput: TextInputEditText
    private lateinit var steamAvatar: ImageView
    private lateinit var steamName: TextView
    private lateinit var linkButton: Button
    private lateinit var importButton: Button
    private lateinit var unlinkButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // Bind layout controls from XML
        progress = findViewById(R.id.progress)
        notLinkedGroup = findViewById(R.id.notLinkedGroup)
        linkedGroup = findViewById(R.id.linkedGroup)
        steamInputLayout = findViewById(R.id.steamInputLayout)
        steamInput = findViewById(R.id.steamInput)
        steamAvatar = findViewById(R.id.steamAvatar)
        steamName = findViewById(R.id.steamName)
        linkButton = findViewById(R.id.linkSteamButton)
        importButton = findViewById(R.id.importButton)
        unlinkButton = findViewById(R.id.unlinkButton)

        // Instantiate presenter attached to this View activity
        presenter = ProfilePresenter(this)

        // Delegate toolbar navigation back click to presenter
        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { presenter.doReturn() }

        // Forward Steam account link button click event to presenter
        linkButton.setOnClickListener {
            steamInputLayout.error = null
            presenter.doLinkSteam(steamInput.text?.toString().orEmpty())
        }

        // Forward import Steam library button click event to presenter
        importButton.setOnClickListener { presenter.doImportLibrary() }

        // Forward unlink Steam account button click event to presenter
        unlinkButton.setOnClickListener { presenter.doUnlinkSteam() }
    }

    // Displays Steam link input form when no Steam account is linked
    fun showNotLinked() {
        notLinkedGroup.visibility = View.VISIBLE
        linkedGroup.visibility = View.GONE
    }

    // Displays linked Steam profile card with user name and avatar image
    fun showLinked(name: String?, avatarUrl: String?) {
        notLinkedGroup.visibility = View.GONE
        linkedGroup.visibility = View.VISIBLE
        steamName.text = name ?: getString(R.string.profile_steam)
        steamAvatar.load(avatarUrl) {
            crossfade(true)
            placeholder(R.drawable.ic_account)
            error(R.drawable.ic_account)
        }
    }

    // Controls progress indicator visibility and disables action buttons during background operations
    fun showLoading(loading: Boolean) {
        progress.visibility = if (loading) View.VISIBLE else View.GONE
        linkButton.isEnabled = !loading
        importButton.isEnabled = !loading
        unlinkButton.isEnabled = !loading
    }

    // Displays inline validation error on Steam profile input field
    fun showInputError(@StringRes messageRes: Int) {
        steamInputLayout.error = getString(messageRes)
    }

    // Displays Toast notification showing counts of newly added and updated games from Steam import
    fun showImportResult(added: Int, updated: Int) {
        Toast.makeText(this, getString(R.string.steam_import_result, added, updated), Toast.LENGTH_LONG).show()
    }

    // Displays Toast message using string resource ID
    fun showMessage(@StringRes messageRes: Int) {
        Toast.makeText(this, messageRes, Toast.LENGTH_LONG).show()
    }
}
