package com.offlinepe.ui.screens.mpin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.offlinepe.data.preferences.UserPreferences
import com.offlinepe.data.repository.PaymentRepository
import com.offlinepe.model.PaymentData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MpinViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _mpin = MutableStateFlow("")
    val mpin: StateFlow<String> = _mpin

    fun onDigit(digit: String) {
        if (_mpin.value.length < 6) {
            _mpin.value += digit
        }
    }

    fun onBackspace() {
        if (_mpin.value.isNotEmpty()) {
            _mpin.value = _mpin.value.dropLast(1)
        }
    }

    /**
     * Called when all 6 digits are entered.
     * Builds the full PaymentData, fires the USSD payment, then clears the PIN from memory.
     * The MPIN never leaves this ViewModel — it is NOT passed through nav args.
     */
    fun firePayment(upiId: String, merchantName: String, amount: String, onReady: () -> Unit) {
        viewModelScope.launch {
            val simSlot = userPreferences.simSlot.first()
            val paymentData = PaymentData(
                upiId = upiId,
                merchantName = merchantName,
                amount = amount.toDoubleOrNull() ?: 0.0,
                mpin = _mpin.value,
                simSlot = simSlot
            )
            paymentRepository.startPayment(paymentData)
            // Clear MPIN from memory immediately after handing off
            _mpin.value = ""
            onReady()
        }
    }
}
