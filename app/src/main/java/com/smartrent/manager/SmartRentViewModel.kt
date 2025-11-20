package com.smartrent.manager

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.smartrent.manager.data.DashboardSnapshot
import com.smartrent.manager.data.InvoiceSummary
import com.smartrent.manager.data.SmartRentRepository
import com.smartrent.manager.data.local.LeaseDocumentEntity
import com.smartrent.manager.data.local.MaintenanceIssueEntity
import com.smartrent.manager.data.local.PropertyEntity
import com.smartrent.manager.data.local.PropertyExpenseEntity
import com.smartrent.manager.data.local.RentPaymentEntity
import com.smartrent.manager.data.local.RentalUnitEntity
import com.smartrent.manager.data.local.TenantEntity
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val ADMIN_USERNAME = "admin"
private const val ADMIN_PASSWORD = "SmartRent#11"

enum class MainDestination(val route: String) {
    Dashboard("dashboard"),
    Tenants("tenants"),
    Units("units"),
    Finance("finance"),
    Issues("issues"),
    Documents("documents")
}

enum class UserRole {
    Admin,
    Tenant
}

data class SmartRentHomeState(
    val isAuthenticated: Boolean = false,
    val selectedDestination: MainDestination = MainDestination.Dashboard,
    val activePropertyId: Long? = null,
    val activeTenantId: Long? = null,
    val userRole: UserRole = UserRole.Admin,
    val tenantSearch: String = "",
    val selectedBillingMonth: String = YearMonth.now().toString(),
    val snackbarMessage: String? = null,
    val adminLoginError: Boolean = false,
    val tenantLoginError: Boolean = false
)

class SmartRentViewModel(
    application: Application,
    private val repository: SmartRentRepository
) : AndroidViewModel(application) {

    private val _homeState = MutableStateFlow(SmartRentHomeState())
    val homeState: StateFlow<SmartRentHomeState> = _homeState.asStateFlow()

    private val formatter: DateTimeFormatter = DateTimeFormatter.ISO_DATE

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
        }
    }

    val properties = repository.properties.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val tenants = repository.tenants.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val units = repository.units.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val payments = repository.payments.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val issues = repository.issues.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val expenses = repository.expenses.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val leaseDocuments = repository.leaseDocuments.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val filteredTenants = combine(homeState, tenants) { state, tenants ->
        val propertyFiltered = tenants.filter { tenant ->
            val withinProperty = state.activePropertyId?.let { tenant.propertyId == it } ?: true
            val matchesQuery = state.tenantSearch.isBlank() ||
                tenant.fullName.contains(state.tenantSearch, ignoreCase = true)
            withinProperty && matchesQuery
        }
        if (state.userRole == UserRole.Tenant) {
            propertyFiltered.filter { it.id == state.activeTenantId }
        } else {
            propertyFiltered
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filteredUnits = combine(homeState, units) { state, units ->
        val baseUnits = units.filter { unit ->
            state.activePropertyId?.let { unit.propertyId == it } ?: true
        }
        if (state.userRole == UserRole.Tenant) {
            val tenantUnitId = state.activeTenantId?.let { id ->
                tenants.value.firstOrNull { it.id == id }?.unitId
            }
            tenantUnitId?.let { id -> baseUnits.filter { it.id == id } } ?: baseUnits
        } else {
            baseUnits
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filteredPayments = combine(homeState, payments) { state, payments ->
        val propertyFiltered = payments.filter { payment ->
            state.activePropertyId?.let { payment.propertyId == it } ?: true
        }
        if (state.userRole == UserRole.Tenant) {
            propertyFiltered.filter { it.tenantId == state.activeTenantId }
        } else {
            propertyFiltered
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filteredIssues = combine(homeState, issues) { state, issues ->
        val propertyFiltered = issues.filter { issue ->
            state.activePropertyId?.let { issue.propertyId == it } ?: true
        }
        if (state.userRole == UserRole.Tenant) {
            propertyFiltered.filter { it.tenantId == state.activeTenantId || it.tenantId == null }
        } else {
            propertyFiltered
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filteredExpenses = combine(homeState, expenses) { state, expenses ->
        expenses.filter { expense ->
            state.activePropertyId?.let { expense.propertyId == it } ?: true
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val dashboardSnapshot: StateFlow<DashboardSnapshot> = homeState
        .mapState { state -> repository.dashboardSnapshot(state.activePropertyId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardSnapshot())

    val invoiceSummaries: StateFlow<List<InvoiceSummary>> = homeState
        .mapState { state ->
            repository.invoiceSummaries(state.activePropertyId, state.selectedBillingMonth)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun login(username: String, password: String, role: UserRole) {
        when (role) {
            UserRole.Admin -> {
                val isValid = username.equals(ADMIN_USERNAME, true) && password == ADMIN_PASSWORD
                if (isValid) {
                    viewModelScope.launch {
                        repository.ensureSeedData()
                        val firstPropertyId = properties.value.firstOrNull()?.id
                        _homeState.value = _homeState.value.copy(
                            isAuthenticated = true,
                            userRole = UserRole.Admin,
                            activeTenantId = null,
                            activePropertyId = firstPropertyId,
                            adminLoginError = false,
                            tenantLoginError = false
                        )
                    }
                } else {
                    _homeState.value = _homeState.value.copy(
                        adminLoginError = true,
                        tenantLoginError = false
                    )
                }
            }

            UserRole.Tenant -> {
                viewModelScope.launch {
                    val tenant = repository.findTenantForPortal(username.trim(), password.trim())
                    if (tenant != null) {
                        _homeState.value = _homeState.value.copy(
                            isAuthenticated = true,
                            userRole = UserRole.Tenant,
                            activeTenantId = tenant.id,
                            activePropertyId = tenant.propertyId,
                            adminLoginError = false,
                            tenantLoginError = false,
                            selectedDestination = MainDestination.Documents
                        )
                    } else {
                        _homeState.value = _homeState.value.copy(
                            tenantLoginError = true,
                            adminLoginError = false
                        )
                    }
                }
            }
        }
    }

    fun logout() {
        _homeState.value = SmartRentHomeState()
    }

    fun setDestination(destination: MainDestination) {
        _homeState.value = _homeState.value.copy(selectedDestination = destination)
    }

    fun setActiveProperty(propertyId: Long?) {
        if (_homeState.value.userRole == UserRole.Tenant) return
        _homeState.value = _homeState.value.copy(activePropertyId = propertyId)
    }

    fun updateTenantSearch(query: String) {
        if (_homeState.value.userRole == UserRole.Tenant) return
        _homeState.value = _homeState.value.copy(tenantSearch = query)
    }

    fun updateBillingMonth(month: String) {
        _homeState.value = _homeState.value.copy(selectedBillingMonth = month)
    }

    fun clearSnackbar() {
        _homeState.value = _homeState.value.copy(snackbarMessage = null)
    }

    fun showSnackbar(message: String) {
        _homeState.value = _homeState.value.copy(snackbarMessage = message)
    }

    fun saveProperty(property: PropertyEntity) {
        viewModelScope.launch {
            repository.upsertProperty(property)
        }
    }

    fun deleteProperty(property: PropertyEntity) {
        viewModelScope.launch {
            repository.deleteProperty(property)
        }
    }

    fun saveTenant(tenant: TenantEntity) {
        viewModelScope.launch {
            repository.upsertTenant(tenant)
        }
    }

    fun deleteTenant(tenant: TenantEntity) {
        viewModelScope.launch {
            repository.deleteTenant(tenant)
        }
    }

    fun saveUnit(unit: RentalUnitEntity) {
        viewModelScope.launch {
            repository.upsertUnit(unit)
        }
    }

    fun deleteUnit(unit: RentalUnitEntity) {
        viewModelScope.launch {
            repository.deleteUnit(unit)
        }
    }

    fun savePayment(payment: RentPaymentEntity) {
        viewModelScope.launch {
            repository.upsertPayment(payment)
        }
    }

    fun deletePayment(payment: RentPaymentEntity) {
        viewModelScope.launch {
            repository.deletePayment(payment)
        }
    }

    fun saveExpense(expense: PropertyExpenseEntity) {
        viewModelScope.launch {
            repository.upsertExpense(expense)
        }
    }

    fun deleteExpense(expense: PropertyExpenseEntity) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    fun saveIssue(issue: MaintenanceIssueEntity) {
        viewModelScope.launch {
            repository.upsertIssue(issue)
        }
    }

    fun deleteIssue(issue: MaintenanceIssueEntity) {
        viewModelScope.launch {
            repository.deleteIssue(issue)
        }
    }

    fun saveLeaseDocument(document: LeaseDocumentEntity) {
        viewModelScope.launch {
            repository.upsertLeaseDocument(document)
        }
    }

    fun deleteLeaseDocument(document: LeaseDocumentEntity) {
        viewModelScope.launch {
            repository.deleteLeaseDocument(document)
        }
    }

    fun updateLeaseStatus(
        tenantId: Long,
        isSigned: Boolean,
        personalDocsNote: String,
        documentReference: String
    ) {
        viewModelScope.launch {
            repository.setLeaseStatus(
                tenantId = tenantId,
                isSigned = isSigned,
                signedDate = LocalDate.now().format(formatter),
                personalDocsNote = personalDocsNote,
                documentUri = documentReference
            )
        }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private fun <T> StateFlow<SmartRentHomeState>.mapState(
        mapper: (SmartRentHomeState) -> Flow<T>
    ): kotlinx.coroutines.flow.Flow<T> = flatMapLatest(mapper)
}

