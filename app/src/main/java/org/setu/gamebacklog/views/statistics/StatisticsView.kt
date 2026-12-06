package org.setu.gamebacklog.views.statistics

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.progressindicator.LinearProgressIndicator
import org.setu.gamebacklog.R
import org.setu.gamebacklog.models.BacklogStats
import org.setu.gamebacklog.models.GameStatus

// Statistics View activity in MVP architecture: displays summary cards and status progress indicator bars for backlog statistics
class StatisticsView : AppCompatActivity() {

    // Reference to presenter handling statistics calculation logic
    private lateinit var presenter: StatisticsPresenter

    // UI layout components
    private lateinit var emptyText: TextView
    private lateinit var content: View
    private lateinit var statusRows: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_statistics)

        // Bind layout controls from XML
        emptyText = findViewById(R.id.statsEmptyText)
        content = findViewById(R.id.statsContent)
        statusRows = findViewById(R.id.statusRows)

        // Instantiate presenter attached to this View activity
        presenter = StatisticsPresenter(this)

        // Delegate toolbar navigation back click to presenter
        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { presenter.doReturn() }
    }

    override fun onResume() {
        super.onResume()
        // Load latest backlog statistics whenever activity resumes
        presenter.doLoadStats()
    }

    // Populates metric summary cards and dynamically inflates progress indicator rows for each GameStatus category
    fun showStats(stats: BacklogStats) {
        emptyText.visibility = View.GONE
        content.visibility = View.VISIBLE

        setCard(R.id.cardTotal, stats.total.toString(), R.string.stat_total)
        setCard(R.id.cardHours, getString(R.string.stats_hours_value, stats.totalHours), R.string.stats_hours)
        setCard(
            R.id.cardRating,
            stats.averageRating?.let { getString(R.string.stats_avg_rating_value, it) }
                ?: getString(R.string.stats_no_rating),
            R.string.stats_avg_rating
        )
        setCard(R.id.cardCompletion, getString(R.string.stats_completion_value, stats.completionPercent), R.string.stats_completion)

        statusRows.removeAllViews()
        GameStatus.entries.forEach { status ->
            val count = stats.countByStatus[status] ?: 0
            val row = layoutInflater.inflate(R.layout.item_stat_status, statusRows, false)

            row.findViewById<TextView>(R.id.statusLabel).text = status.label
            row.findViewById<TextView>(R.id.statusCount).text = count.toString()

            val bar = row.findViewById<LinearProgressIndicator>(R.id.statusProgress)
            bar.setIndicatorColor(ContextCompat.getColor(this, status.colorRes))
            bar.progress = if (stats.total == 0) 0 else count * 100 / stats.total

            statusRows.addView(row)
        }
    }

    // Displays empty state message view when no games are present in backlog
    fun showEmpty() {
        emptyText.visibility = View.VISIBLE
        content.visibility = View.GONE
    }

    // Populates a summary card view with string values and resource labels
    private fun setCard(cardId: Int, value: String, @StringRes labelRes: Int) {
        val card = findViewById<View>(cardId)
        card.findViewById<TextView>(R.id.statValue).text = value
        card.findViewById<TextView>(R.id.statLabel).setText(labelRes)
    }
}
