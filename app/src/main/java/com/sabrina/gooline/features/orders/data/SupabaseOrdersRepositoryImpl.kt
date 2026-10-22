package com.sabrina.gooline.features.orders.data

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.sabrina.gooline.domain.model.CargoInfo
import com.sabrina.gooline.features.active_orders.data.CargoIssueDto
import com.sabrina.gooline.features.orders.domain.OrdersRepository
import com.sabrina.gooline.features.profile.presentation.ProfileIntent
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SupabaseOrdersRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : OrdersRepository{
    override suspend fun getAvailableCargos(): List<CargoInfo> = withContext(Dispatchers.IO){
        try {
            val response = supabaseClient
                .from("cargos")
                .select(columns = Columns.raw("*, profiles(*)")) {
                    filter {
                        isIn("status", listOf("ACTIVE","active","available","AVAILABLE"))
                    }
                }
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

    private val _cargoAcceptedEvent = MutableSharedFlow<String>(extraBufferCapacity = 1)
    override val cargoAcceptedEvent: SharedFlow<String> = _cargoAcceptedEvent.asSharedFlow() // <-- Add override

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
            _cargoAcceptedEvent.tryEmit(id)
            true
        } catch (e: Exception) {
          Log.e("SupabaseDebug", "Yukni biriktirishda xatolik", e)
            false
        }
    }

    override suspend fun getActiveCargos(): List<CargoInfo> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = supabaseClient.auth.currentSessionOrNull()?.user?.id
                ?: return@withContext emptyList()

            val activeStatuses = listOf(
                "accepted", "ACCEPTED",
                "loading", "LOADING",
                "in_transit", "in-transit", "IN_TRANSIT", "IN-TRANSIT", "in transit",
                "completed", "COMPLETED",
                "delivered", "DELIVERED"
            )

            val response = supabaseClient.postgrest["cargos"]
                .select(columns = Columns.raw("*, profiles(*)")) {
                    filter {
                        isIn("status", activeStatuses)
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

    override suspend fun getMyCargos(): List<CargoInfo> = withContext(Dispatchers.IO){
        try {
            val currentUserId = supabaseClient.auth.currentUserOrNull()?.id ?: return@withContext emptyList()

            val response = supabaseClient
                .from("cargos")
                .select(columns = Columns.raw("*, profiles(*)")) {
                    filter {
                        eq("client_id",currentUserId)
                    }
                }
                .decodeList<CargoDto>()
            response.map { it.toCargoInfo() }
        }catch (e: Exception){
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

    override fun observeActiveCargosStream(): Flow<List<CargoInfo>> = channelFlow {
        val initialCargos = getActiveCargos()
        send(initialCargos)

        val channel = supabaseClient.realtime.channel("active-cargos-realtime")
        val changeFlow = channel.postgresChangeFlow<PostgresAction.Update>(schema = "public") {
            table = "cargos"
        }

        channel.subscribe()

        val job = launch {
            changeFlow.collectLatest {
                val updatedCargos = getActiveCargos()
                send(updatedCargos)
            }
        }

        awaitClose {
            job.cancel()
            launch {
                supabaseClient.realtime.removeChannel(channel)
            }
        }
    }

    override fun observeAvailableCargoStream(): Flow<List<CargoInfo>> = channelFlow {

        Log.d("CargoRealtime", "FLOW STARTED")

        val initial = getAvailableCargos()

        Log.d(
            "CargoRealtime",
            "INITIAL CARGOS: ${initial.size}"
        )

        send(initial)

        val channel = supabaseClient.channel("available-cargos-realtime")

        val changeFlow =
            channel.postgresChangeFlow<PostgresAction>(schema = "public") {
                table = "cargos"
            }

        Log.d("CargoRealtime", "CHANGE FLOW CREATED")

        val job = launch {
            changeFlow.collect { action ->

                Log.d(
                    "CargoRealtime",
                    "🔥 EVENT RECEIVED: $action"
                )

                val updatedCargos = getAvailableCargos()

                Log.d(
                    "CargoRealtime",
                    "UPDATED CARGOS: ${updatedCargos.size}"
                )

                send(updatedCargos)
            }
        }

        channel.subscribe(blockUntilSubscribed = true)

        Log.d(
            "CargoRealtime",
            "🔥 CHANNEL SUBSCRIBED"
        )

        awaitClose {
            Log.d("CargoRealtime", "FLOW CLOSED")

            job.cancel()
        }
    }

    override suspend fun updateCargoStatus(
        cargoId: String,
        newStatus: String,
    ): Result<Unit> {
        return runCatching {
            supabaseClient.from("cargos")
                .update({
                    set("status",newStatus)
                }){
                    filter {
                        eq("id",cargoId)
                    }
                }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun createCargo(
        fromCity: String,
        toCity: String,
        weight: Double,
        volume: Double,
        transportType: String,
        price: Double,
        clientName: String,
        clientPhone: String
    ) {
        val currentUserId = supabaseClient.auth.currentUserOrNull()?.id

        val newCargo = CargoDto(
            fromCity = fromCity,
            toCity = toCity,
            weight = weight,
            volume = volume,
            transportType = transportType,
            price = price,
            clientId = currentUserId,
            status = "AVAILABLE"
        )

        supabaseClient.from("cargos").insert(newCargo)
    }
}
























