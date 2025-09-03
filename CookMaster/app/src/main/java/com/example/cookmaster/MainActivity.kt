package com.example.cookmaster

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.example.cookmaster.ui.*
import androidx.core.content.edit

class MainActivity: AppCompatActivity() {

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setContentView(R.layout.activity_main)

        // ===== Toolbar =====
        val tb = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(tb)

        // ===== Boutons de la page =====
        findViewById<Button>(R.id.btnEvents).setOnClickListener { startActivity(Intent(this, EventsActivity::class.java)) }
        findViewById<Button>(R.id.btnResa).setOnClickListener { startActivity(Intent(this, ReservationsActivity::class.java)) }
        findViewById<Button>(R.id.btnShop).setOnClickListener { startActivity(Intent(this, ShopActivity::class.java)) }
        findViewById<Button>(R.id.btnOrders).setOnClickListener { startActivity(Intent(this, CommandesActivity::class.java)) }
        findViewById<Button>(R.id.btnMessages).setOnClickListener { startActivity(Intent(this, MessagesActivity::class.java)) }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                // 1) Efface le token en mémoire
                try {
                    // si tu as une méthode dans ApiClient :
                    com.example.cookmaster.network.ApiClient.setToken(null)
                } catch (_: Throwable) { /* ignore si absent */ }

                // 2) Efface les prefs locales
                getSharedPreferences("auth", MODE_PRIVATE)
                    .edit() {
                        remove("token")
                            .remove("role")
                    }

                // 3) Retour à l’écran de login (et purge de la back stack)
                startActivity(
                    Intent(this, LoginActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                )
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
