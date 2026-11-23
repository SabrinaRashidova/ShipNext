package com.sabrina.features.wallet.domain.repository

import com.sabrina.features.wallet.domain.model.DemoTopUpOutcome
import com.sabrina.features.wallet.domain.model.DemoTopUpPayment

interface TopUpCheckoutRepository {
    suspend fun createDemoPayment(amount: Long, provider: String): Result<DemoTopUpPayment>

    suspend fun resoveDemoPayment(
        paymentId: String,
        outcome: DemoTopUpOutcome
    ): Result<String>
}
