package com.sabrina.gooline.features.wallet.data.repository

import com.sabrina.gooline.features.wallet.domain.repository.PaymentGatewayRepository
import com.sabrina.gooline.features.wallet.domain.result.OtpResult
import javax.inject.Inject

class UnconfiguredPaymentGatewayImpl @Inject constructor() : PaymentGatewayRepository {

    override suspend fun requestCardBindingOtp(
        cardNumber: String,
        expiryDate: String
    ): Result<String> = Result.failure(
        IllegalStateException("Card binding provider is not configured.")
    )

    override suspend fun verifyCardBindingOtp(
        transactionId: String,
        otpCode: String
    ): OtpResult = OtpResult.Error(
        "Card binding provider is not configured."
    )
}