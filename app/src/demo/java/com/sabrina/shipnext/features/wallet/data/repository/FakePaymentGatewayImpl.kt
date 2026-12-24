package com.sabrina.shipnext.features.wallet.data.repository

import com.sabrina.shipnext.features.wallet.domain.repository.PaymentGatewayRepository
import com.sabrina.shipnext.features.wallet.domain.result.OtpResult
import kotlinx.coroutines.delay
import java.util.UUID
import javax.inject.Inject

class FakePaymentGatewayImpl @Inject constructor() : PaymentGatewayRepository {
    override suspend fun requestCardBindingOtp(
        cardNumber: String,
        expiryDate: String,
    ): Result<String> {
        delay(1200)
        return Result.success("tx_bind_${UUID.randomUUID().toString().take(8)}")
    }

    override suspend fun verifyCardBindingOtp(
        transactionId: String,
        otpCode: String,
    ): OtpResult {
        delay(1000)

        return if (otpCode == "123456" || otpCode == "000000"){
            val generatedToken = "tok_${UUID.randomUUID().toString().replace("-", "")}"
            OtpResult.Success(cardToken = generatedToken)
        } else {
            OtpResult.InvalidOtp(remainingAttempts = 2)
        }
    }
}
