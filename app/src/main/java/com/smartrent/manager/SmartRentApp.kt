package com.smartrent.manager

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.outlined.Domain
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartrent.manager.data.DashboardSnapshot
import com.smartrent.manager.data.InvoiceSummary
import com.smartrent.manager.data.local.LeaseDocumentEntity
import com.smartrent.manager.data.local.MaintenanceIssueEntity
import com.smartrent.manager.data.local.PropertyEntity
import com.smartrent.manager.data.local.PropertyExpenseEntity
import com.smartrent.manager.data.local.RentPaymentEntity
import com.smartrent.manager.data.local.RentalUnitEntity
import com.smartrent.manager.data.local.TenantEntity
import com.smartrent.manager.ui.screens.DashboardScreen
import com.smartrent.manager.ui.screens.DocumentsScreen
import com.smartrent.manager.ui.screens.FinanceScreen
import com.smartrent.manager.ui.screens.IssuesScreen
import com.smartrent.manager.ui.screens.LoginScreen
import com.smartrent.manager.ui.screens.TenantsScreen
import com.smartrent.manager.ui.screens.UnitsScreen

data class NavDestination(
    val label: String,
    val icon: ImageVector,
    val destination: MainDestination
)

@Composable
fun SmartRentApp(viewModel: SmartRentViewModel) {
    val homeState by viewModel.homeState.collectAsStateWithLifecycle()
    val properties by viewModel.properties.collectAsStateWithLifecycle()
    val dashboard by viewModel.dashboardSnapshot.collectAsStateWithLifecycle()
    val tenants by viewModel.filteredTenants.collectAsStateWithLifecycle()
    val units by viewModel.filteredUnits.collectAsStateWithLifecycle()
    val payments by viewModel.filteredPayments.collectAsStateWithLifecycle()
    val issues by viewModel.filteredIssues.collectAsStateWithLifecycle()
    val expenses by viewModel.filteredExpenses.collectAsStateWithLifecycle()
    val documents by viewModel.leaseDocuments.collectAsStateWithLifecycle()
    val invoices by viewModel.invoiceSummaries.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(homeState.snackbarMessage) {
        val message = homeState.snackbarMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbar()
        }
    }

    if (!homeState.isAuthenticated) {
        LoginScreen(
            adminError = homeState.adminLoginError,
            tenantError = homeState.tenantLoginError,
            onLogin = viewModel::login
        )
        return
    }

    val currentTenant = tenants.firstOrNull { it.id == homeState.activeTenantId }

    SmartRentHome(
        properties = properties,
        homeState = homeState,
        dashboardSnapshot = dashboard,
        tenants = tenants,
        units = units,
        payments = payments,
        issues = issues,
        expenses = expenses,
        invoices = invoices,
        documents = documents,
        currentTenant = currentTenant,
        snackbarHostState = snackbarHostState,
        onDestinationChange = viewModel::setDestination,
        onPropertySelected = viewModel::setActiveProperty,
        onTenantSearch = viewModel::updateTenantSearch,
        onBillingMonthChange = viewModel::updateBillingMonth,
        onSignOut = viewModel::logout,
        onSaveProperty = viewModel::saveProperty,
        onDeleteProperty = viewModel::deleteProperty,
        onSaveTenant = viewModel::saveTenant,
        onDeleteTenant = viewModel::deleteTenant,
        onSaveUnit = viewModel::saveUnit,
        onDeleteUnit = viewModel::deleteUnit,
        onSavePayment = viewModel::savePayment,
        onDeletePayment = viewModel::deletePayment,
        onSaveExpense = viewModel::saveExpense,
        onDeleteExpense = viewModel::deleteExpense,
        onSaveIssue = viewModel::saveIssue,
        onDeleteIssue = viewModel::deleteIssue,
        onSaveLeaseDocument = viewModel::saveLeaseDocument,
        onDeleteLeaseDocument = viewModel::deleteLeaseDocument,
        onLeaseStatusChange = viewModel::updateLeaseStatus
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartRentHome(
    properties: List<PropertyEntity>,
    homeState: SmartRentHomeState,
    dashboardSnapshot: DashboardSnapshot,
    tenants: List<TenantEntity>,
    units: List<RentalUnitEntity>,
    payments: List<RentPaymentEntity>,
    issues: List<MaintenanceIssueEntity>,
    expenses: List<PropertyExpenseEntity>,
    invoices: List<InvoiceSummary>,
    documents: List<LeaseDocumentEntity>,
    currentTenant: TenantEntity?,
    snackbarHostState: SnackbarHostState,
    onDestinationChange: (MainDestination) -> Unit,
    onPropertySelected: (Long?) -> Unit,
    onTenantSearch: (String) -> Unit,
    onBillingMonthChange: (String) -> Unit,
    onSignOut: () -> Unit,
    onSaveProperty: (PropertyEntity) -> Unit,
    onDeleteProperty: (PropertyEntity) -> Unit,
    onSaveTenant: (TenantEntity) -> Unit,
    onDeleteTenant: (TenantEntity) -> Unit,
    onSaveUnit: (RentalUnitEntity) -> Unit,
    onDeleteUnit: (RentalUnitEntity) -> Unit,
    onSavePayment: (RentPaymentEntity) -> Unit,
    onDeletePayment: (RentPaymentEntity) -> Unit,
    onSaveExpense: (PropertyExpenseEntity) -> Unit,
    onDeleteExpense: (PropertyExpenseEntity) -> Unit,
    onSaveIssue: (MaintenanceIssueEntity) -> Unit,
    onDeleteIssue: (MaintenanceIssueEntity) -> Unit,
    onSaveLeaseDocument: (LeaseDocumentEntity) -> Unit,
    onDeleteLeaseDocument: (LeaseDocumentEntity) -> Unit,
    onLeaseStatusChange: (Long, Boolean, String, String) -> Unit
) {
    val isAdmin = homeState.userRole == UserRole.Admin
    val destinations = buildList {
        add(NavDestination("Dashboard", Icons.Outlined.Home, MainDestination.Dashboard))
        if (isAdmin) {
            add(NavDestination("Tenants", Icons.Outlined.People, MainDestination.Tenants))
            add(NavDestination("Units", Icons.Outlined.Domain, MainDestination.Units))
            add(NavDestination("Finance", Icons.AutoMirrored.Outlined.Assignment, MainDestination.Finance))
            add(NavDestination("Issues", Icons.Outlined.Handshake, MainDestination.Issues))
        } else {
            add(NavDestination("Finance", Icons.AutoMirrored.Outlined.Assignment, MainDestination.Finance))
        }
        add(NavDestination("Docs", Icons.Outlined.Description, MainDestination.Documents))
    }
    val tenantInvoices = if (isAdmin) invoices else invoices.filter { it.tenantId == homeState.activeTenantId }
    val tenantDocuments = if (isAdmin) documents else documents.filter { it.tenantId == homeState.activeTenantId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "SmartRent Manager",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                actions = {
                    if (isAdmin) {
                        com.smartrent.manager.ui.screens.PropertySelector(
                            properties = properties,
                            selectedPropertyId = homeState.activePropertyId,
                            onPropertySelected = { onPropertySelected(it) }
                        )
                    } else {
                        currentTenant?.let {
                            Text(
                                text = it.fullName,
                                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(end = 16.dp)
                            )
                        }
                    }
                    TextButton(onClick = onSignOut) {
                        Text("Sign out")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors()
            )
        },
        bottomBar = {
            NavigationBar {
                destinations.forEach { item ->
                    NavigationBarItem(
                        selected = homeState.selectedDestination == item.destination,
                        onClick = { onDestinationChange(item.destination) },
                        icon = { Icon(imageVector = item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Crossfade(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            targetState = homeState.selectedDestination
        ) { destination ->
            when (destination) {
                MainDestination.Dashboard -> DashboardScreen(
                    snapshot = dashboardSnapshot,
                    properties = properties,
                    units = units,
                    issues = issues,
                    expenses = expenses,
                    invoices = tenantInvoices,
                    documents = tenantDocuments,
                    currentTenant = currentTenant,
                    isAdmin = isAdmin,
                    onSaveProperty = onSaveProperty,
                    onDeleteProperty = onDeleteProperty
                )

                MainDestination.Tenants -> TenantsScreen(
                    tenants = tenants,
                    units = units,
                    documents = documents,
                    activePropertyId = homeState.activePropertyId,
                    searchQuery = homeState.tenantSearch,
                    onSearchChanged = onTenantSearch,
                    onSaveTenant = onSaveTenant,
                    onDeleteTenant = onDeleteTenant,
                    onSaveLeaseDocument = onSaveLeaseDocument,
                    onDeleteLeaseDocument = onDeleteLeaseDocument,
                    onLeaseStatusChange = onLeaseStatusChange
                )

                MainDestination.Units -> UnitsScreen(
                    units = units,
                    tenants = tenants,
                    onSaveUnit = onSaveUnit,
                    onDeleteUnit = onDeleteUnit
                )

                MainDestination.Finance -> FinanceScreen(
                    payments = payments,
                    expenses = expenses,
                    invoices = tenantInvoices,
                    billingMonth = homeState.selectedBillingMonth,
                    onBillingMonthChange = onBillingMonthChange,
                    onSavePayment = onSavePayment,
                    onDeletePayment = onDeletePayment,
                    onSaveExpense = onSaveExpense,
                    onDeleteExpense = onDeleteExpense,
                    canEdit = isAdmin
                )

                MainDestination.Issues -> IssuesScreen(
                    issues = issues,
                    tenants = tenants,
                    onSaveIssue = onSaveIssue,
                    onDeleteIssue = onDeleteIssue
                )

                MainDestination.Documents -> DocumentsScreen(
                    documents = documents,
                    tenants = tenants,
                    isAdmin = isAdmin,
                    currentTenantId = homeState.activeTenantId,
                    onSaveDocument = onSaveLeaseDocument,
                    onDeleteDocument = onDeleteLeaseDocument
                )
            }
        }
    }
}

