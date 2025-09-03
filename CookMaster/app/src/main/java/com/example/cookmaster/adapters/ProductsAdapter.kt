// adapters/ProductsAdapter.kt
package com.example.cookmaster.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.cookmaster.R
import com.example.cookmaster.data.Materiel

class ProductsAdapter(
    private val onClick: (Materiel) -> Unit = {}
) : RecyclerView.Adapter<ProductsAdapter.VH>() {

    private var items: List<Materiel> = emptyList()

    fun submit(list: List<Materiel>) {
        items = list
        notifyDataSetChanged()
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val root: CardView = v as CardView
        val title: TextView = v.findViewById(R.id.tvTitle)
        val subtitle: TextView = v.findViewById(R.id.tvSubtitle)
        val right: TextView = v.findViewById(R.id.tvRight)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_event, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(h: VH, pos: Int) {
        val m = items[pos]
        h.title.text = m.nom
        h.subtitle.text = m.description ?: "—"
        h.right.text = m.prix?.let { String.format("€%.2f", it) } ?: "—"
        h.root.setOnClickListener { onClick(m) }
    }

    override fun getItemCount(): Int = items.size
}
