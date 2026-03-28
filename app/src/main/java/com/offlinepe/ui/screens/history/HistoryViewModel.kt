package com.offlinepe.ui.screens.history

import androidx.lifecycle.ViewModel
import com.offlinepe.data.local.TransactionEntity
import com.offlinepe.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    transactionRepository: TransactionRepository
) : ViewModel() {
    val transactions: Flow<List<TransactionEntity>> =
        transactionRepository.getAllTransactions()
}
