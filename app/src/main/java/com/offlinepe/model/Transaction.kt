package com.offlinepe.model

data class Transaction(
    val id: String,
    val upiId: String,
    val merchantName: String,
    val amount: Double,
    val txnId: String,
    val status: String,
    val timestamp: Long,
    val bank: String,
    val simSlot: Int
)
