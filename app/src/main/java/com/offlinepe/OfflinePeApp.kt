package com.offlinepe

import android.app.Application
import com.offlinepe.data.repository.TransactionRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class OfflinePeApp : Application() {

    @Inject
    lateinit var transactionRepository: TransactionRepository

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            transactionRepository.deleteOldTransactions()
        }
    }
}
