package com.example.expensestracker

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class ExpenseListActivity : BaseActivity() {
    private lateinit var db: DbHelper
    private lateinit var adapter: ExpenseAdapter
    private lateinit var spinner: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list)
        db = DbHelper(this)

        spinner = findViewById(R.id.spFilter)
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("Toutes") + Categories.all)
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) = load()
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }

        // Appui long sur une ligne -> confirmation puis suppression (DELETE)
        adapter = ExpenseAdapter(emptyList()) { e ->
            AlertDialog.Builder(this)
                .setTitle("Supprimer cette dépense ?")
                .setMessage("${e.category} · ${e.amount}")
                .setPositiveButton("Supprimer") { _, _ ->
                    db.delete(e.id)
                    Toast.makeText(this, "Dépense supprimée", Toast.LENGTH_SHORT).show()
                    load()
                }
                .setNegativeButton("Annuler", null)
                .show()
        }
        val rv = findViewById<RecyclerView>(R.id.rvList)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter
        setupNav(ExpenseListActivity::class.java)
    }

    override fun onResume() { super.onResume(); load() }

    private fun load() {
        val cat = if (spinner.selectedItemPosition == 0) null else spinner.selectedItem as String
        val list = db.getAll(category = cat)
        adapter.currency = currency()
        adapter.submit(list)
        findViewById<TextView>(R.id.tvListTotal).text =
            String.format(Locale.getDefault(), "Total affiché : %.2f %s", list.sumOf { it.amount }, currency())
    }
}
