package com.sabrina.shipnext.features.wallet.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WalletTransactionDto(
    @SerialName("id") val id: String,
    @SerialName("wallet_id") val walletId: String,
    @SerialName("title") val title: String,
    @SerialName("amount") val amount: Long,
    @SerialName("type") val type: String,
    @SerialName("status") val status: String,
    @SerialName("created_at") val createdAt: String
)