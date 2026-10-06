package com.sabrina.gooline.features.wallet.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BankCardInsertDto(
    @SerialName("id") val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("masked_pan") val maskedPan: String,
    @SerialName("cardholder_name") val cardholderName: String,
    @SerialName("expiry_date") val expiryDate: String,
    @SerialName("card_type") val cardType: String,
    @SerialName("is_primary") val isPrimary: Boolean
)