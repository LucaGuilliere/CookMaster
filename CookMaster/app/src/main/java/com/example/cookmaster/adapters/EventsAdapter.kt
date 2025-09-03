package com.example.cookmaster.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cookmaster.R
import com.example.cookmaster.data.Evenement
import java.util.Locale

class EventsAdapter(
    private val onClick: (Evenement) -> Unit      // <— callback passé par le caller
) : RecyclerView.Adapter<EventsAdapter.VH>() {

    private val items = mutableListOf<Evenement>() // une seule source de vérité

    fun submit(list: List<Evenement>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvTitle: TextView = v.findViewById(R.id.tvTitle)
        val tvSubtitle: TextView = v.findViewById(R.id.tvSubtitle)
        val tvPrice: TextView = v.findViewById(R.id.tvRight)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_event, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(h: VH, pos: Int) {
        val e = items[pos]
        h.tvTitle.text = e.nom
        h.tvSubtitle.text = buildString {
            append(e.type ?: "—")
            if (!e.date_event.isNullOrBlank()) append(" · ").append(e.date_event)
            if (!e.salle_nom.isNullOrBlank()) append(" · ").append(e.salle_nom)
        }
        h.tvPrice.text = e.prix?.let { String.format(Locale.getDefault(), "€%.2f", it) } ?: "—"
        h.itemView.setOnClickListener { onClick(e) }  // <— utilise le callback
    }

    override fun getItemCount(): Int = items.size
}
