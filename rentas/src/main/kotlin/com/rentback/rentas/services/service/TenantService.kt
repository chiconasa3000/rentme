package com.rentback.rentas.services.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import com.rentback.rentas.services.repository.TenantRepository
import com.rentback.rentas.services.dto.*
import com.rentback.rentas.services.model.TenantEntity
import com.rentback.rentas.services.exception.TenantNotFoundException

@Service
class TenantService(private val tenantRepository: TenantRepository){
	
	@Transactional(readOnly = true)
	fun findAll(): List<TenantResponse> = 
		tenantRepository.findAll().map{it.toResponse()}

	@Transactional(readOnly = true)
	fun findById(id: Long): TenantResponse = 
		tenantRepository.findById(id)
			.orElseThrow{TenantNotFoundException(id)}
			.toResponse()

	@Transactional
	fun create(request: TenantRequest): TenantResponse{
		val tenant = TenantEntity(
			name = request.name.trim(),
			email = request.email?.trim()?.takeIf {it.isNotEmpty()},
			phone = request.phone?.trim()?.takeIf {it.isNotEmpty()},
			monthlyRent = request.monthlyRent,
			dueDay = request.dueDay.toShort()
		)
		return tenantRepository.save(tenant).toResponse()
	}
	
	@Transactional
	fun update(id:Long, request:TenantRequest): TenantResponse{
		val tenant = tenantRepository.findById(id)
			.orElseThrow{TenantNotFoundException(id)}

		tenant.name = request.name.trim()
		tenant.email = request.email?.trim()?.takeIf { it.isNotEmpty() }
		tenant.phone = request.phone?.trim()?.takeIf { it.isNotEmpty() }
		tenant.monthlyRent = request.monthlyRent
		tenant.dueDay = request.dueDay.toShort()
		return tenantRepository.save(tenant).toResponse()
	}
}
