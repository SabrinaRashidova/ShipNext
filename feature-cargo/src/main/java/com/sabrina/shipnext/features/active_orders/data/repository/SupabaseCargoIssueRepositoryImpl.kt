package com.sabrina.shipnext.features.active_orders.data.repository

import com.sabrina.shipnext.features.active_orders.data.dto.CargoIssueDto
import com.sabrina.shipnext.features.active_orders.domain.repository.CargoIssueRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class SupabaseCargoIssueRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : CargoIssueRepository {
    override suspend fun reportCargoIssue(
        cargoId: String,
        reason: String,
        description: String?,
    ): Result<Unit> {
        return try {
            val currentUserId = supabaseClient.auth.currentUserOrNull()?.id ?: supabaseClient.auth.retrieveUserForCurrentSession().id

            val issueDto = CargoIssueDto(
                cargoId = cargoId,
                driverId = currentUserId,
                reason = reason,
                description = description
            )

            supabaseClient.postgrest.from("cargo_issues").insert(issueDto)

            Result.success(Unit)
        }catch (cancelled: CancellationException){
            throw cancelled
        }catch (error: Exception) {
            Result.failure(error)
        }
    }
}