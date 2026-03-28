package com.offlinepe.model

sealed class PaymentState {
    object Idle : PaymentState()
    object Dialing : PaymentState()
    data class Connected(val bankName: String) : PaymentState()
    object SendingPayment : PaymentState()
    data class Success(val txnId: String) : PaymentState()
    data class Failed(val reason: String) : PaymentState()
}
