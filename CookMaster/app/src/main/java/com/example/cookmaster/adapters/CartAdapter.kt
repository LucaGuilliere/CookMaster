package com.example.cookmaster.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cookmaster.R
import com.example.cookmaster.util.CartItem

class CartAdapter(
    private val onIncrease: (Int) -> Unit,
    private val onDecrease: (Int) -> Unit
) : RecyclerView.Adapter<CartAdapter.VH>() {

    private val data = mutableListOf<CartItem>()

    fun submit(list: List<CartItem>) { data.clear(); data.addAll(list); notifyDataSetChanged() }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val title: TextView = v.findViewById(R.id.tvTitle)
        val price: TextView = v.findViewById(R.id.tvPrice)
        val qty: TextView = v.findViewById(R.id.tvQty)
        val btnPlus: ImageButton = v.findViewById(R.id.btnPlus)
        val btnMinus: ImageButton = v.findViewById(R.id.btnMinus)
    }

    override fun onCreateViewHolder(p: ViewGroup, vt: Int): VH =
        VH(LayoutInflater.from(p.context).inflate(R.layout.item_cart, p, false))

    override fun onBindViewHolder(h: VH, i: Int) {
        val it = data[i]
        h.title.text = it.product.nom ?: "(Produit)"
        h.price.text = "€%.2f".format(it.product.prix ?: 0.0)
        h.qty.text = it.qty.toString()
        h.btnPlus.setOnClickListener { _ -> onIncrease(it.product.id) }
        h.btnMinus.setOnClickListener { _ -> onDecrease(it.product.id) }
    }

    override fun getItemCount() = data.size
}
