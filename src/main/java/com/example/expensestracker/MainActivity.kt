package com.example.expensestracker

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class MainActivity : BaseActivity() {
    private lateinit var db: DbHelper
    private lateinit var adapter: ExpenseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        db = DbHelper(this)

        adapter = ExpenseAdapter(emptyList()) { }
        val rv = findViewById<RecyclerView>(R.id.rvRecent)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        findViewById<View>(R.id.fabAdd).setOnClickListener {
            startActivity(Intent(this, AddExpenseActivity::class.java))
        }
        findViewById<View>(R.id.tvSeeAll).setOnClickListener {
            startActivity(Intent(this, ExpenseListActivity::class.java))
        }
        setupNav(MainActivity::class.java)
    }

    // onResume : appelé à chaque retour sur l'écran -> on rafraîchit les données
    override fun onResume() {
        super.onResume()
        val cur = currency()
        val budget = getSharedPreferences("settings", MODE_PRIVATE).getFloat("budget", 900f)
        val total = db.totalMonth(monthPrefix())

        findViewById<TextView>(R.id.tvTotal).text = String.format(Locale.getDefault(), "%.2f %s", total, cur)
        findViewById<ProgressBar>(R.id.progress).progress =
            if (budget > 0) minOf(100, (total / budget * 100).toInt()) else 0
        val reste = budget - total
        findViewById<TextView>(R.id.tvBudget).text =
            if (reste >= 0) String.format(Locale.getDefault(), "Budget %.0f %s · Reste %.0f %s", budget, cur, reste, cur)
            else String.format(Locale.getDefault(), "Budget %.0f %s · Dépassé de %.0f %s", budget, cur, -reste, cur)

        adapter.currency = cur
        adapter.submit(db.getAll(limit = 4))
    }
}
