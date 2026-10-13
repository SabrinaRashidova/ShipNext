package com.sabrina.gooline.features.wallet.domain.model

import com.sabrina.gooline.features.wallet.domain.enum.TransactionType

data class TransactionInfo(
    val id: String,
    val title: String,
    val timestamp: String,
    val amount: Double,
    val type: TransactionType,
    val statusText: String
)