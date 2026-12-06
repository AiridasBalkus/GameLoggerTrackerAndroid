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

// Statistics View: formats and displays the numbers StatisticsPresenter gives it
class StatisticsView : AppCompatActivity() {

    private lateinit var presenter: StatisticsPresenter
    private lateinit var emptyText: TextView
    private lateinit var content: View
    private lateinit var statusRows: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_statistics)

        emptyText = findViewById(R.id.statsEmptyText)
        content = findViewById(R.id.statsContent)
        statusRows = findViewById(R.id.statusRows)

        presenter = StatisticsPresenter(this)

        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { presenter.doReturn() }
    }

    override fun onResume() {
        super.onResume()
        presenter.doLoadStats()
    }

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

    fun showEmpty() {
        emptyText.visibility = View.VISIBLE
        content.visibility = View.GONE
    }

    // Fills one of the included summary cards
    private fun setCard(cardId: Int, value: String, @StringRes labelRes: Int) {
        val card = findViewById<View>(cardId)
        card.findViewById<TextView>(R.id.statValue).text = value
        card.findViewById<TextView>(R.id.statLabel).setText(labelRes)
    }
}