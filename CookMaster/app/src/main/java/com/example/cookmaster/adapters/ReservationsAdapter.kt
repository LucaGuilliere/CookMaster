package com.example.cookmaster.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.cookmaster.R
import com.example.cookmaster.data.Reservation

class ReservationsAdapter : RecyclerView.Adapter<ReservationsAdapter.VH>() {
    private val data = mutableListOf<Reservation>()

    fun submit(list: List<Reservation>) {
        data.clear(); data.addAll(list); notifyDataSetChanged()
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val card: CardView = v.findViewById(R.id.card)
        val title: TextView = v.findViewById(R.id.tvTitle)
        val sub: TextView = v.findViewById(R.id.tvSubtitle)
        val right: TextView = v.findViewById(R.id.tvRight)
    }

    override fun onCreateViewHolder(p: ViewGroup, vt: Int): VH =
        VH(LayoutInflater.from(p.context).inflate(R.layout.item_reservation, p, false))

    override fun onBindViewHolder(h: VH, i: Int) {
        val r = data[i]
        h.title.text = r.evenement_nom ?: "Événement #${r.evenement_id ?: 0}"
        h.sub.text = listOfNotNull("${r.client_prenom ?: ""} ${r.client_nom ?: ""}".trim().ifEmpty { null }, r.date_reservation).joinToString(" • ")
        h.right.text = r.statut ?: ""
    }

    override fun getItemCount(): Int = data.size
}
