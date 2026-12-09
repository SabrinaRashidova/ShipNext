package com.sabrina.gooline.notifications.data

import com.sabrina.gooline.notifications.domain.PushTokenRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.ktor.utils.io.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabasePushTokenRepository @Inject constructor(
    private val supabaseClient: SupabaseClient
) : PushTokenRepository {
    override suspend fun registerCurrentToken(token: String): Result<Unit> {
        return try {
            require(token.isNotBlank()) {"FCM token is empty"}

            val userId = supabaseClient.auth.currentUserOrNull()?.id
                ?: error("A signed-in user required to register an FCM token")

            supabaseClient
                .from("device_push_tokens")
                .upsert(DevicePushTokenDto(token = token, userId = userId)){
                    onConflict = "token"
                }
            Result.success(Unit)
        }catch (cancellation: CancellationException){
            throw cancellation
        }catch (e: Exception){
            Result.failure(e)
        }
    }
}