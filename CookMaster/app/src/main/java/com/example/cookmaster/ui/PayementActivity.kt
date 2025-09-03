package com.example.cookmaster.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cookmaster.network.ApiClient
import com.stripe.android.PaymentConfiguration
import com.stripe.android.payments.paymentlauncher.PaymentResult
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.example.cookmaster.BuildConfig


data class CreateIntentResp(val clientSecret: String, val paymentIntentId: String, val reservation_id: Long)
data class OkResp(val ok: Boolean)

class PaymentActivity : AppCompatActivity() {

    private lateinit var paymentSheet: PaymentSheet
    private var paymentIntentId: String? = null
    private var reservationId: Long = 0
    private var eventId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Pas de layout nécessaire : on lance direct la feuille de paiement
        PaymentConfiguration.init(this, BuildConfig.STRIPE_PUBLISHABLE_KEY)
        paymentSheet = PaymentSheet(this, ::onPaymentResult)

        eventId = intent.getLongExtra("event_id", 0L)
        if (eventId == 0L) { finish(); return }

        // 1) Créer un PaymentIntent côté serveur
        ApiClient.api.createStripeResaIntent(mapOf("evenement_id" to eventId))
            .enqueue(object : Callback<CreateIntentResp> {
                override fun onResponse(call: Call<CreateIntentResp>, resp: Response<CreateIntentResp>) {
                    val body = resp.body()
                    if (!resp.isSuccessful || body == null) {
                        Toast.makeText(this@PaymentActivity, "Erreur serveur", Toast.LENGTH_LONG).show()
                        finish(); return
                    }
                    paymentIntentId = body.paymentIntentId
                    reservationId = body.reservation_id

                    // 2) Ouvrir PaymentSheet
                    paymentSheet.presentWithPaymentIntent(
                        body.clientSecret,
                        PaymentSheet.Configuration(merchantDisplayName = "CookMaster")
                    )
                }
                override fun onFailure(call: Call<CreateIntentResp>, t: Throwable) {
                    Toast.makeText(this@PaymentActivity, "Erreur réseau: ${t.message}", Toast.LENGTH_LONG).show()
                    finish()
                }
            })
    }

    private fun onPaymentResult(result: PaymentSheetResult) {
        when (result) {
            is PaymentSheetResult.Completed -> {
                // 3) Confirmer côté serveur (met à jour la réservation)
                val pid = paymentIntentId ?: return finish()
                ApiClient.api.confirmStripeResa(
                    mapOf("payment_intent_id" to pid, "reservation_id" to reservationId)
                ).enqueue(object : Callback<OkResp> {
                    override fun onResponse(call: Call<OkResp>, resp: Response<OkResp>) {
                        Toast.makeText(this@PaymentActivity, "Paiement confirmé ✅", Toast.LENGTH_LONG).show()
                        finish()
                    }
                    override fun onFailure(call: Call<OkResp>, t: Throwable) {
                        Toast.makeText(this@PaymentActivity, "Confirm KO: ${t.message}", Toast.LENGTH_LONG).show()
                        finish()
                    }
                })
            }
            is PaymentSheetResult.Canceled -> { Toast.makeText(this, "Paiement annulé", Toast.LENGTH_SHORT).show(); finish() }
            is PaymentSheetResult.Failed -> { Toast.makeText(this, "Erreur: ${result.error.message}", Toast.LENGTH_LONG).show(); finish() }
        }
    }
}
