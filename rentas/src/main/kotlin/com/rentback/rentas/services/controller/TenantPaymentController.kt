package com.rentback.rentas.services.controller

import com.rentback.rentas.services.dto.CreateTenantPaymentRequest
import com.rentback.rentas.services.dto.TenantPaymentResponse
import com.rentback.rentas.services.service.TenantPaymentService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/payments")
class TenantPaymentController(
    private val paymentService: TenantPaymentService
) {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun registerPayment(@RequestBody request: CreateTenantPaymentRequest): TenantPaymentResponse =
        paymentService.registerPayment(request)

    @GetMapping("/tenant/{tenantId}")
    fun getByTenant(@PathVariable tenantId: Long): List<TenantPaymentResponse> =
        paymentService.getPaymentsByTenant(tenantId)
}
