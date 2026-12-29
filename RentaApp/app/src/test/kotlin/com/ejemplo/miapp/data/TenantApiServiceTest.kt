package com.ejemplo.miapp.data

import com.ejemplo.miapp.data.model.Tenant
import com.ejemplo.miapp.data.model.toRequest
import com.ejemplo.miapp.data.remote.TenantApiService
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class TenantApiServiceTest {
	@Test
	fun `create list and update use backend tenant contract`() = runBlocking {
		MockWebServer().use { server ->
			val json = Json { ignoreUnknownKeys = true }
			val api = Retrofit.Builder()
				.baseUrl(server.url("/"))
				.addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
				.build()
				.create(TenantApiService::class.java)
			val response = """{"id":1,"name":"Ana Torres","email":null,"phone":null,"monthlyRent":1200.50,"dueDay":5}"""
			val tenant = Tenant(
				fullName = "Ana Torres",
				email = "ana@example.com",
				phoneNumber = "123456789",
				monthlyRent = 1200.50,
				paymentDueDay = 5
			)

			server.enqueue(MockResponse().setResponseCode(201).setBody(response))
			val created = api.createTenant(tenant.toRequest())
			val post = server.takeRequest()
			assertEquals("POST", post.method)
			assertEquals("/api/tenants", post.path)
			val body = json.parseToJsonElement(post.body.readUtf8()).jsonObject
			assertEquals(setOf("name", "email", "phone", "monthlyRent", "dueDay"), body.keys)
			assertEquals("123456789", body.getValue("phone").jsonPrimitive.content)
			assertEquals("Ana Torres", created.fullName)
			assertNull(created.email)
			assertNull(created.phoneNumber)
			assertEquals(5, created.paymentDueDay)

			server.enqueue(MockResponse().setBody("[$response]"))
			assertEquals(listOf(created), api.getTenants())
			assertEquals("/api/tenants", server.takeRequest().path)

			server.enqueue(MockResponse().setBody(response))
			assertEquals(created, api.updateTenant(1, created.toRequest()))
			val put = server.takeRequest()
			assertEquals("PUT", put.method)
			assertEquals("/api/tenants/1", put.path)
			assertEquals(
				setOf("name", "monthlyRent", "dueDay"),
				json.parseToJsonElement(put.body.readUtf8()).jsonObject.keys
			)
		}
	}
}
