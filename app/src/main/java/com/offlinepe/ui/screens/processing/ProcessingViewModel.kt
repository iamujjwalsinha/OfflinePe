package com.offlinepe.ui.screens.processing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.offlinepe.data.repository.PaymentRepository
import com.offlinepe.model.PaymentState
import com.offlinepe.ui.components.ProcessingStep
import com.offlinepe.ui.components.StepStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProcessingViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository
) : ViewModel() {

    val paymentState: StateFlow<PaymentState> = paymentRepository.paymentState

    // Expose last payment context for the Success screen
    val lastAmount: String get() = paymentRepository.lastPaymentData?.amount?.toString() ?: "0"
    val lastMerchantName: String get() = paymentRepository.lastPaymentData?.merchantName ?: ""
    val lastBankNameForUi: String get() = paymentRepository.lastBankName

    val steps: StateFlow<List<ProcessingStep>> = paymentRepository.paymentState.map { state ->
        when (state) {
            is PaymentState.Idle -> listOf(
                ProcessingStep("Dialing *99# via USSD", StepStatus.PENDING),
                ProcessingStep("Connecting to bank", StepStatus.PENDING),
                ProcessingStep("Sending payment...", StepStatus.PENDING),
                ProcessingStep("Confirming transaction", StepStatus.PENDING)
            )
            is PaymentState.Dialing -> listOf(
                ProcessingStep("Dialing *99# via USSD", StepStatus.DONE),
                ProcessingStep("Connecting to bank", StepStatus.ACTIVE),
                ProcessingStep("Sending payment...", StepStatus.PENDING),
                ProcessingStep("Confirming transaction", StepStatus.PENDING)
            )
            is PaymentState.Connected -> listOf(
                ProcessingStep("Dialing *99# via USSD", StepStatus.DONE),
                ProcessingStep("Connected to ${state.bankName}", StepStatus.DONE),
                ProcessingStep("Sending payment...", StepStatus.ACTIVE),
                ProcessingStep("Confirming transaction", StepStatus.PENDING)
            )
            is PaymentState.SendingPayment -> listOf(
                ProcessingStep("Dialing *99# via USSD", StepStatus.DONE),
                ProcessingStep("Connected to bank", StepStatus.DONE),
                ProcessingStep("Sending payment...", StepStatus.ACTIVE),
                ProcessingStep("Confirming transaction", StepStatus.PENDING)
            )
            is PaymentState.Success -> listOf(
                ProcessingStep("Dialing *99# via USSD", StepStatus.DONE),
                ProcessingStep("Connected to bank", StepStatus.DONE),
                ProcessingStep("Payment sent", StepStatus.DONE),
                ProcessingStep("Transaction confirmed ✓", StepStatus.DONE)
            )
            is PaymentState.Failed -> listOf(
                ProcessingStep("Dialing *99# via USSD", StepStatus.DONE),
                ProcessingStep("Connected to bank", StepStatus.DONE),
                ProcessingStep("Sending payment...", StepStatus.DONE),
                ProcessingStep("Transaction failed", StepStatus.PENDING)
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Called when a terminal state (Success or Failed) is observed by the screen.
     * Saves the transaction to Room DB so it appears in history.
     */
    fun persistTransaction(state: PaymentState) {
        val data = paymentRepository.lastPaymentData ?: return
        viewModelScope.launch {
            when (state) {
                is PaymentState.Success -> paymentRepository.saveTransaction(
                    paymentData = data,
                    txnId = state.txnId,
                    status = "SUCCESS",
                    bankName = paymentRepository.lastBankName
                )
                is PaymentState.Failed -> paymentRepository.saveTransaction(
                    paymentData = data,
                    txnId = "N/A",
                    status = "FAILED",
                    bankName = paymentRepository.lastBankName
                )
                else -> {}
            }
        }
    }
}
