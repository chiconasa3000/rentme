package com.rentback.rentas.services

import com.rentback.rentas.services.controller.CreateServiceRequest
import com.rentback.rentas.services.model.ServiceEntity
import com.rentback.rentas.services.repository.ServiceRepository

import tools.jackson.databind.ObjectMapper

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ServiceControllerTest @Autowired constructor(
	private val mockMvc: MockMvc,
	private val objectMapper: ObjectMapper,
	private val serviceRepository: ServiceRepository
){
	@BeforeEach
	fun setup(){
		//Keep each test isolated
		serviceRepository.deleteAll()
		serviceRepository.flush()
		serviceRepository.saveAll(
			listOf(
				ServiceEntity(name = "Electricity", isTenantService = true),
				ServiceEntity(name = "Cable", isTenantService = false),
			)
		)
	}

	@Test
	fun `should list all service`(){
		mockMvc.get("/api/services")
			.andExpect{
				status{isOk()}
				jsonPath("$.length()"){value(2)}
				jsonPath("$[0].name"){value("Electricity")}
			}
	}

	@Test
	fun `should filter tenant-only services`(){
		mockMvc.get("/api/services?tenantOnly=true")
			.andExpect{
				status{isOk()}
				jsonPath("$.length()"){value(1)}
				jsonPath("$[0].name"){value("Electricity")}
			}
	}

	@Test
	fun `should create a new service`(){
		val request = CreateServiceRequest(name="Gas", isTenantService = true)
		mockMvc.post("/api/services"){
			contentType = MediaType.APPLICATION_JSON
			content = objectMapper.writeValueAsString(request)
		}.andExpect{
			status{isCreated()}
			jsonPath("$.id"){exists()}
			jsonPath("$.name"){value("Gas")}
			jsonPath("$.isTenantService"){value(true)}

		}
	}
}
