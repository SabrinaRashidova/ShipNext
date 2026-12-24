package com.sabrina.shipnext.feature.auth.data

import com.sabrina.shipnext.feature.auth.domain.AuthRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Phone
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
    private val rememberMeDataSource: RememberMeDataSource
) : AuthRepository {
    override suspend fun loginWithPhone(
        phone: String,
        password: String,
        rememberMe: Boolean
    ): Result<Unit> {
        return try {
            val fullPhoneNumber = if (!phone.startsWith("+")) "+998$phone" else phone

            rememberMeDataSource.setRememberMe(rememberMe)

            supabaseClient.auth.signInWith(Phone) {
                this.phone = fullPhoneNumber
                this.password = password
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun registerWithPhone(name: String, phone: String, password: String): Result<Unit> {
        return try {
            val fullPhoneNumber = if (!phone.startsWith("+")) "+998$phone" else phone

            supabaseClient.auth.signUpWith(Phone) {
                this.phone = fullPhoneNumber
                this.password = password
                data = buildJsonObject {
                    put("full_name", name)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            supabaseClient.auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun isUserLoggedIn(): Boolean {
        return supabaseClient.auth.currentSessionOrNull() != null
    }
}