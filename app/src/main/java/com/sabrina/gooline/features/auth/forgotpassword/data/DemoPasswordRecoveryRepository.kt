package com.sabrina.gooline.features.auth.forgotpassword.data

import com.sabrina.gooline.features.auth.forgotpassword.domain.PasswordRecoveryRepository
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DemoPasswordRecoveryRepository @Inject constructor() : PasswordRecoveryRepository{

    companion object {
        private const val DEMO_OTP = "123456"
    }

    override suspend fun sendOtp(phone: String): Result<Unit> {
        delay(500)

        return Result.success(Unit)
    }

    override suspend fun verifyOtp(
        phone: String,
        otp: String,
    ): Result<Unit> {
       delay(500)

        return if (otp == DEMO_OTP) {
            Result.success(Unit)
        }else{
            Result.failure(IllegalArgumentException("Notog'ri tasdiqlash kodi"))
        }
    }

    override suspend fun updatePassword(newPassword: String): Result<Unit> {
        delay(500)

        return Result.success(Unit)
    }

    override suspend fun logout(): Result<Unit> {
        delay(200)

        return Result.success(Unit)
    }
}