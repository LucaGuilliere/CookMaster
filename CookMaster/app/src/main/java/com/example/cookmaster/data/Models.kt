package com.example.cookmaster.data

// --- Evenements
data class Evenement(
    val id: Int,
    val nom: String?,
    val description: String?,
    val date_event: String?,
    val salle_id: Int?,
    val prestataire_id: Int?,
    val type: String?,
    val prix: Double?,
    // champs jointure si présent dans l’API:
    val salle_nom: String? = null,
    val prestataire_nom: String? = null
)

// --- Reservations (depuis /reservations join clients/evenements)
data class Reservation(
    val id: Int,
    val client_id: Int?,
    val evenement_id: Int?,
    val date_reservation: String?,
    val statut: String?,
    val client_nom: String? = null,
    val client_prenom: String? = null,
    val evenement_nom: String? = null
)

// --- Produits (materiels)
data class Materiel(
    val id: Int,
    val nom: String?,
    val description: String?,
    val prix: Double?,
    val stock: Int?
)

// --- Commandes (GET /commandes)
data class Commande(
    val id: Int,
    val date_commande: String?,
    val total: Double?,
    val statut: String?,
    val client_nom: String? = null,
    val client_prenom: String? = null
)

data class CommandeDetail(
    val materiel_id: Int,
    val nom: String?,
    val quantite: Int?,
    val prix_unitaire: Double?
)

data class CreateResponse(
    val reservation_id: Long? = null, // v1
    val amount: String? = null,       // v1
    val id: Long? = null,             // legacy
    val message: String? = null
)

data class Message(
    val id: Int,
    val client_id: Int,
    val prestataire_id: Int,
    val contenu: String,
    // v1
    val date_message: String? = null,
    // legacy
    val date_envoi: String? = null,
    val sender: String? = null // "client" | "prestataire" (legacy)
)

data class Prestataire(
    val id: Int,
    val nom: String?,
    val email: String? = null
)

data class Client(
    val id: Int,
    val nom: String?,
    val prenom: String?
)

data class ReservationCreateV1(val evenement_id: Int)

// --- Création commande
data class ProduitCommande(val id: Int, val quantite: Int)
data class CommandeCreateRequest(val client_id: Int, val produits: List<ProduitCommande>)
data class CommandeCreateResponse(val message: String?, val id: Int?)
