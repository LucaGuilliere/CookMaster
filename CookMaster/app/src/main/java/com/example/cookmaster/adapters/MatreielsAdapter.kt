package com.example.cookmaster.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.cookmaster.R
import com.example.cookmaster.data.Materiel

class MaterielsAdapter(
    private val onAdd: (Materiel) -> Unit
) : RecyclerView.Adapter<MaterielsAdapter.VH>() {

    private val data = mutableListOf<Materiel>()

    fun submit(list: List<Materiel>) { data.clear(); data.addAll(list); notifyDataSetChanged() }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val card: CardView = v.findViewById(R.id.card)
        val title: TextView = v.findViewById(R.id.tvTitle)
        val sub: TextView = v.findViewById(R.id.tvSubtitle)
        val right: TextView = v.findViewById(R.id.tvRight)
        val btn: Button = v.findViewById(R.id.btnAdd)
    }

    override fun onCreateViewHolder(p: ViewGroup, vt: Int): VH =
        VH(LayoutInflater.from(p.context).inflate(R.layout.item_materiel, p, false))

    override fun onBindViewHolder(h: VH, i: Int) {
        val m = data[i]
        h.title.text = m.nom ?: "(Produit)"
        h.sub.text = (m.description ?: "").ifEmpty { "—" }
        h.right.text = "€%.2f".format(m.prix ?: 0.0)
        h.btn.isEnabled = (m.stock ?: 0) > 0
        h.btn.text = if ((m.stock ?: 0) > 0) "Ajouter" else "Rupture"
        h.btn.setOnClickListener { onAdd(m) }
    }

    override fun getItemCount() = data.size
}
