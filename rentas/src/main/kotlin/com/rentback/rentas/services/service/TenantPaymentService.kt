package com.rentback.rentas.services.service

import com.rentback.rentas.services.dto.CreateTenantPaymentRequest
import com.rentback.rentas.services.dto.TenantPaymentResponse
import com.rentback.rentas.services.model.TenantPaymentEntity
import com.rentback.rentas.services.repository.TenantPaymentRepository
import com.rentback.rentas.services.repository.TenantRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TenantPaymentService(
    private val paymentRepository: TenantPaymentRepository,
    private val tenantRepository: TenantRepository
) {
    @Transactional
    fun registerPayment(request: CreateTenantPaymentRequest): TenantPaymentResponse {
        val tenant = tenantRepository.findById(request.tenantId)
            .orElseThrow { IllegalArgumentException("Tenant not found: ${request.tenantId}") }

        require(request.amountPaid > java.math.BigDecimal.ZERO) {
            "amountPaid must be greater than zero"
        }

        val saved = paymentRepository.save(
            TenantPaymentEntity(
                tenant = tenant,
                amountPaid = request.amountPaid,
                paymentDate = request.paymentDate,
                billingMonth = request.billingMonth,
                lateFee = request.lateFee
            )
        )

        return TenantPaymentResponse(
            id = requireNotNull(saved.id){"Payment id cannot be null after saving"},
            tenantId = requireNotNull(saved.tenant.id){"Tenant id cannot be null"},
            amountPaid = saved.amountPaid,
            paymentDate = saved.paymentDate,
            billingMonth = saved.billingMonth,
            lateFee = saved.lateFee
        )
    }

    fun getPaymentsByTenant(tenantId: Long): List<TenantPaymentResponse> =
        paymentRepository.findByTenantIdOrderByPaymentDateDesc(tenantId).map {
            TenantPaymentResponse(
                id = requireNotNull(it.id){"Payment id cannot be null after saving"},
                tenantId = requireNotNull(it.tenant.id){"Tenant id cannot be null"},
                amountPaid = it.amountPaid,
                paymentDate = it.paymentDate,
                billingMonth = it.billingMonth,
                lateFee = it.lateFee
            )
        }
}
