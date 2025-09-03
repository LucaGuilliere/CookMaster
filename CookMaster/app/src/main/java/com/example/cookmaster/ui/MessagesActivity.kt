package com.example.cookmaster.ui

import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.cookmaster.R
import com.example.cookmaster.adapters.MessagesAdapter
import com.example.cookmaster.data.Message
import com.example.cookmaster.network.ApiClient
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class MessagesActivity : AppCompatActivity() {

    private lateinit var rv: RecyclerView
    private lateinit var sr: SwipeRefreshLayout
    private lateinit var etMessage: TextInputEditText
    private lateinit var btnSend: ImageButton
    private lateinit var adapter: MessagesAdapter

    // Session
    private val prefs by lazy { getSharedPreferences("session", MODE_PRIVATE) }
    private val isClientRole by lazy { prefs.getString("role", "client") == "client" }
    private val myClientId by lazy { prefs.getInt("client_id", 0).takeIf { it > 0 } }
    private val myPrestataireId by lazy { prefs.getInt("prestataire_id", 0).takeIf { it > 0 } }

    // Avec quoi discuter ?
    private var chatPrestataireId: Int? = null
    private var chatClientId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_messages)
        supportActionBar?.title = "Messages"

        rv = findViewById(R.id.rvMessages)
        sr = findViewById(R.id.swipe)
        etMessage = findViewById(R.id.etMessage)
        btnSend = findViewById(R.id.btnSend)

        // Param par Intent, ex: putExtra("prestataire_id", 2)
        chatPrestataireId = intent.getIntExtra("prestataire_id", 0).takeIf { it > 0 }
        chatClientId = intent.getIntExtra("client_id", 0).takeIf { it > 0 }

        adapter = MessagesAdapter(isClientRole, myClientId, myPrestataireId)
        rv.layoutManager = LinearLayoutManager(this).apply { stackFromEnd = true }
        rv.adapter = adapter

        sr.setOnRefreshListener { load() }
        btnSend.setOnClickListener { send() }

        // Si rien de défini, et que tu es client, on te propose de choisir un prestataire
        if (isClientRole && chatPrestataireId == null) {
            pickPrestataireThenLoad()
        } else if (!isClientRole && chatClientId == null) {
            pickClientThenLoad()
        } else {
            sr.isRefreshing = true
            load()
        }
    }

    private fun pickPrestataireThenLoad() {
        lifecycleScope.launch {
            try {
                val list = withContext(Dispatchers.IO) { ApiClient.api.getPrestataires() }
                if (list.isEmpty()) {
                    Toast.makeText(this@MessagesActivity, "Aucun prestataire", Toast.LENGTH_LONG).show()
                    return@launch
                }
                val names = list.map { it.nom ?: "Prestataire ${it.id}" }.toTypedArray()
                AlertDialog.Builder(this@MessagesActivity)
                    .setTitle("Choisir un prestataire")
                    .setItems(names) { _, which ->
                        chatPrestataireId = list[which].id
                        sr.isRefreshing = true
                        load()
                    }.show()
            } catch (e: Exception) {
                Toast.makeText(this@MessagesActivity, "Erreur: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun pickClientThenLoad() {
        lifecycleScope.launch {
            try {
                val list = withContext(Dispatchers.IO) { ApiClient.api.getClients() }
                if (list.isEmpty()) {
                    Toast.makeText(this@MessagesActivity, "Aucun client", Toast.LENGTH_LONG).show()
                    return@launch
                }
                val names = list.map { "${it.prenom ?: ""} ${it.nom ?: ""}".trim().ifEmpty { "Client ${it.id}" } }.toTypedArray()
                AlertDialog.Builder(this@MessagesActivity)
                    .setTitle("Choisir un client")
                    .setItems(names) { _, which ->
                        chatClientId = list[which].id
                        sr.isRefreshing = true
                        load()
                    }.show()
            } catch (e: Exception) {
                Toast.makeText(this@MessagesActivity, "Erreur: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun load() {
        lifecycleScope.launch {
            try {
                val msgs: List<Message> = withContext(Dispatchers.IO) {
                    // 1) v1
                    runCatching {
                        if (isClientRole) {
                            ApiClient.api.getMessagesV1(clientId = null, prestataireId = chatPrestataireId)
                        } else {
                            ApiClient.api.getMessagesV1(clientId = chatClientId, prestataireId = null)
                        }
                    }.getOrElse { emptyList() }.ifEmpty {
                        // 2) fallback legacy (donne 'sender')
                        if (isClientRole && myClientId != null && chatPrestataireId != null) {
                            ApiClient.api.getMessagesLegacy(myClientId!!, chatPrestataireId!!)
                        } else if (!isClientRole && myPrestataireId != null && chatClientId != null) {
                            ApiClient.api.getMessagesLegacy(chatClientId!!, myPrestataireId!!)
                        } else emptyList()
                    }
                }
                adapter.submit(msgs)
                rv.scrollToPosition(maxOf(0, msgs.size - 1))
            } catch (e: HttpException) {
                Toast.makeText(this@MessagesActivity, "HTTP ${e.code()}", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(this@MessagesActivity, "Erreur: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                sr.isRefreshing = false
            }
        }
    }

    private fun send() {
        val text = etMessage.text?.toString()?.trim().orEmpty()
        if (text.isEmpty()) return

        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    // 1) v1 d’abord
                    runCatching {
                        if (isClientRole) {
                            requireNotNull(chatPrestataireId) { "prestataire_id manquant" }
                            ApiClient.api.sendMessageV1(mapOf(
                                "contenu" to text,
                                "prestataire_id" to chatPrestataireId!!
                            ))
                        } else {
                            requireNotNull(chatClientId) { "client_id manquant" }
                            ApiClient.api.sendMessageV1(mapOf(
                                "contenu" to text,
                                "client_id" to chatClientId!!
                            ))
                        }
                    }.getOrElse {
                        // 2) fallback legacy (nécessite sender)
                        if (isClientRole && myClientId != null && chatPrestataireId != null) {
                            ApiClient.api.sendMessageLegacy(mapOf(
                                "client_id" to myClientId!!,
                                "prestataire_id" to chatPrestataireId!!,
                                "sender" to "client",
                                "contenu" to text
                            ))
                        } else if (!isClientRole && myPrestataireId != null && chatClientId != null) {
                            ApiClient.api.sendMessageLegacy(mapOf(
                                "client_id" to chatClientId!!,
                                "prestataire_id" to myPrestataireId!!,
                                "sender" to "prestataire",
                                "contenu" to text
                            ))
                        } else {
                            throw it
                        }
                    }
                }
                etMessage.setText("")
                load()
            } catch (e: Exception) {
                Toast.makeText(this@MessagesActivity, "Erreur envoi: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
