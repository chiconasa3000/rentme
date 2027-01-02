package com.rentback.rentas.services.service

import com.rentback.rentas.services.dto.CreateTenantPaymentRequest
import com.rentback.rentas.services.model.TenantEntity
import com.rentback.rentas.services.model.TenantPaymentEntity
import com.rentback.rentas.services.repository.TenantPaymentRepository
import com.rentback.rentas.services.repository.TenantRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@ExtendWith(MockitoExtension::class)
class TenantPaymentServiceTest {

    @Mock
    lateinit var paymentRepository: TenantPaymentRepository

    @Mock
    lateinit var tenantRepository: TenantRepository

    @InjectMocks
    lateinit var paymentService: TenantPaymentService

    private fun sampleTenant(id: Long = 1L) = TenantEntity(
        id = id,
        name = "Juan Perez",
        monthlyRent = BigDecimal("1200.00"),
        dueDay = 5
    )

    @Test
    fun `registerPayment saves payment and returns response when request is valid`() {
        val tenant = sampleTenant(1L)
        val request = CreateTenantPaymentRequest(
            tenantId = 1L,
            amountPaid = BigDecimal("1200.00"),
            paymentDate = LocalDate.of(2027, 1, 5),
            billingMonth = "2027-01",
            lateFee = BigDecimal("0.00")
        )
        val savedPayment = TenantPaymentEntity(
            id = 10L,
            tenant = tenant,
            amountPaid = request.amountPaid,
            paymentDate = request.paymentDate,
            billingMonth = request.billingMonth,
            lateFee = request.lateFee
        )

        whenever(tenantRepository.findById(1L)).thenReturn(Optional.of(tenant))
        whenever(paymentRepository.save(any<TenantPaymentEntity>())).thenReturn(savedPayment)

        val response = paymentService.registerPayment(request)

        assertEquals(10L, response.id)
        assertEquals(1L, response.tenantId)
        assertEquals(BigDecimal("1200.00"), response.amountPaid)
        assertEquals(LocalDate.of(2027, 1, 5), response.paymentDate)
        assertEquals("2027-01", response.billingMonth)
        assertEquals(BigDecimal("0.00"), response.lateFee)
        verify(paymentRepository).save(any<TenantPaymentEntity>())
    }

    @Test
    fun `registerPayment throws when tenant does not exist`() {
        val request = CreateTenantPaymentRequest(
            tenantId = 99L,
            amountPaid = BigDecimal("1200.00"),
            paymentDate = LocalDate.of(2027, 1, 5),
            billingMonth = "2027-01"
        )

        whenever(tenantRepository.findById(99L)).thenReturn(Optional.empty())

        val ex = assertThrows<IllegalArgumentException> {
            paymentService.registerPayment(request)
        }

        assertTrue(ex.message!!.contains("99"))
        verify(paymentRepository, never()).save(any<TenantPaymentEntity>())
    }

    @Test
    fun `registerPayment throws when amountPaid is zero or negative`() {
        val tenant = sampleTenant(1L)
        val request = CreateTenantPaymentRequest(
            tenantId = 1L,
            amountPaid = BigDecimal("0.00"),
            paymentDate = LocalDate.of(2027, 1, 5),
            billingMonth = "2027-01"
        )

        whenever(tenantRepository.findById(1L)).thenReturn(Optional.of(tenant))

        assertThrows<IllegalArgumentException> {
            paymentService.registerPayment(request)
        }
        verify(paymentRepository, never()).save(any<TenantPaymentEntity>())
    }

    @Test
    fun `getPaymentsByTenant maps entities to responses`() {
        val tenant = sampleTenant(1L)
        val payment = TenantPaymentEntity(
            id = 10L,
            tenant = tenant,
            amountPaid = BigDecimal("1250.00"),
            paymentDate = LocalDate.of(2027, 1, 7),
            billingMonth = "2027-01",
            lateFee = BigDecimal("50.00")
        )

        whenever(paymentRepository.findByTenantIdOrderByPaymentDateDesc(1L))
            .thenReturn(listOf(payment))

        val results = paymentService.getPaymentsByTenant(1L)

        assertEquals(1, results.size)
        assertEquals(10L, results[0].id)
        assertEquals(BigDecimal("50.00"), results[0].lateFee)
    }
}
