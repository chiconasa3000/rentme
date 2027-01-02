package com.ejemplo.miapp.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ejemplo.miapp.ui.payments.RegisterPaymentScreen
import com.ejemplo.miapp.ui.services.ServicesScreen
import com.ejemplo.miapp.ui.services.ServicesViewModel
import com.ejemplo.miapp.ui.tenants.TenantFormScreen
import com.ejemplo.miapp.ui.tenants.TenantListScreen
import com.ejemplo.miapp.ui.tenants.TenantViewModel
import kotlinx.coroutines.launch

private object Routes {
    const val TENANTS = "tenants"
    const val SERVICES = "services"
    const val NEW_TENANT = "tenants/new"
    const val EDIT_TENANT = "tenants/{tenantId}/edit"
    const val PAYMENT = "tenants/{tenantId}/payment"
    fun editTenant(id: Long) = "tenants/$id/edit"
    fun payment(id: Long) = "tenants/$id/payment"
}

@Composable
fun RentaApp() {
    val navController = rememberNavController()
    val tenantViewModel: TenantViewModel = viewModel()
    val servicesViewModel: ServicesViewModel = viewModel()
    val currentEntry by navController.currentBackStackEntryAsState()
    val route = currentEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isTopLevel = route == Routes.TENANTS || route == Routes.SERVICES

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (isTopLevel) {
                NavigationBar {
                    NavigationBarItem(
                        selected = route == Routes.TENANTS,
                        onClick = {
                            navController.navigate(Routes.TENANTS) {
                                popUpTo(Routes.TENANTS)
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(Icons.Default.Person, contentDescription = null) },
                        label = { Text("Tenants") }
                    )
                    NavigationBarItem(
                        selected = route == Routes.SERVICES,
                        onClick = {
                            navController.navigate(Routes.SERVICES) {
                                popUpTo(Routes.TENANTS)
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = { Text("Services") }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(navController, startDestination = Routes.TENANTS, modifier = Modifier.padding(padding)) {
            composable(Routes.TENANTS) {
                Column(Modifier.fillMaxSize()) {
                    if (tenantViewModel.isLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
                    tenantViewModel.errorMessage?.let { error ->
                        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                            Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
                            TextButton(onClick = tenantViewModel::loadTenants) { Text("Retry") }
                        }
                    }
                    TenantListScreen(
                        tenants = tenantViewModel.tenants,
                        onAddTenantClick = {
                            tenantViewModel.clearError()
                            navController.navigate(Routes.NEW_TENANT)
                        },
                        onTenantClick = { tenant ->
                            tenant.id?.let {
                                tenantViewModel.clearError()
                                navController.navigate(Routes.editTenant(it))
                            }
                        },
                        onRegisterPaymentClick = { tenant ->
                            tenant.id?.let { navController.navigate(Routes.payment(it)) }
                        }
                    )
                }
            }
            composable(Routes.SERVICES) { ServicesScreen(servicesViewModel) }
            composable(Routes.NEW_TENANT) {
                BackHandler {
                    if (!tenantViewModel.isLoading) {
                        tenantViewModel.clearError()
                        navController.popBackStack()
                    }
                }
                TenantFormScreen(
                    onSave = { tenant -> tenantViewModel.saveTenant(tenant) { navController.popBackStack() } },
                    onCancel = { tenantViewModel.clearError(); navController.popBackStack() },
                    isSaving = tenantViewModel.isLoading,
                    saveError = tenantViewModel.errorMessage
                )
            }
            composable(Routes.EDIT_TENANT, arguments = listOf(navArgument("tenantId") { type = NavType.LongType })) { entry ->
                val tenantId = entry.arguments!!.getLong("tenantId")
                val tenant = tenantViewModel.tenants.find { it.id == tenantId }
                if (tenant == null) {
                    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (tenantViewModel.isLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
                        else {
                            Text(tenantViewModel.errorMessage ?: "Tenant not found.")
                            TextButton(onClick = tenantViewModel::loadTenants) { Text("Retry") }
                        }
                        TextButton(onClick = { navController.popBackStack() }) { Text("Back") }
                    }
                } else {
                    BackHandler {
                        if (!tenantViewModel.isLoading) {
                            tenantViewModel.clearError()
                            navController.popBackStack()
                        }
                    }
                    TenantFormScreen(
                        existingTenant = tenant,
                        onSave = { updated -> tenantViewModel.saveTenant(updated) { navController.popBackStack() } },
                        onCancel = { tenantViewModel.clearError(); navController.popBackStack() },
                        isSaving = tenantViewModel.isLoading,
                        saveError = tenantViewModel.errorMessage
                    )
                }
            }
            composable(Routes.PAYMENT, arguments = listOf(navArgument("tenantId") { type = NavType.LongType })) { entry ->
                RegisterPaymentScreen(
                    tenantId = entry.arguments!!.getLong("tenantId"),
                    onBack = { navController.popBackStack() },
                    onSaved = {
                        navController.popBackStack()
                        scope.launch { snackbarHostState.showSnackbar("Payment saved") }
                    }
                )
            }
        }
    }
}
