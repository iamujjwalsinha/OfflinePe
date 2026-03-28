package com.offlinepe.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val upiId: String,
    val merchantName: String,
    val amount: Double,
    val txnId: String,
    val status: String,
    val timestamp: Long = System.currentTimeMillis(),
    val bank: String,
    val simSlot: Int
)
