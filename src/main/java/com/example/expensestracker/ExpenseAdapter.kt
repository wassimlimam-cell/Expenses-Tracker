package com.example.expensestracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

// Adapter : fait le lien entre la liste de données et les vues affichées par le RecyclerView
class ExpenseAdapter(
    private var items: List<Expense>,
    private val onLongClick: (Expense) -> Unit
) : RecyclerView.Adapter<ExpenseAdapter.VH>() {

    var currency = "DT"

    // ViewHolder : garde les références des vues d'une ligne (évite des findViewById répétés)
    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val title: TextView = v.findViewById(R.id.tvTitle)
        val sub: TextView = v.findViewById(R.id.tvSub)
        val amount: TextView = v.findViewById(R.id.tvAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_expense, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val e = items[position]
        holder.title.text = if (e.note.isNotBlank()) e.note else e.category
        holder.sub.text = "${e.category} · ${e.date}"
        holder.amount.text = String.format(Locale.getDefault(), "−%.2f %s", e.amount, currency)
        holder.itemView.setOnLongClickListener { onLongClick(e); true }
    }

    override fun getItemCount() = items.size

    fun submit(newItems: List<Expense>) {
        items = newItems
        notifyDataSetChanged()
    }
}
