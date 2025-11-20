package com.smartrent.manager.data

import com.smartrent.manager.data.local.LeaseDocumentEntity
import com.smartrent.manager.data.local.MaintenanceIssueEntity
import com.smartrent.manager.data.local.PropertyEntity
import com.smartrent.manager.data.local.PropertyExpenseEntity
import com.smartrent.manager.data.local.RentPaymentEntity
import com.smartrent.manager.data.local.RentalUnitEntity
import com.smartrent.manager.data.local.SmartRentDao
import com.smartrent.manager.data.local.TenantEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlin.math.roundToInt

data class DashboardSnapshot(
    val totalUnits: Int = 0,
    val occupiedUnits: Int = 0,
    val totalTenants: Int = 0,
    val pendingIssues: Int = 0,
    val resolvedIssues: Int = 0,
    val totalProperties: Int = 0,
    val outstandingInvoices: Double = 0.0
)

data class InvoiceSummary(
    val tenantId: Long,
    val tenantName: String,
    val propertyName: String,
    val billingMonth: String,
    val rentPortion: Double,
    val waterPortion: Double,
    val electricityPortion: Double,
    val totalDue: Double,
    val status: String
)

interface SmartRentRepository {
    val properties: Flow<List<PropertyEntity>>
    val tenants: Flow<List<TenantEntity>>
    val units: Flow<List<RentalUnitEntity>>
    val payments: Flow<List<RentPaymentEntity>>
    val issues: Flow<List<MaintenanceIssueEntity>>
    val expenses: Flow<List<PropertyExpenseEntity>>
    val leaseDocuments: Flow<List<LeaseDocumentEntity>>

    suspend fun upsertProperty(property: PropertyEntity)
    suspend fun deleteProperty(property: PropertyEntity)

    suspend fun upsertTenant(tenant: TenantEntity)
    suspend fun deleteTenant(tenant: TenantEntity)

    suspend fun upsertUnit(unit: RentalUnitEntity)
    suspend fun deleteUnit(unit: RentalUnitEntity)

    suspend fun upsertPayment(payment: RentPaymentEntity)
    suspend fun deletePayment(payment: RentPaymentEntity)

    suspend fun upsertIssue(issue: MaintenanceIssueEntity)
    suspend fun deleteIssue(issue: MaintenanceIssueEntity)

    suspend fun upsertExpense(expense: PropertyExpenseEntity)
    suspend fun deleteExpense(expense: PropertyExpenseEntity)

    suspend fun upsertLeaseDocument(document: LeaseDocumentEntity)
    suspend fun deleteLeaseDocument(document: LeaseDocumentEntity)

    suspend fun setLeaseStatus(
        tenantId: Long,
        isSigned: Boolean,
        signedDate: String,
        personalDocsNote: String,
        documentUri: String
    )

    suspend fun setUnitOccupancy(unitId: Long, occupied: Boolean)

    suspend fun ensureSeedData()

    suspend fun findTenantForPortal(identifier: String, secret: String): TenantEntity?

    fun dashboardSnapshot(propertyId: Long?): Flow<DashboardSnapshot>

    fun invoiceSummaries(propertyId: Long?, billingMonth: String): Flow<List<InvoiceSummary>>
}

class SmartRentRepositoryImpl(
    private val dao: SmartRentDao
) : SmartRentRepository {

    override val properties: Flow<List<PropertyEntity>> = dao.observeProperties()
    override val tenants: Flow<List<TenantEntity>> = dao.observeTenants()
    override val units: Flow<List<RentalUnitEntity>> = dao.observeUnits()
    override val payments: Flow<List<RentPaymentEntity>> = dao.observePayments()
    override val issues: Flow<List<MaintenanceIssueEntity>> = dao.observeIssues()
    override val expenses: Flow<List<PropertyExpenseEntity>> = dao.observeExpenses()
    override val leaseDocuments: Flow<List<LeaseDocumentEntity>> = dao.observeLeaseDocuments()

    override suspend fun upsertProperty(property: PropertyEntity) {
        dao.upsertProperty(property)
    }

    override suspend fun deleteProperty(property: PropertyEntity) {
        dao.deleteProperty(property)
    }

    override suspend fun upsertTenant(tenant: TenantEntity) {
        dao.upsertTenant(tenant)
        tenant.unitId?.let { dao.updateUnitOccupancy(it, true) }
    }

    override suspend fun deleteTenant(tenant: TenantEntity) {
        dao.deleteTenant(tenant)
        tenant.unitId?.let { dao.updateUnitOccupancy(it, false) }
    }

    override suspend fun upsertUnit(unit: RentalUnitEntity) {
        dao.upsertUnit(unit)
    }

    override suspend fun deleteUnit(unit: RentalUnitEntity) {
        dao.deleteUnit(unit)
    }

    override suspend fun upsertPayment(payment: RentPaymentEntity) {
        dao.upsertPayment(payment)
    }

    override suspend fun deletePayment(payment: RentPaymentEntity) {
        dao.deletePayment(payment)
    }

    override suspend fun upsertIssue(issue: MaintenanceIssueEntity) {
        dao.upsertIssue(issue)
    }

    override suspend fun deleteIssue(issue: MaintenanceIssueEntity) {
        dao.deleteIssue(issue)
    }

    override suspend fun upsertExpense(expense: PropertyExpenseEntity) {
        dao.upsertExpense(expense)
    }

    override suspend fun deleteExpense(expense: PropertyExpenseEntity) {
        dao.deleteExpense(expense)
    }

    override suspend fun upsertLeaseDocument(document: LeaseDocumentEntity) {
        dao.upsertLeaseDocument(document)
    }

    override suspend fun deleteLeaseDocument(document: LeaseDocumentEntity) {
        dao.deleteLeaseDocument(document)
    }

    override suspend fun setLeaseStatus(
        tenantId: Long,
        isSigned: Boolean,
        signedDate: String,
        personalDocsNote: String,
        documentUri: String
    ) {
        val tenant = dao.getTenantById(tenantId) ?: return
        dao.upsertTenant(
            tenant.copy(
                leaseSigned = isSigned,
                leaseSignedDate = if (isSigned) signedDate else null,
                personalDocsNote = personalDocsNote,
                leaseDocumentUri = documentUri
            )
        )
    }

    override suspend fun setUnitOccupancy(unitId: Long, occupied: Boolean) {
        dao.updateUnitOccupancy(unitId, occupied)
    }

    override suspend fun findTenantForPortal(identifier: String, secret: String): TenantEntity? =
        dao.findTenantForPortal(identifier, secret)

    override suspend fun ensureSeedData() {
        if (dao.getPropertyCount() > 0) return
        val capitalResidencesId = dao.upsertProperty(
            PropertyEntity(
                name = "Capital Residences",
                code = "NBO-CR-01",
                location = "Nairobi, Kenya",
                owner = "Urban Living Group",
                contact = "+254700123123",
                notes = "Flagship sustainable community near CBD."
            )
        )
        val coastalHeightsId = dao.upsertProperty(
            PropertyEntity(
                name = "Coastal Heights",
                code = "MSA-CH-04",
                location = "Mombasa, Kenya",
                owner = "BlueWave Holdings",
                contact = "+254700456456",
                notes = "Oceanview smart property."
            )
        )

        val unitIds = listOf(
            dao.upsertUnit(
                RentalUnitEntity(
                    propertyId = capitalResidencesId,
                    name = "CR-A01",
                    unitType = "2 Bedroom",
                    monthlyRent = 450.0,
                    bedrooms = 2,
                    bathrooms = 2,
                    isOccupied = true
                )
            ),
            dao.upsertUnit(
                RentalUnitEntity(
                    propertyId = capitalResidencesId,
                    name = "CR-B07",
                    unitType = "Studio",
                    monthlyRent = 280.0,
                    bedrooms = 1,
                    bathrooms = 1,
                    isOccupied = false
                )
            ),
            dao.upsertUnit(
                RentalUnitEntity(
                    propertyId = coastalHeightsId,
                    name = "CH-PH2",
                    unitType = "Penthouse",
                    monthlyRent = 950.0,
                    bedrooms = 3,
                    bathrooms = 2,
                    isOccupied = true
                )
            )
        )

        val tenantOneId = dao.upsertTenant(
            TenantEntity(
                propertyId = capitalResidencesId,
                unitId = unitIds[0],
                fullName = "Amahle Dlamini",
                phone = "+27761234567",
                email = "amahle@civicmail.org",
                moveInDate = "2024-03-01",
                leaseSigned = true,
                leaseSignedDate = "2024-02-15",
                personalDocsNote = "ID + proof of income verified.",
                leaseDocumentUri = "docs/lease-CR-A01.pdf",
                tenantPortalPin = "4321"
            )
        )
        val tenantTwoId = dao.upsertTenant(
            TenantEntity(
                propertyId = coastalHeightsId,
                unitId = unitIds[2],
                fullName = "Samuel Wainaina",
                phone = "+254701234567",
                email = "samuel@coastmail.com",
                moveInDate = "2023-11-10",
                leaseSigned = true,
                leaseSignedDate = "2023-10-25",
                personalDocsNote = "Passport + work permit stored in vault.",
                leaseDocumentUri = "docs/lease-CH-PH2.pdf",
                tenantPortalPin = "2468"
            )
        )

        dao.upsertPayment(
            RentPaymentEntity(
                propertyId = capitalResidencesId,
                tenantId = tenantOneId,
                amount = 450.0,
                waterCharge = 25.0,
                electricityCharge = 32.0,
                billingMonth = "2024-05",
                paymentDate = "2024-05-03",
                status = "Paid"
            )
        )
        dao.upsertPayment(
            RentPaymentEntity(
                propertyId = coastalHeightsId,
                tenantId = tenantTwoId,
                amount = 950.0,
                waterCharge = 60.0,
                electricityCharge = 70.0,
                billingMonth = "2024-05",
                paymentDate = "2024-05-05",
                status = "Partially Paid",
                notes = "Pending electricity top-up."
            )
        )

        dao.upsertIssue(
            MaintenanceIssueEntity(
                propertyId = capitalResidencesId,
                tenantId = tenantOneId,
                title = "Grey-water sensor fault",
                description = "Kitchen sensor sending false alerts, needs calibration.",
                reportedDate = "2024-05-06",
                status = "Pending"
            )
        )
        dao.upsertIssue(
            MaintenanceIssueEntity(
                propertyId = coastalHeightsId,
                tenantId = tenantTwoId,
                title = "Solar inverter check",
                description = "Quarterly inspection to maintain warranty.",
                reportedDate = "2024-04-28",
                status = "Resolved"
            )
        )

        dao.upsertExpense(
            PropertyExpenseEntity(
                propertyId = capitalResidencesId,
                category = "Water",
                amount = 120.0,
                billingMonth = "2024-05",
                notes = "County utility (inclusive of recycling plant)."
            )
        )
        dao.upsertExpense(
            PropertyExpenseEntity(
                propertyId = capitalResidencesId,
                category = "Electricity",
                amount = 180.0,
                billingMonth = "2024-05",
                notes = "Solar and grid hybrid costs."
            )
        )
    }

    override fun dashboardSnapshot(propertyId: Long?): Flow<DashboardSnapshot> =
        combine(properties, units, tenants, issues, payments) { props, units, tenants, issues, payments ->
            val filteredUnits = units.filter { propertyId == null || it.propertyId == propertyId }
            val filteredTenants = tenants.filter { propertyId == null || it.propertyId == propertyId }
            val filteredIssues = issues.filter { propertyId == null || it.propertyId == propertyId }
            val filteredPayments = payments.filter { propertyId == null || it.propertyId == propertyId }
            val outstanding = filteredPayments
                .filter { it.status.lowercase() != "paid" }
                .sumOf { it.amount + it.waterCharge + it.electricityCharge }

            DashboardSnapshot(
                totalUnits = filteredUnits.size,
                occupiedUnits = filteredUnits.count { it.isOccupied },
                totalTenants = filteredTenants.size,
                pendingIssues = filteredIssues.count { it.status.equals("Pending", true) },
                resolvedIssues = filteredIssues.count { it.status.equals("Resolved", true) },
                totalProperties = if (propertyId == null) props.size else 1,
                outstandingInvoices = outstanding
            )
        }

    override fun invoiceSummaries(propertyId: Long?, billingMonth: String): Flow<List<InvoiceSummary>> =
        combine(properties, tenants, units, expenses) { props, tenants, units, expenses ->
            val filteredTenants = tenants.filter { propertyId == null || it.propertyId == propertyId }
            val propertyExpenses = expenses.filter {
                (propertyId == null || it.propertyId == propertyId) && it.billingMonth == billingMonth
            }
            val propertyTenantCount =
                filteredTenants.groupBy { it.propertyId }.mapValues { it.value.size.coerceAtLeast(1) }

            filteredTenants.map { tenant ->
                val unit = tenant.unitId?.let { id -> units.firstOrNull { it.id == id } }
                val expensesForProperty = propertyExpenses.filter { it.propertyId == tenant.propertyId }
                val divisor = propertyTenantCount[tenant.propertyId]?.coerceAtLeast(1) ?: 1
                val waterShare = expensesForProperty
                    .filter { it.category.equals("Water", true) }
                    .sumOf { it.amount } / divisor
                val electricityShare = expensesForProperty
                    .filter { it.category.equals("Electricity", true) }
                    .sumOf { it.amount } / divisor
                val rent = unit?.monthlyRent ?: 0.0
                InvoiceSummary(
                    tenantId = tenant.id,
                    tenantName = tenant.fullName,
                    propertyName = props.firstOrNull { it.id == tenant.propertyId }?.name ?: "",
                    billingMonth = billingMonth,
                    rentPortion = rent,
                    waterPortion = (waterShare * 100).roundToInt() / 100.0,
                    electricityPortion = (electricityShare * 100).roundToInt() / 100.0,
                    totalDue = rent + waterShare + electricityShare,
                    status = if (tenant.leaseSigned) "Ready" else "Pending Lease"
                )
            }
        }
}

