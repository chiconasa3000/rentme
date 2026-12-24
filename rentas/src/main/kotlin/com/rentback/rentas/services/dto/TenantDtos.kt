package com.rentback.rentas.services.dto

import jakarta.validation.constraints.*
import java.math.BigDecimal

data class TenantRequest(
	@field:NotBlank(message = "Name is required")
	@field:Size(max=120,message="Name must be 150 characters or less")
	val name: String,

	@field:Email(message="Email must be valid")
	@field:Size(max=255, message="Email must be 150 characters or less")
	val email: String? = null,

	@field:Size(max=50,message="Phone must be 50 characters or less")
	val phone: String?=null,

	@field:NotNull(message="Monthly rent is required")
	@field:DecimalMin(value="0.01", message="Monthly rent must be greater than 0")
	@field:Digits(integer=12, fraction=2, message="Montly rent must have at most 2 decimal places")
	@field:NotNull(message="Due day is required")
	@field:Min(value=1, message="Due day must be between 1 and 31")
	@field:Max(value=31, message="Due day must be between 1 and 31")
	val dueDay: Int
)

data class TenantResponse(
	val id:Long,
	val name: String,
	val email: String?,
	val phone: String?,
	val monthlyRent: BigDecimal,
	val dueDay: Int
)

fun Tenant.toResponse() = TenantResponse(
	id = requiredNotNull(id),
	name = name,
	email = email,
	phone = phone,
	monthlyRent = monthlyRent,
	dueDay = dueDay.toInt()
)
