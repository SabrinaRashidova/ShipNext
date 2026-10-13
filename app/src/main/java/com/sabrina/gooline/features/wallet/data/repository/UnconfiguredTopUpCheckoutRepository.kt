package com.sabrina.gooline.features.wallet.data.repository

import com.sabrina.gooline.features.wallet.domain.enum.DemoTopUpOutcome
import com.sabrina.gooline.features.wallet.domain.model.DemoTopUpPayment
import com.sabrina.gooline.features.wallet.domain.repository.TopUpCheckoutRepository
import javax.inject.Inject

//class UnconfiguredTopUpCheckoutRepository @Inject constructor() : TopUpCheckoutRepository {
//    override suspend fun createCheckout(amount: Long, provider: String): Result<String> {
//        //  fail closed until the provider's trusted checkout endpoint is configured.
//        return Result.failure(
//            IllegalStateException("Top-up payments are not configured yet. Please try again later.")
//        )
//    }
//}
