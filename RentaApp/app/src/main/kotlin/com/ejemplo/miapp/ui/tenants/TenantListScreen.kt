package com.ejemplo.miapp.ui.tenants

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import com.ejemplo.miapp.data.model.Tenant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantListScreen(
	tenants: List<Tenant>,
	onAddTenantClick:() -> Unit,
	onTenantClick: (Tenant) -> Unit,
	onRegisterPaymentClick: (Tenant) -> Unit
){
	Scaffold(
		topBar = {
			TopAppBar(title = {Text("Tenants")})
		},
		floatingActionButton = {
			FloatingActionButton(onClick = onAddTenantClick){
				Icon(Icons.Default.Add, contentDescription = "Add Tenant")
			}
		}
	){
		paddingValues ->
			if(tenants.isEmpty()){
				Box(
					modifier = Modifier
						.fillMaxSize()
						.padding(paddingValues),
					contentAlignment = Alignment.Center
				){
					Text("No tenants yet. Tap + to add one.")
				}
			} else {
				LazyColumn(
					modifier = Modifier
						.fillMaxSize()
						.padding(paddingValues),
					contentPadding = PaddingValues(16.dp),
					verticalArrangement = Arrangement.spacedBy(12.dp)
				){
					items(tenants, key={it.id?: it.hashCode()}){tenant->
						TenantCard(
							tenant = tenant,
							onClick = {onTenantClick(tenant)},
							onRegisterPaymentClick = { onRegisterPaymentClick(tenant) }
						)
					}
				}
			}
	}
}

@Composable
private fun TenantCard(
	tenant: Tenant,
	onClick: ()->Unit,
	onRegisterPaymentClick: () -> Unit
){
	ElevatedCard(
		modifier = Modifier
			.fillMaxWidth()
			.clickable{onClick()}
	){
		Column {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(16.dp),
			verticalAlignment = Alignment.CenterVertically
		){
			Icon(
				imageVector = Icons.Default.Person,
				contentDescription = null,
				modifier = Modifier.size(40.dp),
				tint = MaterialTheme.colorScheme.primary
			)
			Spacer(modifier = Modifier.width(16.dp))
			Column(modifier = Modifier.weight(1f)){
				Text(
					text = tenant.fullName,
					style = MaterialTheme.typography.titleMedium,
					fontWeight = FontWeight.SemiBold
				)
				Text(
					text = tenant.email.orEmpty(),
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
				Text(
					text = "PhoneNumber ${tenant.phoneNumber.orEmpty()}",
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
				Text(
					text = "Due day: ${tenant.paymentDueDay} of each month",
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)

			}
			Text(
				text = "S/ ${tenant.monthlyRent}",
				style = MaterialTheme.typography.titleMedium,
				fontWeight = FontWeight.Bold,
				color = MaterialTheme.colorScheme.primary
			)
		}
		if (tenant.id != null) {
			TextButton(
				onClick = onRegisterPaymentClick,
				modifier = Modifier.align(Alignment.End).padding(end = 8.dp)
			) {
				Text("Register payment")
			}
		}
		}
	}
}
