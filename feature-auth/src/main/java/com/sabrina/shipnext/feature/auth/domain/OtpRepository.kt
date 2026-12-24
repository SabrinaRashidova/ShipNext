package com.sabrina.shipnext.feature.auth.domain

interface OtpRepository {
    suspend fun verifyOtp(
        phone: String,
        otp: String
    ) : Result<Unit>

    suspend fun resendOtp(
        phone: String
    ) : Result<Unit>
}