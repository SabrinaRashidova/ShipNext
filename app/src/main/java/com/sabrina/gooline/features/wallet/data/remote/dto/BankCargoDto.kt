package com.sabrina.gooline.features.wallet.data.remote.dto

import com.google.gson.annotations.SerializedName

data class BankCargoDto(
    @SerializedName("card_id")
    val cardId: String,

    @SerializedName("masked_pan")
    val maskedPan: String,

    @SerializedName("cardholder_name")
    val cardholderName: String,

    @SerializedName("expiry_date")
    val expiryDate: String,

    @SerializedName("card_type")
    val cardType: String,

    @SerializedName("is_primary")
    val isPrimary: Boolean
)
