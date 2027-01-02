package com.ejemplo.miapp.ui.services

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@Composable
fun ServicesScreen(viewModel: ServicesViewModel){
	val services by viewModel.services.collectAsState()
	val error by viewModel.error.collectAsState()

	var newServiceName by remember {mutableStateOf("")}
	var isTenantService by remember {mutableStateOf(true)}

	Column(
		modifier = Modifier
			.fillMaxSize()
			.padding(16.dp)
	){
		Text("Add Service", style=MaterialTheme.typography.titleLarge)
		Spacer(modifier = Modifier.height(8.dp))

		OutlinedTextField(
			value = newServiceName,
			onValueChange = {newServiceName = it},
			label = {Text("Service Name (e.g., Gas,Cable)")},
			singleLine = true,
			modifier = Modifier.fillMaxWidth()
		)

		Row(
			verticalAlignment = Alignment.CenterVertically,
			modifier = Modifier.padding(vertical = 8.dp)
		){
			Checkbox(
				checked = isTenantService,
				onCheckedChange = {isTenantService = it}
			)
			Text("Tenant Service uncheck for landlord-only")
		}

		Button(
			onClick = {
				viewModel.addService(newServiceName, isTenantService)
				newServiceName = ""
			},
			modifier = Modifier.fillMaxWidth()
		){
			Text("Add Service")
		}

		error?.let{
			Spacer(modifier = Modifier.height(8.dp))
			Text(text=it, color=MaterialTheme.colorScheme.error)
		}

		Spacer(modifier = Modifier.height(16.dp))
		HorizontalDivider()
		Spacer(modifier = Modifier.height(16.dp))

		Text("Services", style = MaterialTheme.typography.titleLarge)

		LazyColumn(modifier = Modifier.fillMaxSize()){
			items(services, key = {it.id}){ service ->
				ListItem(
					headlineContent = {Text(service.name)},
					supportingContent = {
						Text(if(service.isTenantService)"Tenant Service" else "Landlord only")
					}
				)
				HorizontalDivider()
			}
		}
	}
}
