package com.example.expensestracker

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class SettingsActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)   // SharedPreferences : petites préférences clé/valeur
        val db = DbHelper(this)

        val etBudget = findViewById<EditText>(R.id.etBudget)
        val etCurrency = findViewById<EditText>(R.id.etCurrency)
        etBudget.setText(prefs.getFloat("budget", 900f).toString())
        etCurrency.setText(prefs.getString("currency", "DT"))

        findViewById<Button>(R.id.btnSavePrefs).setOnClickListener {
            val b = etBudget.text.toString().replace(',', '.').toFloatOrNull()
            if (b == null || b <= 0) { etBudget.error = "Budget invalide"; return@setOnClickListener }
            prefs.edit().putFloat("budget", b).putString("currency", etCurrency.text.toString().ifBlank { "DT" }).apply()
            Toast.makeText(this, "Préférences enregistrées", Toast.LENGTH_SHORT).show()
        }

        // Export JSON : SQLite -> JSONArray -> fichier dans le stockage privé de l'application
        findViewById<Button>(R.id.btnExport).setOnClickListener {
            val arr = JSONArray()
            for (e in db.getAll()) arr.put(
                JSONObject().put("id", e.id).put("amount", e.amount)
                    .put("category", e.category).put("date", e.date).put("note", e.note)
            )
            val f = File(getExternalFilesDir(null), "expenses.json")
            f.writeText(arr.toString(2))
            Toast.makeText(this, "Exporté : ${f.absolutePath}", Toast.LENGTH_LONG).show()
        }

        findViewById<Button>(R.id.btnReset).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Réinitialiser ?")
                .setMessage("Toutes les dépenses seront supprimées.")
                .setPositiveButton("Supprimer") { _, _ -> db.deleteAll(); Toast.makeText(this, "Données supprimées", Toast.LENGTH_SHORT).show() }
                .setNegativeButton("Annuler", null).show()
        }
        setupNav(SettingsActivity::class.java)
    }
}
