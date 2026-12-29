package com.rentback.rentas.services

import tools.jackson.databind.ObjectMapper
import com.rentback.rentas.services.model.TenantEntity
import com.rentback.rentas.services.repository.TenantRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import java.math.BigDecimal


@SpringBootTest
@AutoConfigureMockMvc
class TenantControllerIntegrationTest(
	@Autowired private val mockMvc: MockMvc,
	@Autowired private val tenantRepository: TenantRepository,
	@Autowired private val objectMapper: ObjectMapper
){
	@BeforeEach
	fun cleanUp(){
		tenantRepository.deleteAll()
	}

	@Test
	fun `should create and retrieve tenant`(){
		val request = mapOf(
			"name" to "Ana Torres",
			"email" to "ana@example.com",
			"phone" to "943756845",
			"monthlyRent" to 1200.50,
			"dueDay" to 5
		)

		val postResult = mockMvc.perform(
			post("/api/tenants")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request))
		)
			.andExpect(status().isCreated)
			.andExpect(jsonPath("$.id").isNumber)
			.andExpect(jsonPath("$.name").value("Ana Torres"))
			.andExpect(jsonPath("$.monthlyRent").value(1200.50))
			.andExpect(jsonPath("$.dueDay").value(5))
			.andReturn()
		val id = objectMapper.readTree(postResult.response.contentAsString)["id"].asLong()
		mockMvc.perform(get("/api/tenants/$id"))
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.email").value("ana@example.com"))

		mockMvc.perform(get("/api/tenants"))
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.length()").value(1))
	}

	@Test
	fun `should fully replace tenant on PUT including clearing optional fields`(){
		val saved = tenantRepository.save(
			TenantEntity(
				name = "Carlos Perez",
				email = "carlos@example.com",
				phone = "999888777",
				monthlyRent = BigDecimal("850.00"),
				dueDay = 10
			)
		)

		val updateRequest = mapOf(
			"name" to "Carlos M. Perez",
			"monthlyRent" to 900.00,
			"dueDay" to 15
		)

		mockMvc.perform(
			put("/api/tenants/${saved.id}")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(updateRequest))
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.name").value("Carlos M. Perez"))
			.andExpect(jsonPath("$.email").doesNotExist())
			.andExpect(jsonPath("$.phone").doesNotExist())
			.andExpect(jsonPath("$.monthlyRent").value(900.00))
			.andExpect(jsonPath("$.dueDay").value(15))
	}

	@Test
	fun `should return 404 when tenant does not exist`(){
		mockMvc.perform(get("/api/tenants/99999"))
			.andExpect(status().isNotFound)
		val request = mapOf(
			"name" to "Ghost",
			"monthlyRent" to 500.00,
			"dueDay" to 1
		)
		mockMvc.perform(
			put("/api/tenants/99999")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request))
		)
			.andExpect(status().isNotFound)
	}

	@Test
	fun `should return 400 for invalid input`(){
		val invalidRequest = mapOf(
			"name" to "",
			"email" to "not-an-email",
			"monthlyRent" to -50.00,
			"dueDay" to 32
		)

		mockMvc.perform(
			post("/api/tenants")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(invalidRequest))
		)
			.andExpect(status().isBadRequest)
	}

	@Test
	fun `should reject values exceeding database column limits`(){
		val baseRequest = mapOf(
			"name" to "Ana",
			"monthlyRent" to 1200.50,
			"dueDay" to 5
		)
		for (request in listOf(
			baseRequest + ("phone" to "1234567890"),
			baseRequest + ("monthlyRent" to BigDecimal("10000000000.00")),
			baseRequest + ("monthlyRent" to BigDecimal("1.234"))
		)) {
			mockMvc.perform(
				post("/api/tenants")
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(request))
			).andExpect(status().isBadRequest)
		}
	}
}
