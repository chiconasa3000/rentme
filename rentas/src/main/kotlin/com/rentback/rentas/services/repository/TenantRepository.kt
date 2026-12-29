package com.rentback.rentas.services.repository

import org.springframework.data.jpa.repository.JpaRepository
import com.rentback.rentas.services.model.TenantEntity

interface TenantRepository : JpaRepository<TenantEntity,Long>
