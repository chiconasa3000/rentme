package com.ejemplo.miapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Tenant(
	val id: Long? = null,
	@SerialName("name")
	val fullName: String,
	val email: String? = null,
	@SerialName("phone")
	val phoneNumber: String? = null,
	val monthlyRent: Double,
	@SerialName("dueDay")
	val paymentDueDay: Int,
	val createdAt: String? = null,
	val updatedAt: String? = null
)

@Serializable
data class TenantRequest(
	@SerialName("name") val fullName: String,
	val email: String? = null,
	@SerialName("phone") val phoneNumber: String? = null,
	val monthlyRent: Double,
	@SerialName("dueDay") val paymentDueDay: Int
)

fun Tenant.toRequest() = TenantRequest(
	fullName = fullName,
	email = email,
	phoneNumber = phoneNumber,
	monthlyRent = monthlyRent,
	paymentDueDay = paymentDueDay
)
