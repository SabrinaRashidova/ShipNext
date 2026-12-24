package com.sabrina.shipnext.notifications.data

import com.sabrina.shipnext.notifications.domain.PushTokenRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.ktor.utils.io.CancellationException
import javax.inject.Inject

class SupabasePushTokenRepository @Inject constructor(
    private val supabaseClient: SupabaseClient
) : PushTokenRepository {
    override suspend fun registerCurrentInstallation(installationId: String): Result<Unit> {
        return try {
            require(installationId.isNotBlank()) {"Firebase installation ID is empty"}

            val userId = supabaseClient.auth.currentUserOrNull()?.id
                ?: error("A signed-in user required to register an installation")

            supabaseClient
                .from("device_push_tokens")
                .upsert(DevicePushTokenDto(installationId = installationId, userId = userId)){
                    onConflict = "installation_id"
                }
            Result.success(Unit)
        }catch (cancellation: CancellationException){
            throw cancellation
        }catch (e: Exception){
            Result.failure(e)
        }
    }
}