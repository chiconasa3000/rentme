package com.rentback.rentas.services.model

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.OffsetDateTime

@Entity
@Table(name = "tenants")
class TenantEntity(
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	val id: Long? = null,

	@Column(nullable = false, length = 120)
	var name: String,

	@Column(length = 255)
	var email: String? = null,

	@Column(length = 9)
	var phone: String? = null,

	@Column(name="monthly_rent", nullable=false, precision=12, scale=2)
	var monthlyRent: BigDecimal,

	@Column(name = "due_day", nullable=false)
	var dueDay: Short,

	@Column(name="created_at", nullable=false, updatable=false)
	val createdAt: OffsetDateTime = OffsetDateTime.now(),

	@Column(name="updated_at", nullable=false)
	var updatedAt: OffsetDateTime = OffsetDateTime.now()
){
	@PreUpdate
	fun onUpdate(){
		updatedAt = OffsetDateTime.now()
	}
}
