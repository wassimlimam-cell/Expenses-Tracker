package com.example.expensestracker

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// SQLiteOpenHelper : crée la base au 1er lancement et gère les changements de version
class DbHelper(ctx: Context) : SQLiteOpenHelper(ctx, "expenses.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE expenses (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "amount REAL NOT NULL," +
                "category TEXT NOT NULL," +
                "date TEXT NOT NULL," +
                "note TEXT)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS expenses")
        onCreate(db)
    }

    // CREATE
    fun insert(e: Expense): Long {
        val v = ContentValues().apply {
            put("amount", e.amount); put("category", e.category)
            put("date", e.date); put("note", e.note)
        }
        return writableDatabase.insert("expenses", null, v)
    }

    // READ : toutes les dépenses (filtre catégorie et limite optionnels), les plus récentes d'abord
    fun getAll(category: String? = null, limit: Int? = null): List<Expense> {
        val list = mutableListOf<Expense>()
        val where = if (category != null) "category = ?" else null
        val args = if (category != null) arrayOf(category) else null
        readableDatabase.query(
            "expenses", null, where, args, null, null,
            "date DESC, id DESC", limit?.toString()
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    Expense(
                        c.getLong(c.getColumnIndexOrThrow("id")),
                        c.getDouble(c.getColumnIndexOrThrow("amount")),
                        c.getString(c.getColumnIndexOrThrow("category")),
                        c.getString(c.getColumnIndexOrThrow("date")),
                        c.getString(c.getColumnIndexOrThrow("note")) ?: ""
                    )
                )
            }
        }
        return list
    }

    // DELETE
    fun delete(id: Long) = writableDatabase.delete("expenses", "id = ?", arrayOf(id.toString()))

    fun deleteAll() = writableDatabase.delete("expenses", null, null)

    // Total du mois : monthPrefix = "2026-11" -> date LIKE '2026-11%'
    fun totalMonth(monthPrefix: String): Double {
        readableDatabase.rawQuery(
            "SELECT COALESCE(SUM(amount),0) FROM expenses WHERE date LIKE ?",
            arrayOf("$monthPrefix%")
        ).use { c -> c.moveToFirst(); return c.getDouble(0) }
    }

    // Statistiques : somme par catégorie pour un mois (GROUP BY)
    fun totalByCategory(monthPrefix: String): List<Pair<String, Double>> {
        val res = mutableListOf<Pair<String, Double>>()
        readableDatabase.rawQuery(
            "SELECT category, SUM(amount) AS s FROM expenses WHERE date LIKE ? GROUP BY category ORDER BY s DESC",
            arrayOf("$monthPrefix%")
        ).use { c -> while (c.moveToNext()) res.add(c.getString(0) to c.getDouble(1)) }
        return res
    }
}
