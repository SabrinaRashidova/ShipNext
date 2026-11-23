package com.sabrina.features.wallet.domain.model

data class WalletAccount(
    val id: String,
    val balance: Long,
    val currency: String
)
