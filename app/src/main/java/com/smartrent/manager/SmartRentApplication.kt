package com.smartrent.manager

import android.app.Application
import com.smartrent.manager.data.SmartRentRepository
import com.smartrent.manager.data.SmartRentRepositoryImpl
import com.smartrent.manager.data.local.SmartRentDatabase

class SmartRentApplication : Application() {

    lateinit var repository: SmartRentRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val database = SmartRentDatabase.getInstance(this)
        repository = SmartRentRepositoryImpl(database.smartRentDao())
    }
}

