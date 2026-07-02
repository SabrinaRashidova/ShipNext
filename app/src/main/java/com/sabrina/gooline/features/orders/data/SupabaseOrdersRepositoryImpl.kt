package com.sabrina.gooline.features.orders.data

import com.sabrina.gooline.core.components.CargoInfo
import com.sabrina.gooline.core.components.toCargoInfo
import com.sabrina.gooline.features.orders.domain.OrdersRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SupabaseOrdersRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : OrdersRepository{
    override suspend fun getAvailableCargos(): List<CargoInfo> = withContext(Dispatchers.IO){
        val response = supabaseClient.postgrest["cargos"]
            .select()
            .decodeList<CargoDto>()

        response.map { dto ->
            CargoInfo(
                id = dto.id,
                fromCity = dto.fromCity,
                fromDate = dto.fromDate,
                toCity = dto.toCity,
                toDate = dto.toDate,
                distance = "${dto.distance} km",
                weight = "${dto.weight} Ton",
                volume = "${dto.volume} m³",
                transportType = dto.transportType,
                price = String.format("%,.0f UZS", dto.price),
                cargoType = dto.cargoType,
                paymentType = dto.paymentType
            )
        }
    }

    override suspend fun getCargoById(id: String): CargoInfo? {
        return try {
            val cargoDto = supabaseClient
                .from("cargos")
                .select {
                    filter { eq("id",id) }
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
            supabaseClient.from("cargos").update({
                set("status", "accepted")
            }) {
                filter {
                    eq("id",id)
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
























