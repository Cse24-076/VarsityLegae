package com.example.varsitylegae.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bank_cards")
data class BankCard(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: String,
    val cardNumber: String,
    val cardHolderName: String,
    val expiryDate: String,
    val cardType: String // "Visa", "MasterCard", etc.
)
