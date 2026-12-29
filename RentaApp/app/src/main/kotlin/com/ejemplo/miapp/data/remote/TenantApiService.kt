package com.ejemplo.miapp.data.remote

import retrofit2.http.*
import com.ejemplo.miapp.data.model.Tenant
import com.ejemplo.miapp.data.model.TenantRequest

interface TenantApiService {
    @GET("api/tenants")
    suspend fun getTenants(): List<Tenant>

    @POST("api/tenants")
    suspend fun createTenant(@Body tenant: TenantRequest): Tenant

    @PUT("api/tenants/{id}")
    suspend fun updateTenant(
        @Path("id") id: Long,
        @Body tenant: TenantRequest
    ): Tenant
}
