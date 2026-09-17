package com.sabrina.gooline.features.auth.forgotpassword.data

import com.sabrina.gooline.features.auth.forgotpassword.domain.PasswordRecoveryRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.OTP
import javax.inject.Inject

class PasswordRecoveryRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : PasswordRecoveryRepository{
    override suspend fun sendOtp(phone: String): Result<Unit> {
        return try {
            supabaseClient.auth.signInWith(OTP){
                this.phone = phone
                createUser = false
            }
            Result.success(Unit)
        }catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun verifyOtp(
        phone: String,
        otp: String,
    ): Result<Unit> {
        return try {
            supabaseClient.auth.verifyPhoneOtp(
                type = OtpType.Phone.SMS,
                phone = phone,
                token = otp
            )

            Result.success(Unit)
        }catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePassword(newPassword: String): Result<Unit> {
        return try {
            supabaseClient.auth.updateUser {
                password = newPassword
            }

            Result.success(Unit)
        }catch (e: Exception){
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            supabaseClient.auth.signOut()

            Result.success(Unit)
        }catch (e: Exception){
            Result.failure(e)
        }
    }
}