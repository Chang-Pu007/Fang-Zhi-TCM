package com.tcm.casebook

import android.app.Application
import com.tcm.casebook.data.repository.AppRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CaseBookApplication : Application() {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    lateinit var repository: AppRepository

    override fun onCreate() {
        super.onCreate()
        repository = AppRepository(this)
        applicationScope.launch {
            repository.ensurePresetsImported()
        }
    }
}
