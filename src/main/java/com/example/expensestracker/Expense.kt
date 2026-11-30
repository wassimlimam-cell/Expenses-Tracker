package com.example.expensestracker

// Modèle de données : une ligne de la table "expenses"
data class Expense(
    val id: Long,
    val amount: Double,
    val category: String,
    val date: String,   // format yyyy-MM-dd (permet de trier et filtrer par mois avec LIKE)
    val note: String
)

object Categories {
    val all = listOf("Courses", "Transport", "Loisirs", "Factures", "Santé")
}
