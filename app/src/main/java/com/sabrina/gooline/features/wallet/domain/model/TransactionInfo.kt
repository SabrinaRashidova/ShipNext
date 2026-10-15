package com.sabrina.gooline.features.wallet.domain.model

data class TransactionInfo(
    val id: String,
    val title: String,
    val timestamp: String,
    val amount: Double,
    val type: TransactionType,
    val statusText: String
)

enum class TransactionType {
    INCOME,FEE
}