package com.example.cookmaster.network
import com.example.cookmaster.data.*
import com.example.cookmaster.ui.CreateIntentResp
import com.example.cookmaster.ui.OkResp
import com.google.gson.annotations.SerializedName
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*

data class CreateResponse(val message: String, val id: Int)
data class ReservationCreate(val client_id: Int, val evenement_id: Int, val statut: String = "en attente")
data class AuthLoginReq(val email: String, val mot_de_passe: String, val role: String = "client")
data class ClientLite(val id: Int, val nom: String?, val prenom: String?, val email: String?)
data class AuthLoginResp(val token: String?, val role: String?, val client: ClientLite?)


data class CommandeItem(
    @SerializedName("materiel_id") val materielId: Int,
    @SerializedName("quantite") val quantite: Int
)

data class CommandeCreateRequestV1(
    @SerializedName("items") val items: List<CommandeItem>
)

data class CommandeCreateResponseV1(
    @SerializedName("commandeId") val commandeId: Int,
    @SerializedName("total") val total: Double
)

data class CommandeCreateRequest(val items: List<CommandeItem>)
data class CommandeCreateResponse(val commandeId: Int, val total: Any)

data class ReservationCreateV1(val evenement_id: Int)
data class ReservationCreated(val reservation_id: Int?, val amount: String?)

interface ApiService {

    @POST("api/v1/reservations")
    suspend fun createReservation(@Body body: ReservationCreate): CreateResponse

    @GET("api/v1/reservations/mine")
    fun getReservations(): Call<List<Reservation>>

    @GET("api/v1/produits")
    fun getProduits(): Call<List<Materiel>>

    @GET("api/v1/commandes/mine")
    fun getCommandes(): Call<List<Commande>>

    @GET("api/v1/commandes/{id}/details")
    fun getCommandeDetails(@Path("id") id: Int): Call<List<CommandeDetail>>

    @POST("api/v1/commandes")
    fun postCommandeV1(@Body req: CommandeCreateRequestV1): Call<CommandeCreateResponseV1>


    @GET("api/v1/evenements")
    suspend fun getEvenements(): List<Evenement>

    @POST("api/v1/auth/login")
    suspend fun authLogin(@Body body: AuthLoginReq): AuthLoginResp

    @POST("api/v1/reservations")
    suspend fun createReservationV1(@Body body: ReservationCreateV1): ReservationCreated

    @GET("api/v1/reservations/mine")
    suspend fun getMyReservations(): List<Any>

    @GET("api/v1/materiels")
    suspend fun getMaterielsV1(): List<Materiel>

    // (fallback legacy si besoin)
    @GET("produits")
    suspend fun getProduitsLegacy(): List<Materiel>

    @POST("api/v1/payments/stripe/reservation/intent")
    fun createStripeResaIntent(@Body body: Map<String, @JvmSuppressWildcards Any>): Call<CreateIntentResp>

    @POST("api/v1/payments/stripe/reservation/confirm")
    fun confirmStripeResa(@Body body: Map<String, @JvmSuppressWildcards Any>): Call<OkResp>

    // v1 (auth Bearer requis)
    @GET("api/v1/messages")
    suspend fun getMessagesV1(
        @Query("client_id") clientId: Int? = null,
        @Query("prestataire_id") prestataireId: Int? = null
    ): List<Message>

    @POST("api/v1/messages")
    suspend fun sendMessageV1(
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Message

    // Legacy (sans auth, avec sender)
    @GET("messages")
    suspend fun getMessagesLegacy(
        @Query("client_id") clientId: Int,
        @Query("prestataire_id") prestataireId: Int
    ): List<Message>

    @POST("messages")
    suspend fun sendMessageLegacy(
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Message

    @GET("prestataires")
    suspend fun getPrestataires(): List<Prestataire>

    @GET("clients")
    suspend fun getClients(): List<Client>



}