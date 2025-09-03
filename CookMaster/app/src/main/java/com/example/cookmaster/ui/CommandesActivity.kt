package com.example.cookmaster.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.cookmaster.R
import com.example.cookmaster.adapters.CommandesAdapter
import com.example.cookmaster.data.Commande
import com.example.cookmaster.network.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CommandesActivity : AppCompatActivity() {

    private lateinit var rv: RecyclerView
    private lateinit var sr: SwipeRefreshLayout
    private val adapter = CommandesAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_commandes)
        supportActionBar?.title = "Mes commandes"

        rv = findViewById(R.id.rvCommandes)
        sr = findViewById(R.id.swipe)

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        sr.setOnRefreshListener { load() }
        sr.isRefreshing = true
        load()
    }

    private fun load() {
        ApiClient.api.getCommandes().enqueue(object : Callback<List<Commande>> {
            override fun onResponse(call: Call<List<Commande>>, resp: Response<List<Commande>>) {
                sr.isRefreshing = false
                val all = resp.body().orEmpty()
                val onlyInProgress = all.filter { it.statut?.equals("en cours", ignoreCase = true) == true }
                adapter.submit(onlyInProgress)
                if (onlyInProgress.isEmpty()) {
                    Toast.makeText(this@CommandesActivity, "Aucune commande en cours", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<Commande>>, t: Throwable) {
                sr.isRefreshing = false
                Toast.makeText(this@CommandesActivity, "Erreur: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}
