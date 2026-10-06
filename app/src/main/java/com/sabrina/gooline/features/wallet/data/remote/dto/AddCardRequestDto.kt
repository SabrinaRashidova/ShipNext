package com.sabrina.gooline.features.wallet.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AddCardRequestDto(
    @SerializedName("card_number")
    val cardNumber: String,

    @SerializedName("expiry_date")
    val expiryDate: String,

    @SerializedName("cardholder_name")
    val cardholderName: String
)
