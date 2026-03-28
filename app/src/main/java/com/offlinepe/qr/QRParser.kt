package com.offlinepe.qr

import android.net.Uri

object QRParser {
    data class UpiPaymentData(
        val upiId: String,
        val merchantName: String,
        val amount: Double?
    )

    fun parse(rawValue: String): UpiPaymentData? {
        return try {
            val uri = Uri.parse(rawValue)
            if (uri.scheme != "upi") return null
            UpiPaymentData(
                upiId = uri.getQueryParameter("pa") ?: return null,
                merchantName = uri.getQueryParameter("pn") ?: "Merchant",
                amount = uri.getQueryParameter("am")?.toDoubleOrNull()
            )
        } catch (e: Exception) {
            null
        }
    }
}
