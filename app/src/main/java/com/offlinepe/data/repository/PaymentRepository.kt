package com.offlinepe.data.repository

import com.offlinepe.data.local.TransactionEntity
import com.offlinepe.model.PaymentData
import com.offlinepe.model.PaymentState
import com.offlinepe.ussd.UssdMenuNavigator
import com.offlinepe.ussd.UssdService
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaymentRepository @Inject constructor(
    private val ussdService: UssdService,
    private val transactionRepository: TransactionRepository
) {
    private var lastDetectedBankName: String = ""

    private val navigator = UssdMenuNavigator { bankName ->
        lastDetectedBankName = bankName
    }

    val paymentState: StateFlow<PaymentState> = navigator.paymentState

    // In-memory context for the current payment — cleared by UssdMenuNavigator on cleanup
    var lastPaymentData: PaymentData? = null
        private set

    /** Bank name from USSD main menu; kept after state moves past Connected for DB + Success UI. */
    val lastBankName: String
        get() = lastDetectedBankName

    fun startPayment(paymentData: PaymentData) {
        lastDetectedBankName = ""
        lastPaymentData = paymentData
        navigator.startNavigation(paymentData)
        ussdService.dialUssd(paymentData.simSlot)
    }

    suspend fun saveTransaction(
        paymentData: PaymentData,
        txnId: String,
        status: String,
        bankName: String
    ) {
        transactionRepository.insertTransaction(
            TransactionEntity(
                upiId = paymentData.upiId,
                merchantName = paymentData.merchantName,
                amount = paymentData.amount,
                txnId = txnId,
                status = status,
                bank = bankName,
                simSlot = paymentData.simSlot
            )
        )
        // Clear in-memory data after saving
        if (status == "SUCCESS" || status == "FAILED") {
            lastPaymentData = null
        }
    }
}
