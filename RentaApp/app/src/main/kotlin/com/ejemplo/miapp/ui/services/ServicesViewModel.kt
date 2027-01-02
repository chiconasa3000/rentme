package com.ejemplo.miapp.ui.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ejemplo.miapp.data.model.CreateServiceRequest
import com.ejemplo.miapp.data.remote.RetrofitClient
import com.ejemplo.miapp.data.model.ServiceItem

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ServicesViewModel : ViewModel(){
	private val _services = MutableStateFlow<List<ServiceItem>>(emptyList())
	val services: StateFlow<List<ServiceItem>> = _services

	private val _error = MutableStateFlow<String?>(null)
	val error: StateFlow<String?> = _error

	init{
		loadServices()
	}

	fun loadServices(){
		viewModelScope.launch{
			try{
				_error.value = null
				_services.value = RetrofitClient.serviceApi.getServices()
			}catch(e: Exception){
				_error.value = "Failed to load services: ${e.message}"
			}
		}
	}

	fun addService(name: String, isTenantService: Boolean){
		if(name.isBlank()) return
		viewModelScope.launch{
			try{
				_error.value = null
				val created = RetrofitClient.serviceApi.addService(
					CreateServiceRequest(name.trim(), isTenantService)
				)
				_services.value = _services.value + created
			}catch(e: Exception){
				_error.value = "Failed to add service: ${e.message}"
			}
		}
	}
}
