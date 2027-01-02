package com.ejemplo.miapp.ui.payments

import androidx.activity.compose.BackHandler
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ejemplo.miapp.data.remote.CreatePaymentRequest
import java.math.BigDecimal
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterPaymentScreen(
    tenantId: Long,
    onSaved: () -> Unit,
    onBack: () -> Unit,
    viewModel: PaymentViewModel = viewModel()
) {
    var amountPaid by rememberSaveable { mutableStateOf("") }
    var paymentDate by rememberSaveable { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())) }
    var billingMonth by rememberSaveable { mutableStateOf(SimpleDateFormat("yyyy-MM", Locale.US).format(Date())) }
    var lateFee by rememberSaveable { mutableStateOf("0.00") }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    val isLoading = viewModel.isLoading

    LaunchedEffect(viewModel.saved) {
        if (viewModel.saved) onSaved()
    }

    BackHandler(enabled = isLoading) {}
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Register payment") },
                navigationIcon = {
                    IconButton(onClick = onBack, enabled = !isLoading) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Tenant #$tenantId", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = amountPaid, onValueChange = { amountPaid = it },
                label = { Text("Amount paid") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true, enabled = !isLoading, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = paymentDate, onValueChange = { paymentDate = it },
                label = { Text("Payment date (YYYY-MM-DD)") },
                singleLine = true, enabled = !isLoading, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = billingMonth, onValueChange = { billingMonth = it },
                label = { Text("Billing month (YYYY-MM)") },
                singleLine = true, enabled = !isLoading, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = lateFee, onValueChange = { lateFee = it },
                label = { Text("Late fee") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true, enabled = !isLoading, modifier = Modifier.fillMaxWidth()
            )
            (message ?: viewModel.error)?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = {
                    val amount = amountPaid.toBigDecimalOrNull()
                    val fee = lateFee.toBigDecimalOrNull()
                    message = when {
                        !validMoney(amount, allowZero = false) -> "Enter a valid amount greater than 0, with at most 2 decimal places."
                        !validMoney(fee, allowZero = true) -> "Enter a valid non-negative late fee, with at most 2 decimal places."
                        !validDate(paymentDate.trim(), "yyyy-MM-dd", Regex("\\d{4}-\\d{2}-\\d{2}")) -> "Enter a valid payment date (YYYY-MM-DD)."
                        !validDate(billingMonth.trim(), "yyyy-MM", Regex("\\d{4}-\\d{2}")) -> "Enter a valid billing month (YYYY-MM)."
                        else -> null
                    }
                    if (message == null) {
                        viewModel.registerPayment(
                            CreatePaymentRequest(tenantId, amount!!.toDouble(), paymentDate.trim(), billingMonth.trim(), fee!!.toDouble())
                        )
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (isLoading) "Saving..." else "Register payment") }
        }
    }
}

internal fun validMoney(value: BigDecimal?, allowZero: Boolean): Boolean =
    value != null && (if (allowZero) value >= BigDecimal.ZERO else value > BigDecimal.ZERO) &&
        value.scale() <= 2 && value.precision() - value.scale() <= 8

internal fun validDate(value: String, pattern: String, regex: Regex): Boolean {
    if (!regex.matches(value)) return false
    val format = SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }
    val position = ParsePosition(0)
    return format.parse(value, position) != null && position.index == value.length
}
