package com.rentback.rentas.services.repository

import org.springframework.data.jpa.repository.JpaRepository

interface TenantRepository : JpaRepository<Tenant,Long>
