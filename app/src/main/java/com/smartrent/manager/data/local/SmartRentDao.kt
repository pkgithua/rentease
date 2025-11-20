package com.smartrent.manager.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SmartRentDao {

    // Properties
    @Query("SELECT * FROM properties ORDER BY name")
    fun observeProperties(): Flow<List<PropertyEntity>>

    @Upsert
    suspend fun upsertProperty(property: PropertyEntity): Long

    @Delete
    suspend fun deleteProperty(property: PropertyEntity)

    @Query("SELECT COUNT(*) FROM properties")
    suspend fun getPropertyCount(): Int

    // Units
    @Query("SELECT * FROM rental_units ORDER BY name")
    fun observeUnits(): Flow<List<RentalUnitEntity>>

    @Upsert
    suspend fun upsertUnit(unit: RentalUnitEntity): Long

    @Delete
    suspend fun deleteUnit(unit: RentalUnitEntity)

    @Query("UPDATE rental_units SET isOccupied = :occupied WHERE id = :unitId")
    suspend fun updateUnitOccupancy(unitId: Long, occupied: Boolean)

    // Tenants
    @Query("SELECT * FROM tenants ORDER BY fullName")
    fun observeTenants(): Flow<List<TenantEntity>>

    @Upsert
    suspend fun upsertTenant(tenant: TenantEntity): Long

    @Delete
    suspend fun deleteTenant(tenant: TenantEntity)

    @Query(
        "SELECT * FROM tenants WHERE LOWER(email) = LOWER(:identifier) AND tenantPortalPin = :secret LIMIT 1"
    )
    suspend fun findTenantForPortal(identifier: String, secret: String): TenantEntity?

    // Payments
    @Query("SELECT * FROM rent_payments ORDER BY billingMonth DESC, paymentDate DESC")
    fun observePayments(): Flow<List<RentPaymentEntity>>

    @Upsert
    suspend fun upsertPayment(payment: RentPaymentEntity): Long

    @Delete
    suspend fun deletePayment(payment: RentPaymentEntity)

    // Issues
    @Query("SELECT * FROM maintenance_issues ORDER BY status DESC, reportedDate DESC")
    fun observeIssues(): Flow<List<MaintenanceIssueEntity>>

    @Upsert
    suspend fun upsertIssue(issue: MaintenanceIssueEntity): Long

    @Delete
    suspend fun deleteIssue(issue: MaintenanceIssueEntity)

    // Expenses
    @Query("SELECT * FROM property_expenses ORDER BY billingMonth DESC")
    fun observeExpenses(): Flow<List<PropertyExpenseEntity>>

    @Upsert
    suspend fun upsertExpense(expense: PropertyExpenseEntity): Long

    @Delete
    suspend fun deleteExpense(expense: PropertyExpenseEntity)

    // Lease documents
    @Query("SELECT * FROM lease_documents ORDER BY submittedDate DESC")
    fun observeLeaseDocuments(): Flow<List<LeaseDocumentEntity>>

    @Upsert
    suspend fun upsertLeaseDocument(document: LeaseDocumentEntity): Long

    @Delete
    suspend fun deleteLeaseDocument(document: LeaseDocumentEntity)

    @Transaction
    suspend fun markLeaseSigned(tenantId: Long, signedDate: String) {
        val tenant = getTenantById(tenantId) ?: return
        upsertTenant(tenant.copy(leaseSigned = true, leaseSignedDate = signedDate))
    }

    @Query("SELECT * FROM tenants WHERE id = :tenantId")
    suspend fun getTenantById(tenantId: Long): TenantEntity?
}

