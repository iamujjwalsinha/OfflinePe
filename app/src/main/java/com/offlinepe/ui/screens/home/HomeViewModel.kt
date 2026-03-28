package com.offlinepe.ui.screens.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.offlinepe.data.local.TransactionEntity
import com.offlinepe.data.preferences.UserPreferences
import com.offlinepe.data.repository.TransactionRepository
import com.offlinepe.ussd.UssdAccessibilityService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HomeState(
    val upiId: String = "",
    val bankName: String = "",
    val simSlot: Int = 0,
    val recentTransactions: List<TransactionEntity> = emptyList(),
    val isAccessibilityEnabled: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userPreferences: UserPreferences,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _accessibilityEnabled = MutableStateFlow(false)

    val uiState: StateFlow<HomeState> = combine(
        userPreferences.upiId,
        userPreferences.bankName,
        userPreferences.simSlot,
        transactionRepository.getRecentTransactions(),
        _accessibilityEnabled
    ) { upiId, bankName, simSlot, transactions, accessibilityEnabled ->
        HomeState(
            upiId = upiId,
            bankName = bankName,
            simSlot = simSlot,
            recentTransactions = transactions,
            isAccessibilityEnabled = accessibilityEnabled
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeState())

    fun checkAccessibilityService() {
        _accessibilityEnabled.value = UssdAccessibilityService.isServiceEnabled(context)
    }
}
