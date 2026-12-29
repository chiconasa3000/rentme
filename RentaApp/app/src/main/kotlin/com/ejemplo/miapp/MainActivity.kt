package com.ejemplo.miapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import com.ejemplo.miapp.ui.ServicesScreen
import com.ejemplo.miapp.ui.ServicesViewModel
import com.ejemplo.miapp.ui.TenantFormScreen
import com.ejemplo.miapp.ui.TenantViewModel
import com.ejemplo.miapp.ui.TenantListScreen
import com.ejemplo.miapp.data.model.Tenant


class MainActivity:ComponentActivity(){
	override fun onCreate(savedInstanceState: Bundle?){
		super.onCreate(savedInstanceState)
		setContent{
			MaterialTheme{
				Surface(
					modifier = Modifier.fillMaxSize(),
					color = MaterialTheme.colorScheme.background
				){
					// Service Services
					//val servicesViewModel: ServicesViewModel = viewModel()
					//ServicesScreen(viewModel = servicesViewModel)
					
					val tenantViewModel: TenantViewModel = viewModel()
					var showForm by remember {mutableStateOf(false)}
					var selectedTenant by remember {mutableStateOf<Tenant?>(null)}

					if(showForm){
						TenantFormScreen(
							existingTenant = selectedTenant,
							onSave = {tenantToSave -> tenantViewModel.saveTenant(tenantToSave){
									showForm = false
									selectedTenant = null
								}
							},
							onCancel = {
								showForm = false
								selectedTenant = null
								tenantViewModel.clearError()
							},
							isSaving = tenantViewModel.isLoading,
							saveError = tenantViewModel.errorMessage
						)
					}else{
						Column(modifier = Modifier.fillMaxSize()){
							if(tenantViewModel.isLoading){
								LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
							}
							tenantViewModel.errorMessage?.let{ error ->
								Text(
									text = error,
									color = MaterialTheme.colorScheme.error,
									modifier = Modifier.padding(16.dp)
								)
							}
							TenantListScreen(
								tenants = tenantViewModel.tenants,
								onAddTenantClick = {
									tenantViewModel.clearError()
									selectedTenant = null
									showForm = true
								},
								onTenantClick = { tenant ->
									tenantViewModel.clearError()
									selectedTenant = tenant
									showForm = true
								}
							)
						}
					}

				}
			}
		}
	}
}
