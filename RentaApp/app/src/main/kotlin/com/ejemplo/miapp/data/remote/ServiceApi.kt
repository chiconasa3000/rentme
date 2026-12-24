package com.ejemplo.miapp.data.remote

import com.ejemplo.miapp.data.model.CreateServiceRequest
import com.ejemplo.miapp.data.model.ServiceItem
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ServiceApi{
	@GET("api/services")
	suspend fun getServices(): List<ServiceItem>

	@POST("api/services")
	suspend fun addService(@Body request: CreateServiceRequest): ServiceItem
}
