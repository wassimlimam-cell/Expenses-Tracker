package com.example.expensestracker

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Classe parente : code commun à toutes les activités (barre de navigation, devise, mois courant)
open class BaseActivity : AppCompatActivity() {

    protected fun setupNav(current: Class<*>) {
        val items = listOf(
            R.id.navHome to MainActivity::class.java,
            R.id.navList to ExpenseListActivity::class.java,
            R.id.navStats to StatsActivity::class.java,
            R.id.navSettings to SettingsActivity::class.java
        )
        for ((id, target) in items) {
            val tv = findViewById<TextView>(id)
            if (target == current) {
                tv.setTextColor(Color.parseColor("#2457D6"))
                tv.setTypeface(null, Typeface.BOLD)
            }
            tv.setOnClickListener {
                if (target != current) {
                    startActivity(Intent(this, target))   // Intent explicite
                    finish()
                }
            }
        }
    }

    protected fun currency(): String =
        getSharedPreferences("settings", MODE_PRIVATE).getString("currency", "DT") ?: "DT"

    protected fun monthPrefix(): String =
        SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
}
