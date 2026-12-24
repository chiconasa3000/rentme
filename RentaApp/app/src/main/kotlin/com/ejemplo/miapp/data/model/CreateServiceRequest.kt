package com.ejemplo.miapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class CreateServiceRequest(
	val name: String,
	val isTenantService: Boolean
)
