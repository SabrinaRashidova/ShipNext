package com.sabrina.shipnext.features.wallet.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WalletDto(
    @SerialName("id") val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("balance") val balance: Long,
    @SerialName("currency") val currency: String = "UZS"
)