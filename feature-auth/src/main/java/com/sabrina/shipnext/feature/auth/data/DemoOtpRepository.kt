package com.sabrina.shipnext.feature.auth.data

import com.sabrina.shipnext.feature.auth.domain.OtpRepository
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Demo implementation used because this portfolio project
 * does not use a paid SMS provider.
 *
 * Replace with a real Supabase OTP implementation when
 * production SMS verification is required.
 */
@Singleton
class DemoOtpRepository @Inject constructor() : OtpRepository{

    companion object{
        private const val DEMO_OTP = "123456"
    }

    override suspend fun verifyOtp(
        phone: String,
        otp: String,
    ): Result<Unit> {
        delay(500)

        return if (otp == DEMO_OTP){
            Result.success(Unit)
        } else{
            Result.failure(
                IllegalArgumentException("Noto'g'ri tasdiqlash kodi")
            )
        }
    }

    override suspend fun resendOtp(phone: String): Result<Unit> {

        delay(500)

        return Result.success(Unit)
    }
}