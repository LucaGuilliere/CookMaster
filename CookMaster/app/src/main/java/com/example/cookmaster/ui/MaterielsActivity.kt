package com.example.cookmaster.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cookmaster.R
import com.example.cookmaster.adapters.MaterielsAdapter
import com.example.cookmaster.network.ApiClient
import com.example.cookmaster.data.Materiel
import com.example.cookmaster.util.CartManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.floatingactionbutton.FloatingActionButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MaterielsActivity : AppCompatActivity() {

    private lateinit var rv: RecyclerView
    private lateinit var sr: SwipeRefreshLayout
    private lateinit var fab: FloatingActionButton
    private val adapter = MaterielsAdapter(onAdd = {
        CartManager.add(it)
        Toast.makeText(this, "${it.nom ?: "Produit"} ajouté", Toast.LENGTH_SHORT).show()
    })

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_materiels)
        supportActionBar?.title = "Boutique"

        rv = findViewById(R.id.rvMateriels)
        sr = findViewById(R.id.swipe)
        fab = findViewById(R.id.fabCart)

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        fab.setOnClickListener { startActivity(Intent(this, CartActivity::class.java)) }

        sr.setOnRefreshListener { load() }
        sr.isRefreshing = true
        load()
    }

    private fun load() {
        ApiClient.api.getProduits().enqueue(object : Callback<List<Materiel>> {
            override fun onResponse(call: Call<List<Materiel>>, resp: Response<List<Materiel>>) {
                sr.isRefreshing = false
                adapter.submit(resp.body().orEmpty())
            }
            override fun onFailure(call: Call<List<Materiel>>, t: Throwable) {
                sr.isRefreshing = false
                Toast.makeText(this@MaterielsActivity, "Erreur: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}
