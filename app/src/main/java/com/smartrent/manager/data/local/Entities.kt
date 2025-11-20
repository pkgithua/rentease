package com.smartrent.manager.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "properties")
data class PropertyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val code: String,
    val location: String,
    val owner: String,
    val contact: String,
    val notes: String = ""
)

@Entity(
    tableName = "rental_units",
    foreignKeys = [
        ForeignKey(
            entity = PropertyEntity::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("propertyId")]
)
data class RentalUnitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propertyId: Long,
    val name: String,
    val unitType: String,
    val monthlyRent: Double,
    val bedrooms: Int = 1,
    val bathrooms: Int = 1,
    val isOccupied: Boolean = false,
    val notes: String = ""
)

@Entity(
    tableName = "tenants",
    foreignKeys = [
        ForeignKey(
            entity = PropertyEntity::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = RentalUnitEntity::class,
            parentColumns = ["id"],
            childColumns = ["unitId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("propertyId"), Index("unitId")]
)
data class TenantEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propertyId: Long,
    val unitId: Long? = null,
    val fullName: String,
    val phone: String,
    val email: String,
    val moveInDate: String,
    val leaseSigned: Boolean = false,
    val leaseSignedDate: String? = null,
    val personalDocsNote: String = "",
    val leaseDocumentUri: String = "",
    val tenantPortalPin: String = "0000"
)

@Entity(
    tableName = "rent_payments",
    foreignKeys = [
        ForeignKey(
            entity = TenantEntity::class,
            parentColumns = ["id"],
            childColumns = ["tenantId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PropertyEntity::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("tenantId"), Index("propertyId"), Index("billingMonth")]
)
data class RentPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tenantId: Long,
    val propertyId: Long,
    val amount: Double,
    val waterCharge: Double = 0.0,
    val electricityCharge: Double = 0.0,
    val billingMonth: String,
    val paymentDate: String,
    val status: String = "Paid",
    val notes: String = ""
)

@Entity(
    tableName = "maintenance_issues",
    foreignKeys = [
        ForeignKey(
            entity = PropertyEntity::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TenantEntity::class,
            parentColumns = ["id"],
            childColumns = ["tenantId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("propertyId"), Index("tenantId"), Index("status")]
)
data class MaintenanceIssueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propertyId: Long,
    val tenantId: Long? = null,
    val title: String,
    val description: String,
    val reportedDate: String,
    val status: String = "Pending"
)

@Entity(
    tableName = "property_expenses",
    foreignKeys = [
        ForeignKey(
            entity = PropertyEntity::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("propertyId"), Index("billingMonth"), Index("category")]
)
data class PropertyExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propertyId: Long,
    val category: String,
    val amount: Double,
    val billingMonth: String,
    val notes: String = ""
)

@Entity(
    tableName = "lease_documents",
    foreignKeys = [
        ForeignKey(
            entity = TenantEntity::class,
            parentColumns = ["id"],
            childColumns = ["tenantId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PropertyEntity::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("tenantId"), Index("propertyId")]
)
data class LeaseDocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tenantId: Long,
    val propertyId: Long,
    val title: String,
    val documentType: String,
    val submittedDate: String,
    val fileReference: String,
    val status: String = "Pending Signature"
)

