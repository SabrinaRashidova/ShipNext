package com.sabrina.shipnext.features.wallet.data.repository

import com.sabrina.shipnext.features.wallet.domain.repository.PaymentGatewayRepository
import com.sabrina.shipnext.features.wallet.domain.result.OtpResult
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