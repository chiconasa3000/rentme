package com.ejemplo.miapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ServiceItem(
	val id: Long = 0,
	val name: String,
	val isTenantService:Boolean
)

