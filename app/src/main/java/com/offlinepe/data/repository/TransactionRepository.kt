package com.offlinepe.data.repository

import com.offlinepe.data.local.TransactionDao
import com.offlinepe.data.local.TransactionEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao
) {
    fun getAllTransactions(): Flow<List<TransactionEntity>> =
        transactionDao.getAllTransactions()

    fun getRecentTransactions(): Flow<List<TransactionEntity>> =
        transactionDao.getRecentTransactions()

    suspend fun insertTransaction(transaction: TransactionEntity) =
        transactionDao.insert(transaction)

    suspend fun deleteOldTransactions() {
        val ninetyDaysMs = 90L * 24 * 60 * 60 * 1000
        transactionDao.deleteOlderThan(System.currentTimeMillis() - ninetyDaysMs)
    }
}
