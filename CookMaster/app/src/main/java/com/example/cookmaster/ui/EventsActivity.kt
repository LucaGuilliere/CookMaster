package com.example.cookmaster.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.cookmaster.R
import com.example.cookmaster.adapters.EventsAdapter
import com.example.cookmaster.data.CreateResponse
import com.example.cookmaster.data.Evenement
import com.example.cookmaster.network.ApiClient
import com.example.cookmaster.network.ReservationCreate
import com.example.cookmaster.network.ReservationCreateV1
import com.example.cookmaster.network.ReservationCreated
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class EventsActivity : AppCompatActivity() {

    private lateinit var rv: RecyclerView
    private lateinit var sr: SwipeRefreshLayout
    private lateinit var adapter: EventsAdapter

    private val clientId = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_events)
        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "CookMaster"

        supportActionBar?.title = "Événements"

        rv = findViewById(R.id.rvEvents)
        sr = findViewById(R.id.swipe)

        rv.layoutManager = LinearLayoutManager(this)
        adapter = EventsAdapter { e -> onEventClick(e) }
        rv.adapter = adapter

        sr.setOnRefreshListener { load() }
        sr.isRefreshing = true
        load()
    }

    private fun load() {
        sr.isRefreshing = true
        lifecycleScope.launch {
            try {
                val data: List<Evenement> = withContext(Dispatchers.IO) {
                    ApiClient.api.getEvenements()
                }
                adapter.submit(data)
                if (data.isEmpty()) {
                    Toast.makeText(this@EventsActivity, "Aucun événement", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@EventsActivity, "Erreur: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                sr.isRefreshing = false
            }
        }
    }

    private fun onEventClick(e: Evenement) {
        val msg = buildString {
            appendLine(e.nom)
            if (!e.date_event.isNullOrBlank()) appendLine(e.date_event)
            if (e.prix != null) appendLine(String.format("€%.2f", e.prix))
            appendLine()
            append("Confirmer la réservation ?")
        }

        AlertDialog.Builder(this)
            .setTitle("Réserver")
            .setMessage(msg)
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Réserver") { _, _ ->
                createReservationAndGoToPayment(e)
            }
            .show()
    }

    private fun createReservationAndGoToPayment(e: Evenement) {
        lifecycleScope.launch {
            try {
                // --- Tentative v1 protégée par JWT ---
                val v1: ReservationCreated = withContext(Dispatchers.IO) {
                    ApiClient.api.createReservationV1(ReservationCreateV1(e.id))
                }
                val reservationId = v1.reservation_id ?: 0L
                val amount = v1.amount ?: e.prix?.toString() ?: "0"

                startActivity(
                    Intent(this@EventsActivity, PaymentActivity::class.java)
                        .putExtra("event_id", e.id.toLong())
                        .putExtra("reservation_id", reservationId)
                        .putExtra("amount", amount)
                )
            } catch (he: HttpException) {
                // 401/403 → fallback legacy (non auth)
                if (he.code() == 401 || he.code() == 403) {
                    try {
                        val legacy: com.example.cookmaster.network.CreateResponse = withContext(Dispatchers.IO) {
                            ApiClient.api.createReservation(ReservationCreate(client_id = clientId, evenement_id = e.id))
                        }
                        val reservationId = legacy.id ?: 0L
                        val amount = e.prix?.toString() ?: "0"

                        startActivity(
                            Intent(this@EventsActivity, PaymentActivity::class.java)
                                .putExtra("event_id", e.id.toLong())
                                .putExtra("reservation_id", reservationId)
                                .putExtra("amount", amount)
                        )
                    } catch (e2: Exception) {
                        Toast.makeText(this@EventsActivity, "Erreur legacy: ${e2.message}", Toast.LENGTH_LONG).show()
                    }
                } else {
                    Toast.makeText(this@EventsActivity, "Erreur: ${he.message()}", Toast.LENGTH_LONG).show()
                }
            } catch (ex: Exception) {
                Toast.makeText(this@EventsActivity, "Erreur: ${ex.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
