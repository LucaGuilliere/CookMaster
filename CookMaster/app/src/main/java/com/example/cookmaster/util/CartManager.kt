package com.example.cookmaster.util

import com.example.cookmaster.data.Materiel
import com.example.cookmaster.data.ProduitCommande

data class CartItem(val product: Materiel, var qty: Int)

object CartManager {
    private val items = linkedMapOf<Int, CartItem>() // id -> item

    fun add(product: Materiel, qty: Int = 1) {
        val id = product.id
        val current = items[id]
        if (current == null) items[id] = CartItem(product, qty)
        else current.qty += qty
    }

    fun increase(id: Int) { items[id]?.let { it.qty++ } }
    fun decrease(id: Int) {
        items[id]?.let {
            it.qty--
            if (it.qty <= 0) items.remove(id)
        }
    }

    fun clear() = items.clear()
    fun list(): List<CartItem> = items.values.toList()
    fun isEmpty() = items.isEmpty()
    fun toPayload(): List<ProduitCommande> =
        items.values.map { ProduitCommande(it.product.id, it.qty) }
}
