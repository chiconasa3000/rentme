package com.ejemplo.miapp.data.remote

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object RetrofitClient{
	// Use adb reverse tcp:8080 tcp:8080 to reach the local backend.
	private const val BASE_URL = "http://127.0.0.1:8080/"
	private val json = Json {
		ignoreUnknownKeys = true
	}

	val api: ServiceApi by lazy{
		Retrofit.Builder()
			.baseUrl(BASE_URL)
			.addConverterFactory(
				json.asConverterFactory("application/json".toMediaType())
			)
			.build()
			.create(ServiceApi::class.java)
	}
}
