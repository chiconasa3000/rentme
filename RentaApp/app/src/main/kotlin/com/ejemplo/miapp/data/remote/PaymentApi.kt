package com.ejemplo.miapp.data.remote

import retrofit2.http.Body
import retrofit2.http.POST
import kotlinx.serialization.Serializable

@Serializable
data class CreatePaymentRequest(
    val tenantId: Long,
    val amountPaid: Double,
    val paymentDate: String,  // "YYYY-MM-DD"
    val billingMonth: String, // "YYYY-MM"
    val lateFee: Double = 0.0
)

@Serializable
data class PaymentResponse(
    val id: Long,
    val tenantId: Long,
    val amountPaid: Double,
    val paymentDate: String,
    val billingMonth: String,
    val lateFee: Double
)

interface PaymentApi {
    @POST("api/payments")
    suspend fun registerPayment(@Body request: CreatePaymentRequest): PaymentResponse
}
