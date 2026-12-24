package com.rentback.rentas.services.repository

import com.rentback.rentas.services.model.ServiceEntity
import org.springframework.data.jpa.repository.JpaRepository

interface ServiceRepository : JpaRepository<ServiceEntity, Long>{
	fun findByIsTenantService(isTenantService: Boolean): List<ServiceEntity>
}
