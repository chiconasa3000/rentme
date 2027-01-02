package com.ejemplo.miapp.data.remote

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.ejemplo.miapp.data.remote.TenantApiService
import com.ejemplo.miapp.data.remote.ServiceApi

object RetrofitClient{
	// Use adb reverse tcp:8080 tcp:8080 to reach the local backend.
	private const val BASE_URL = "http://127.0.0.1:8080/"
	private val json = Json {
		ignoreUnknownKeys = true
	}
	
	private val okHttpClient:OkHttpClient by lazy{
		OkHttpClient.Builder()
		// Aqui agregar interceptores (ej. JWT, logging) y timeouts una sola vez
		.build()
	}

	private val retrofit: Retrofit by lazy{
		Retrofit.Builder()
			.baseUrl(BASE_URL)
			.client(okHttpClient)
			.addConverterFactory(
				json.asConverterFactory("application/json".toMediaType())
			)
			.build()
	}

	val tenantApi: TenantApiService by lazy{
		retrofit.create(TenantApiService::class.java)
	}

	val serviceApi: ServiceApi by lazy{
		retrofit.create(ServiceApi::class.java)
	}

	val paymentApi: PaymentApi by lazy {
		retrofit.create(PaymentApi::class.java)
	}
}
