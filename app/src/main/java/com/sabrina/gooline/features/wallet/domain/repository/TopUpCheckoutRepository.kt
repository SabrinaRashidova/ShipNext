package com.sabrina.gooline.features.wallet.domain.repository

interface TopUpCheckoutRepository {
    suspend fun createCheckout(amount: Long, provider: String): Result<String>
}
