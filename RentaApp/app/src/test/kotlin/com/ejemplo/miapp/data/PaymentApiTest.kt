package com.ejemplo.miapp.data

import com.ejemplo.miapp.data.remote.CreatePaymentRequest
import com.ejemplo.miapp.data.remote.PaymentApi
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class PaymentApiTest {
    @Test
    fun `register payment uses backend contract`() = runBlocking {
        MockWebServer().use { server ->
            val json = Json { ignoreUnknownKeys = true }
            val api = Retrofit.Builder()
                .baseUrl(server.url("/"))
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(PaymentApi::class.java)
            server.enqueue(MockResponse().setResponseCode(201).setBody(
                """{"id":3,"tenantId":7,"amountPaid":1200.5,"paymentDate":"2026-12-10","billingMonth":"2026-12","lateFee":5.0}"""
            ))
            val payment = api.registerPayment(CreatePaymentRequest(7, 1200.5, "2026-12-10", "2026-12", 5.0))
            val request = server.takeRequest()
            assertEquals("POST", request.method)
            assertEquals("/api/payments", request.path)
            val body = json.parseToJsonElement(request.body.readUtf8()).jsonObject
            assertEquals(setOf("tenantId", "amountPaid", "paymentDate", "billingMonth", "lateFee"), body.keys)
            assertEquals("7", body.getValue("tenantId").jsonPrimitive.content)
            assertEquals(3L, payment.id)
            assertEquals(7L, payment.tenantId)
        }
    }
}
