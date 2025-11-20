package com.smartrent.manager.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        PropertyEntity::class,
        RentalUnitEntity::class,
        TenantEntity::class,
        RentPaymentEntity::class,
        MaintenanceIssueEntity::class,
        PropertyExpenseEntity::class,
        LeaseDocumentEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(SmartRentTypeConverters::class)
abstract class SmartRentDatabase : RoomDatabase() {

    abstract fun smartRentDao(): SmartRentDao

    companion object {
        @Volatile
        private var INSTANCE: SmartRentDatabase? = null

        fun getInstance(context: Context): SmartRentDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SmartRentDatabase::class.java,
                    "smartrent.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}

