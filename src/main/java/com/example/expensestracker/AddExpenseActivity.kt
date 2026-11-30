package com.example.expensestracker

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import java.util.Calendar
import java.util.Locale

class AddExpenseActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add)
        val db = DbHelper(this)

        val etAmount = findViewById<EditText>(R.id.etAmount)
        val spCategory = findViewById<Spinner>(R.id.spCategory)
        val etDate = findViewById<EditText>(R.id.etDate)
        val etNote = findViewById<EditText>(R.id.etNote)

        spCategory.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, Categories.all)

        // Date du jour par défaut, puis sélecteur de date au clic
        val cal = Calendar.getInstance()
        fun showDate() = etDate.setText(
            String.format(Locale.US, "%04d-%02d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
        )
        showDate()
        etDate.setOnClickListener {
            DatePickerDialog(this, { _, y, m, d -> cal.set(y, m, d); showDate() },
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        findViewById<Button>(R.id.btnCancel).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnSave).setOnClickListener {
            val amount = etAmount.text.toString().replace(',', '.').toDoubleOrNull()
            if (amount == null || amount <= 0) {          // validation de la saisie
                etAmount.error = "Montant invalide"
                return@setOnClickListener
            }
            db.insert(Expense(0, amount, spCategory.selectedItem as String, etDate.text.toString(), etNote.text.toString().trim()))
            Toast.makeText(this, "Dépense enregistrée", Toast.LENGTH_SHORT).show()
            finish()                                       // retour à l'écran précédent (onResume le rafraîchit)
        }
    }
}
