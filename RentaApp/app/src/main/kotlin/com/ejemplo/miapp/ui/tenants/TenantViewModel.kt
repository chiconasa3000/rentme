package com.ejemplo.miapp.ui.tenants

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.ejemplo.miapp.data.model.Tenant
import com.ejemplo.miapp.data.model.toRequest
import com.ejemplo.miapp.data.remote.RetrofitClient

class TenantViewModel: ViewModel(){
	var tenants by mutableStateOf<List<Tenant>>(emptyList())
		private set
	var isLoading by mutableStateOf(false)
		private set
	var errorMessage by mutableStateOf<String?>(null)
		private set

	init{
		loadTenants()
	}

	fun loadTenants(){
		viewModelScope.launch{
			isLoading = true
			errorMessage = null
			try{
				tenants = RetrofitClient.tenantApi.getTenants()
			}catch(e: Exception){
				errorMessage = "Failed to load tenants: ${e.localizedMessage}"
			}finally{
				isLoading = false
			}
		}
	}

	fun clearError(){
		errorMessage = null
	}

	fun saveTenant(tenant: Tenant, onSuccess: () -> Unit){
		viewModelScope.launch{
			isLoading = true
			errorMessage = null
			try{
				if(tenant.id == null){
					val created = RetrofitClient.tenantApi.createTenant(tenant.toRequest())
					tenants = tenants + created
				}else{
					val updated = RetrofitClient.tenantApi.updateTenant(tenant.id,tenant.toRequest())
					tenants = tenants.map{if(it.id==updated.id) updated else it}
				}
				onSuccess()
			}catch (e: Exception){
				errorMessage = "Failed to save tenant: ${e.localizedMessage}"
			}finally{
				isLoading = false
			}
		}
	}

}
