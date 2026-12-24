package com.sabrina.shipnext.features.wallet.domain.result

sealed interface OtpResult {
    data class Success(val cardToken: String) : OtpResult
    data class InvalidOtp(val remainingAttempts: Int) : OtpResult
    data class Error(val message: String) : OtpResult
}