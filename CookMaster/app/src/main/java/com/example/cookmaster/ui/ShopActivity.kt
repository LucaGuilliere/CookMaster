package com.example.cookmaster.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.cookmaster.R
import com.example.cookmaster.adapters.MaterielsAdapter
import com.example.cookmaster.data.Materiel
import com.example.cookmaster.network.ApiClient
import com.example.cookmaster.util.CartManager
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class ShopActivity : AppCompatActivity() {

    private lateinit var rv: RecyclerView
    private lateinit var sr: SwipeRefreshLayout
    private lateinit var empty: TextView

    private val adapter = MaterielsAdapter(onAdd = { item ->
        CartManager.add(item)
        Toast.makeText(this, "${item.nom ?: "Produit"} ajouté", Toast.LENGTH_SHORT).show()
    })

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // IMPORTANT : attache le layout avant les findViewById
        setContentView(R.layout.activity_shop)

        // Toolbar (logo + titre)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = getString(R.string.app_name)

        // Vue liste + empty + swipe
        rv = findViewById(R.id.rvShop)
        sr = findViewById(R.id.swipe)
        empty = findViewById(R.id.empty)

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        // FAB optionnel (si présent dans le XML)
        findViewById<FloatingActionButton?>(R.id.fabCart)?.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        sr.setOnRefreshListener { load() }
        sr.isRefreshing = true
        load()
    }

    private fun load() {
        sr.isRefreshing = true
        lifecycleScope.launch {
            try {
                var items: List<Materiel> = withContext(Dispatchers.IO) {
                    ApiClient.api.getMaterielsV1()
                }
                if (items.isEmpty()) {
                    // Fallback legacy si besoin
                    items = runCatching {
                        withContext(Dispatchers.IO) { ApiClient.api.getProduitsLegacy() }
                    }.getOrDefault(emptyList())
                }

                adapter.submit(items)
                empty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
            } catch (e: HttpException) {
                Toast.makeText(this@ShopActivity, "HTTP ${e.code()}", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(this@ShopActivity, "Erreur: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                sr.isRefreshing = false
            }
        }
    }
}
