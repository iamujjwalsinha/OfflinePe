package com.offlinepe.ui.screens.amount

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject

@HiltViewModel
class AmountViewModel @Inject constructor() : ViewModel() {

    private val _amountString = MutableStateFlow("")
    val amountString: StateFlow<String> = _amountString

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    val displayAmount: String
        get() {
            val raw = _amountString.value
            return if (raw.isEmpty() || raw == "0" || raw == "0.") "₹0" else "₹$raw"
        }

    fun setPrefilledAmount(raw: String) {
        _amountString.value = raw
        _errorMessage.value = null
    }

    fun onDigit(digit: String) {
        val current = _amountString.value
        // Max 7 chars total (e.g. 5000.00)
        if (current.length >= 7) return
        // Max 2 decimal places
        if (current.contains(".") && current.substringAfter(".").length >= 2) return
        // Prevent leading zeros (except "0.")
        if (current == "0" && digit != ".") {
            _amountString.value = digit
            return
        }
        _amountString.value = current + digit
        _errorMessage.value = null
    }

    fun onDecimal() {
        val current = _amountString.value
        if (current.contains(".")) return
        _amountString.value = if (current.isEmpty()) "0." else "$current."
        _errorMessage.value = null
    }

    fun onBackspace() {
        val current = _amountString.value
        if (current.isNotEmpty()) {
            _amountString.value = current.dropLast(1)
            _errorMessage.value = null
        }
    }

    /**
     * Returns true if amount passes validation.
     * Sets errorMessage if invalid.
     */
    fun validateAndProceed(): Boolean {
        val raw = _amountString.value
        val parsed = raw.toDoubleOrNull() ?: run {
            _errorMessage.value = "Enter a valid amount"
            return false
        }
        val rounded = BigDecimal.valueOf(parsed).setScale(2, RoundingMode.HALF_UP).toDouble()
        return when {
            rounded <= 0 -> {
                _errorMessage.value = "Enter a valid amount"
                false
            }
            rounded > 5000 -> {
                _errorMessage.value = "Daily *99# limit is ₹5,000"
                false
            }
            else -> {
                _amountString.value = normalizedAmountPlainString(rounded)
                _errorMessage.value = null
                true
            }
        }
    }

    /**
     * Whether the current string is in the valid payment range; safe to call from Compose
     * with the same [raw] value collected from [amountString] so recomposition tracks it.
     */
    fun canProceed(raw: String): Boolean {
        val parsed = raw.toDoubleOrNull() ?: return false
        val rounded = BigDecimal.valueOf(parsed).setScale(2, RoundingMode.HALF_UP).toDouble()
        return rounded in 1.0..5000.0
    }

    fun isValid(): Boolean = canProceed(_amountString.value)

    private fun normalizedAmountPlainString(amount: Double): String {
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()
    }
}
