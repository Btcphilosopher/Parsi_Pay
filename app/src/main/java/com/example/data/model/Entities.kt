package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val txHash: String,
    val assetType: String, // "BTC" or "USDT"
    val type: String,      // "SEND" or "RECEIVE"
    val amount: Double,
    val fiatValue: Double, // Estimated IRR
    val senderAddress: String,
    val recipientAddress: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String     // "PENDING", "CONFIRMED", "FAILED"
)

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val address: String,
    val assetType: String, // "BTC" or "USDT"
    val notes: String = ""
)

@Entity(tableName = "settings")
data class Setting(
    @PrimaryKey val key: String,
    val value: String
)
