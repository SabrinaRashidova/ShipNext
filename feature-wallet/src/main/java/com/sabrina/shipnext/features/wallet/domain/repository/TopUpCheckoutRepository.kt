package com.sabrina.shipnext.features.wallet.domain.repository

import com.sabrina.shipnext.features.wallet.domain.model.DemoTopUpOutcome
import com.sabrina.shipnext.features.wallet.domain.model.DemoTopUpPayment


interface TopUpCheckoutRepository {
    suspend fun createDemoPayment(amount: Long, provider: String): Result<DemoTopUpPayment>

    suspend fun resoveDemoPayment(
        paymentId: String,
        outcome: DemoTopUpOutcome
    ): Result<String>
}
