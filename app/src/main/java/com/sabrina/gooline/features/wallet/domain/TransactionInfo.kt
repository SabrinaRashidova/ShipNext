package com.sabrina.gooline.features.wallet.domain

data class TransactionInfo(
    val id: String,
    val title: String,
    val timestamp: String,
    val amount: Double,
    val type: TransactionType,
    val statusText: String
)
