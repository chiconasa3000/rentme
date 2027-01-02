package com.rentback.rentas.services.repository

import com.rentback.rentas.services.model.TenantPaymentEntity
import org.springframework.data.jpa.repository.JpaRepository

interface TenantPaymentRepository : JpaRepository<TenantPaymentEntity, Long>{
	fun findByTenantIdOrderByPaymentDateDesc(tenantId: Long): List<TenantPaymentEntity>
}


