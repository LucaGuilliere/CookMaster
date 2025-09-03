package com.example.cookmaster.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.cookmaster.R
import com.example.cookmaster.data.Commande
import java.math.BigDecimal
import java.math.RoundingMode

class CommandesAdapter : RecyclerView.Adapter<CommandesAdapter.VH>() {

    private val items = mutableListOf<Commande>()

    fun submit(list: List<Commande>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val card: CardView = v.findViewById(R.id.card)
        val tvTitle: TextView = v.findViewById(R.id.tvTitle)
        val tvSubtitle: TextView = v.findViewById(R.id.tvSubtitle)
        val tvRight: TextView = v.findViewById(R.id.tvRight)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_comande, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(h: VH, pos: Int) {
        val c = items[pos]

        val date = c.date_commande?.take(19)?.replace('T', ' ') ?: ""
        val statut = c.statut ?: "—"

        h.tvTitle.text = "Commande #${c.id}"
        h.tvSubtitle.text = if (date.isNotBlank()) "$date · $statut" else statut

        h.tvRight.text = formatEuro(c.total)
    }

    private fun formatEuro(total: Any?): String {
        val bd = toBigDecimal(total) ?: return "—"
        return "€" + bd.setScale(2, RoundingMode.HALF_UP).toPlainString()
    }

    private fun toBigDecimal(v: Any?): BigDecimal? = when (v) {
        null -> null
        is BigDecimal -> v
        is Int -> BigDecimal.valueOf(v.toLong())
        is Long -> BigDecimal.valueOf(v)
        is Float -> v.toString().toBigDecimalOrNull()   // évite l’imprécision binaire
        is Double -> v.toString().toBigDecimalOrNull()
        is String -> v.replace(',', '.').toBigDecimalOrNull()
        else -> v.toString().replace(',', '.').toBigDecimalOrNull()
    }

    override fun getItemCount(): Int = items.size
}
