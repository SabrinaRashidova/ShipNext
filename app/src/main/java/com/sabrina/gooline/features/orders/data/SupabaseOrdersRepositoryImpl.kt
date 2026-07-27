package com.sabrina.gooline.features.orders.data

import com.sabrina.gooline.core.components.CargoInfo
import com.sabrina.gooline.core.components.toCargoInfo
import com.sabrina.gooline.features.active_orders.data.CargoIssueDto
import com.sabrina.gooline.features.orders.domain.OrdersRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SupabaseOrdersRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : OrdersRepository{
    override suspend fun getAvailableCargos(): List<CargoInfo> = withContext(Dispatchers.IO){
        try {
            val response = supabaseClient.postgrest["cargos"]
                .select(columns = Columns.raw("*, profiles(*)"))
                .decodeList<CargoDto>()

            response.map { it.toCargoInfo() }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun getCargoById(id: String): CargoInfo? {
        return try {
            val cargoDto = supabaseClient
                .from("cargos")
                .select(columns = Columns.raw("*, profiles(*)")) {
                    filter { eq("id", id) }
                }
                .decodeSingleOrNull<CargoDto>()
            cargoDto?.toCargoInfo()
        }catch (e: Exception){
            e.printStackTrace()
            null
        }
    }

    override suspend fun acceptCargo(id: String): Boolean {
        return try {
            val currentUserId = supabaseClient.auth.currentSessionOrNull()?.user?.id

            supabaseClient.from("cargos").update(
                value = mapOf(
                    "status" to  "accepted",
                    "accepted_by" to currentUserId
                )
            ) {
                filter {
                    eq("id",id)
                }
            }
            true
        } catch (e: Exception) {
            android.util.Log.e("SupabaseDebug", "Yukni biriktirishda xatolik", e)
            false
        }
    }

    override suspend fun getActiveCargos(): List<CargoInfo> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = supabaseClient.auth.currentSessionOrNull()?.user?.id
                ?: return@withContext emptyList()

            val response = supabaseClient.postgrest["cargos"]
                .select(columns = Columns.raw("*, profiles(*)")) {
                    filter {
                        eq("status", "accepted")
                        eq("accepted_by", currentUserId)
                    }
                }
                .decodeList<CargoDto>()

            response.map { it.toCargoInfo() }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun reportCargoIssue(
        cargoId: String,
        reason: String,
        description: String?,
    ): Result<Unit> = runCatching {
        val currentUserId = supabaseClient.auth.currentUserOrNull()?.id ?: supabaseClient.auth.retrieveUserForCurrentSession().id

        val issueDto = CargoIssueDto(
            cargoId = cargoId,
            driverId = currentUserId,
            reason = reason,
            description = description
        )

        supabaseClient.postgrest.from("cargo_issues").insert(issueDto)
    }
}
























