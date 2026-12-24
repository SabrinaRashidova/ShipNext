package com.sabrina.shipnext.feature.auth.forgotpassword.domain

interface PasswordRecoveryRepository {

    suspend fun sendOtp(phone: String): Result<Unit>

    suspend fun verifyOtp(
        phone: String,
        otp: String
    ): Result<Unit>

    suspend fun updatePassword(
        newPassword: String
    ): Result<Unit>

    suspend fun logout(): Result<Unit>
}