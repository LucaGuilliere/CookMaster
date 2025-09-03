package com.example.cookmaster.ui

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.cookmaster.MainActivity
import com.example.cookmaster.R
import com.example.cookmaster.network.ApiClient
import com.example.cookmaster.network.AuthLoginReq
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnLogin: MaterialButton
    private lateinit var progress: CircularProgressIndicator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        supportActionBar?.title = "Connexion"

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        progress = findViewById(R.id.progress)

        // Si on a déjà un token stocké, on peut passer direct au Main
        val prefs = getSharedPreferences("session", MODE_PRIVATE)
        val existingToken = prefs.getString("jwt", null)
        if (!existingToken.isNullOrBlank()) {
            ApiClient.setToken(existingToken)
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        btnLogin.setOnClickListener { doLogin() }

        etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                doLogin()
                true
            } else {
                false
            }
        }
    }

    private fun doLogin() {
        val email = etEmail.text?.toString()?.trim().orEmpty()
        var pass = etPassword.text?.toString().orEmpty()
        val role = "client" // si tu veux un toggle client/prestataire plus tard, remplace ici.

        if (email.isBlank()) {
            etEmail.error = "Champ obligatoire"
            return
        }
        // Pour le rôle "client" on exige le mdp
        if (role == "client" && pass.isBlank()) {
            etPassword.error = "Champ obligatoire"
            return
        }
        // Pour "prestataire", ton API exige que mot_de_passe soit présent (non-falsy),
        // même s’il n’est pas vérifié. Si un jour tu passes role="prestataire",
        // assure-toi d’envoyer au moins "x".
        if (role == "prestataire" && pass.isBlank()) pass = "x"

        setLoading(true)

        lifecycleScope.launch {
            try {
                val resp = withContext(Dispatchers.IO) {
                    ApiClient.api.authLogin(AuthLoginReq(email = email, mot_de_passe = pass, role = role))
                }

                val token = resp.token
                if (token.isNullOrBlank()) {
                    Toast.makeText(this@LoginActivity, "Identifiants invalides", Toast.LENGTH_LONG).show()
                    setLoading(false)
                    return@launch
                }

                // Sauvegarde session
                val clientId = resp.client?.id ?: 0
                val clientEmail = resp.client?.email.orEmpty()
                getSharedPreferences("session", MODE_PRIVATE).edit()
                    .putString("jwt", token)
                    .putInt("client_id", clientId)
                    .putString("client_email", clientEmail)
                    .apply()

                // Prépare l’intercepteur avec le token
                ApiClient.setToken(token)

                Toast.makeText(this@LoginActivity, "Bienvenue !", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                finish()

            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, "Erreur: ${e.message}", Toast.LENGTH_LONG).show()
                setLoading(false)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        progress.isVisible = loading
        btnLogin.isEnabled = !loading
        etEmail.isEnabled = !loading
        etPassword.isEnabled = !loading
    }
}
