package com.rentback.rentas.services.dto

import java.math.BigDecimal
import java.time.LocalDate

data class CreateTenantPaymentRequest(
    val tenantId: Long,
    val amountPaid: BigDecimal,
    val paymentDate: LocalDate,
    val billingMonth: String, // "YYYY-MM"
    val lateFee: BigDecimal = BigDecimal.ZERO
)

data class TenantPaymentResponse(
    val id: Long,
    val tenantId: Long,
    val amountPaid: BigDecimal,
    val paymentDate: LocalDate,
    val billingMonth: String,
    val lateFee: BigDecimal
)
