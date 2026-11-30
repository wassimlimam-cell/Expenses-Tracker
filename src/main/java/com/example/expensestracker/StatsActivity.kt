package com.example.expensestracker

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import java.util.Locale

class StatsActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stats)
        setupNav(StatsActivity::class.java)
    }

    override fun onResume() {
        super.onResume()
        val db = DbHelper(this)
        val cur = currency()
        val total = db.totalMonth(monthPrefix())
        findViewById<TextView>(R.id.tvStatTotal).text = String.format(Locale.getDefault(), "%.2f %s", total, cur)

        val container = findViewById<LinearLayout>(R.id.statsContainer)
        container.removeAllViews()
        for ((cat, sum) in db.totalByCategory(monthPrefix())) {
            val row = LayoutInflater.from(this).inflate(R.layout.item_stat, container, false)
            val pct = if (total > 0) (sum / total * 100).toInt() else 0
            row.findViewById<TextView>(R.id.tvStatName).text = "$cat · $pct %"
            row.findViewById<TextView>(R.id.tvStatAmount).text = String.format(Locale.getDefault(), "%.2f %s", sum, cur)
            row.findViewById<ProgressBar>(R.id.statBar).progress = pct
            container.addView(row)
        }
    }
}
