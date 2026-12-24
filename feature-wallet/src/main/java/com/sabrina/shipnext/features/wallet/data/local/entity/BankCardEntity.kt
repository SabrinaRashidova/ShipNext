package com.sabrina.shipnext.features.wallet.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bank_cards")
data class BankCardEntity(
    @PrimaryKey
    val id: String,
    //  include the owner in the cache keying so signed-in users never share card rows.
    val userId: String,
    val panMasked: String,
    val cardholderName: String,
    val expiryDate: String,
    val cardType: String,
    val isPrimary: Boolean
)
