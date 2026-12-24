package com.sabrina.shipnext.features.wallet.domain.repository

import com.sabrina.shipnext.features.wallet.domain.result.OtpResult

interface PaymentGatewayRepository {

    suspend fun requestCardBindingOtp(
        cardNumber: String,
        expiryDate: String
    ): Result<String>

    suspend fun verifyCardBindingOtp(
        transactionId: String,
        otpCode: String
    ): OtpResult
}
