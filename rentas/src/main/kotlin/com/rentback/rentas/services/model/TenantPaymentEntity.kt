package com.rentback.rentas.services.model

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDate
import java.time.OffsetDateTime

@Entity
@Table(name = "tenant_payments")
public class TenantPaymentEntity(
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	val id: Long = 0,

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "tenant_id", nullable = false)
	val tenant: TenantEntity,
	
	@Column(name="amount_paid", nullable = false, precision=10, scale=2)
	val amountPaid: BigDecimal,

	@Column(name = "payment_date", nullable = false)
	val paymentDate: LocalDate,

	@Column(name="billing_month", nullable=false, length=7)
	val billingMonth: String,

	@Column(name="late_fee", nullable=false, precision=10, scale=2)
	val lateFee: BigDecimal = BigDecimal.ZERO,

	@Column(name ="created_at", nullable=false, updatable=false)
	val createdAt: OffsetDateTime = OffsetDateTime.now()
)

