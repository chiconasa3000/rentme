package com.rentback.rentas.services.model

import jakarta.persistence.*

@Entity
@Table(name="services")
data class ServiceEntity(
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	val id: Long = 0,

	@Column(nullable = false, unique = true)
	val name: String,

	@Column(name = "is_tenant_service", nullable = false)
	val isTenantService: Boolean = true
)
