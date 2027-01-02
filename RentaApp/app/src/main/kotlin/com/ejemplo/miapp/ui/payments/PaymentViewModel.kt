package com.ejemplo.miapp.ui.payments

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ejemplo.miapp.data.remote.CreatePaymentRequest
import com.ejemplo.miapp.data.remote.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class PaymentViewModel : ViewModel() {
    var isLoading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var saved by mutableStateOf(false)
        private set

    fun registerPayment(request: CreatePaymentRequest) {
        if (isLoading || saved) return
        isLoading = true
        error = null
        viewModelScope.launch {
            try {
                RetrofitClient.paymentApi.registerPayment(request)
                saved = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = "Failed to register payment: ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }
}
