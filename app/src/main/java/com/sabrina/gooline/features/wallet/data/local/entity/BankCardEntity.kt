package com.sabrina.gooline.features.wallet.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bank_cards")
data class BankCardEntity(
    @PrimaryKey
    val id: String,
    val panMasked: String,
    val cardholderName: String,
    val expiryDate: String,
    val cardType: String,
    val isPrimary: Boolean
)
