package com.rentback.rentas.services.controller

import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.net.URI
import com.rentback.rentas.services.service.TenantService
import com.rentback.rentas.services.dto.TenantRequest
import com.rentback.rentas.services.dto.TenantResponse

@RestController
@RequestMapping("/api/tenants")
class TenantController(private val tenantService: TenantService){

	@GetMapping
	fun getAll(): List<TenantResponse> = tenantService.findAll()

	@GetMapping("/{id}")
	fun getById(@PathVariable id: Long): TenantResponse = tenantService.findById(id)

	@PostMapping
	fun create(@Valid @RequestBody request: TenantRequest): ResponseEntity<TenantResponse>{
		val created = tenantService.create(request)
		return ResponseEntity
			.created(URI.create("/api/tenants/${created.id}"))
			.body(created)
	}

	@PutMapping("/{id}")
	fun update(
		@PathVariable id: Long,
		@Valid @RequestBody request: TenantRequest
	): TenantResponse = tenantService.update(id, request)
}
