package com.rentback.rentas.services.exception

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.NOT_FOUND)
class TenantNotFoundException(id: Long) : RuntimeException("Tenant with id $id not found")

