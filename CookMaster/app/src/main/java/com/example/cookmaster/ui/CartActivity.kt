package com.example.cookmaster.ui

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cookmaster.R
import com.example.cookmaster.adapters.CartAdapter
import com.example.cookmaster.network.ApiClient
import com.example.cookmaster.util.CartManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.example.cookmaster.network.CommandeItem
import com.example.cookmaster.network.CommandeCreateRequestV1
import com.example.cookmaster.network.CommandeCreateResponseV1



class CartActivity : AppCompatActivity() {

    private lateinit var rv: RecyclerView
    private lateinit var tvTotal: TextView
    private lateinit var btnCheckout: Button

    private val adapter = CartAdapter(
        onIncrease = { id -> CartManager.increase(id); refresh() },
        onDecrease = { id -> CartManager.decrease(id); refresh() }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)
        supportActionBar?.title = "Panier & Commandes"

        rv = findViewById(R.id.rvCart)
        tvTotal = findViewById(R.id.tvTotal)
        btnCheckout = findViewById(R.id.btnCheckout)

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        btnCheckout.setOnClickListener { placeOrder() }

        refresh()
    }

    private fun refresh() {
        val items = CartManager.list()
        adapter.submit(items)

        // Calcule le total local (prix peut être Double? selon ton modèle)
        val total = items.sumOf { (it.product.prix ?: 0.0) * it.qty }
        tvTotal.text = "Total: €%.2f".format(total)

        btnCheckout.isEnabled = items.isNotEmpty()
    }

    private fun placeOrder() {
        val lines = CartManager.list()
        if (lines.isEmpty()) {
            Toast.makeText(this, "Panier vide", Toast.LENGTH_SHORT).show()
            return
        }

        // Transforme le panier -> payload attendu par l’API V1
        val req = com.example.cookmaster.network.CommandeCreateRequestV1(
            items = lines.map { line ->
                com.example.cookmaster.network.CommandeItem(
                    materielId = line.product.id ?: 0,
                    quantite = line.qty
                )
            }
        )

        btnCheckout.isEnabled = false
        ApiClient.api.postCommandeV1(req).enqueue(object :
            retrofit2.Callback<com.example.cookmaster.network.CommandeCreateResponseV1> {

            override fun onResponse(
                call: retrofit2.Call<com.example.cookmaster.network.CommandeCreateResponseV1>,
                resp: retrofit2.Response<com.example.cookmaster.network.CommandeCreateResponseV1>
            ) {
                btnCheckout.isEnabled = true
                if (resp.isSuccessful) {
                    val body = resp.body()
                    CartManager.clear()
                    refresh()
                    Toast.makeText(
                        this@CartActivity,
                        "Commande #${body?.commandeId} – Total €${String.format("%.2f", body?.total ?: 0.0)}",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    Toast.makeText(this@CartActivity, "Échec commande (${resp.code()})", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(
                call: retrofit2.Call<com.example.cookmaster.network.CommandeCreateResponseV1>,
                t: Throwable
            ) {
                btnCheckout.isEnabled = true
                Toast.makeText(this@CartActivity, "Erreur: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

}
