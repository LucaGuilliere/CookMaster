package com.example.cookmaster.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.cookmaster.R
import com.example.cookmaster.adapters.ReservationsAdapter
import com.example.cookmaster.data.Reservation
import com.example.cookmaster.network.ApiClient
import com.google.android.material.appbar.MaterialToolbar
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ReservationsActivity : AppCompatActivity() {

    private lateinit var rv: RecyclerView
    private lateinit var sr: SwipeRefreshLayout
    private lateinit var tvEmpty: TextView
    private val adapter = ReservationsAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reservations)

        // Toolbar avec logo + retour
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Mes réservations" // ou laisse le titre XML
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        rv = findViewById(R.id.rvReservations)
        sr = findViewById(R.id.swipe)
        tvEmpty = findViewById(R.id.empty)

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        sr.setOnRefreshListener { load() }
        sr.isRefreshing = true
        load()
    }

    private fun load() {
        ApiClient.api.getReservations().enqueue(object : Callback<List<Reservation>> {
            override fun onResponse(
                call: Call<List<Reservation>>,
                resp: Response<List<Reservation>>
            ) {
                sr.isRefreshing = false
                val items = resp.body().orEmpty()
                adapter.submit(items)
                tvEmpty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
            }

            override fun onFailure(call: Call<List<Reservation>>, t: Throwable) {
                sr.isRefreshing = false
                Toast.makeText(this@ReservationsActivity, "Erreur: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}
