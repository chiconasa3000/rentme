package com.rentback.rentas.services.controller

import com.rentback.rentas.services.model.ServiceEntity
import com.rentback.rentas.services.repository.ServiceRepository
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

data class CreateServiceRequest(
	val name: String,
	val isTenantService: Boolean
)

@RestController
@RequestMapping("/api/services")
class ServiceController(
	private val serviceRepository: ServiceRepository
){
	// GET /api/services (optional filter: ?tenantOnly=true
	@GetMapping
	fun listServices(
		@RequestParam(required = false) tenantOnly: Boolean?
	): List<ServiceEntity>{
		return if(tenantOnly != null){
			serviceRepository.findByIsTenantService(tenantOnly)
		}else{
			serviceRepository.findAll()
		}
	}

	// POST /api/services
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	fun addService(@RequestBody request: CreateServiceRequest): ServiceEntity{
		val newService = ServiceEntity(
			name = request.name.trim(),
			isTenantService = request.isTenantService
		)

		return serviceRepository.save(newService)
	}
}
