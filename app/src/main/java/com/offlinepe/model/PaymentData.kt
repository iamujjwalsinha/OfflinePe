package com.offlinepe.model

data class PaymentData(
    val upiId: String,
    val merchantName: String,
    val amount: Double,
    var mpin: String,
    val simSlot: Int
) {
    fun clearMpin() {
        mpin = ""
    }
}
