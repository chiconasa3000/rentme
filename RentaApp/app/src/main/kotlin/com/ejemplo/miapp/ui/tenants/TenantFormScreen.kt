package com.ejemplo.miapp.ui.tenants

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ejemplo.miapp.data.model.Tenant
import java.math.BigDecimal


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantFormScreen(
	existingTenant: Tenant? = null,
	onSave:(Tenant)->Unit,
	onCancel: ()->Unit,
	isSaving: Boolean = false,
	saveError: String? = null
){
	val isEditing = existingTenant != null

	var fullName by rememberSaveable { mutableStateOf(existingTenant?.fullName?:"")}
	var phoneNumber by rememberSaveable { mutableStateOf(existingTenant?.phoneNumber?:"")}
	var monthlyRent by rememberSaveable { mutableStateOf(existingTenant?.monthlyRent?.toString()?:"")}
	var paymentDueDay by rememberSaveable { mutableStateOf(existingTenant?.paymentDueDay?.toString()?:"1")}
	var errorMessage by rememberSaveable { mutableStateOf<String?>(null)}
	var email by rememberSaveable {mutableStateOf(existingTenant?.email?:"")}

	Scaffold(
		topBar = {
			TopAppBar(
				title = {Text(if(isEditing) "Edit Tenant" else "New Tenant")},
				navigationIcon = {
					IconButton(onClick = onCancel, enabled = !isSaving){
						Icon(Icons.AutoMirrored.Filled.ArrowBack,contentDescription="Back")
					}
				}
			)
		}
	){
		paddingValues ->
		Column(
			modifier = Modifier
				.fillMaxSize()
				.padding(paddingValues)
				.padding(16.dp)
				.verticalScroll(rememberScrollState()),
			verticalArrangement = Arrangement.spacedBy(12.dp)
		){
			OutlinedTextField(
				value = fullName,
				onValueChange = {fullName = it},
				label = {Text("Full Name")},
				singleLine = true,
				modifier = Modifier.fillMaxWidth()
			)

			OutlinedTextField(
				value = email,
				onValueChange = {email = it},
				label = {Text("Email")},
				keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
				singleLine = true,
				modifier = Modifier.fillMaxWidth()
			)

			OutlinedTextField(
				value = phoneNumber,
				onValueChange = {phoneNumber = it},
				label = {Text("Phone Number")},
				keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
				singleLine = true,
				modifier = Modifier.fillMaxWidth()
			)
			OutlinedTextField(
				value = monthlyRent,
				onValueChange = {monthlyRent = it},
				label = {Text("Monthly Rent Amount")},
				keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
				singleLine = true,
				modifier = Modifier.fillMaxWidth()
			)
			OutlinedTextField(
				value = paymentDueDay,
				onValueChange = {paymentDueDay = it},
				label = {Text("Payment Due Day (1-31)")},
				keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
				singleLine = true,
				modifier = Modifier.fillMaxWidth()
			)
			//Optional
			if(existingTenant?.updatedAt != null){
				Text(
					text = "Last updated: ${existingTenant.updatedAt}",
					style = MaterialTheme.typography.labelSmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
			}
			if(errorMessage != null || saveError != null){
				Text(
					text = errorMessage ?: saveError.orEmpty(),
					color = MaterialTheme.colorScheme.error,
					style = MaterialTheme.typography.bodySmall
				)
			}

			Spacer(modifier = Modifier.height(8.dp))

			Button(
				onClick = {
					val rentAmount = monthlyRent.toBigDecimalOrNull()
					val dueDayValue = paymentDueDay.toIntOrNull()

					when{
						fullName.isBlank() -> errorMessage = "Full name is required"
						fullName.trim().length > 120 -> errorMessage = "Full name must be 120 characters or less."
						email.isNotBlank() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> {
							errorMessage = "Enter a valid email address."
						}
						email.trim().length > 255 -> errorMessage = "Email must be 255 characters or less."
						phoneNumber.trim().length > 9 -> errorMessage = "Phone number must be 9 characters or less."
						rentAmount == null || rentAmount < BigDecimal("0.01") ||
							rentAmount.scale() > 2 || rentAmount.precision() - rentAmount.scale() > 10 ->
							errorMessage = "Enter a rent amount between 0.01 and 9999999999.99 with at most 2 decimal places."
						dueDayValue == null || dueDayValue !in 1..31 -> errorMessage = "Due day must be between 1 and 31"
						else ->{
							errorMessage = null
							onSave(
								Tenant(
									id  = existingTenant?.id,
									fullName = fullName.trim(),
									email = email.trim().ifEmpty { null },
									phoneNumber = phoneNumber.trim().ifEmpty { null },
									monthlyRent = rentAmount.toDouble(),
									paymentDueDay = dueDayValue,
									createdAt = existingTenant?.createdAt,
									updatedAt = existingTenant?.updatedAt
								)
							)
						}
					}
				},
				modifier = Modifier.fillMaxWidth(),
				enabled = !isSaving
			){
				Text(if(isEditing) "Update Tenant" else "Save Tenant")
			}

		}
	}
}
