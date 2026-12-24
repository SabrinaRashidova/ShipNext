package com.sabrina.shipnext.features.wallet.domain.model

data class TransactionInfo(
    val id: String,
    val title: String,
    val timestamp: String,
    val amount: Long,
    val type: TransactionType,
    val statusText: String
)

enum class TransactionType {
    INCOME,FEE
}