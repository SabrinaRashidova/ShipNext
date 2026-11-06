package com.sabrina.gooline.features.orders.data

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.sabrina.gooline.domain.model.CargoInfo
import com.sabrina.gooline.features.active_orders.data.dto.CargoIssueDto
import com.sabrina.gooline.features.orders.domain.OrdersRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SupabaseOrdersRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : OrdersRepository{
    private val _cargoAcceptedEvent = MutableSharedFlow<String>(extraBufferCapacity = 1)
    override val cargoAcceptedEvent: SharedFlow<String> = _cargoAcceptedEvent.asSharedFlow()

    override suspend fun getAvailableCargos(): Result<List<CargoInfo>> = resultOf {
        withContext(Dispatchers.IO){
            val response = supabaseClient
                .from("cargos")
                .select(columns = Columns.raw("*, profiles(*)")) {
                    filter {
                        isIn("status", listOf("ACTIVE", "active", "available", "AVAILABLE"))
                    }
                }
                .decodeList<CargoDto>()

            response.map { it.toCargoInfo() }
        }
    }

    override suspend fun getCargoById(id: String): Result<CargoInfo?> = resultOf {
        withContext(Dispatchers.IO) {
            supabaseClient
                .from("cargos")
                .select(columns = Columns.raw("*, profiles(*)")) {
                    filter { eq("id", id) }
                }
                .decodeSingleOrNull<CargoDto>()?.toCargoInfo()
        }
    }

    override suspend fun acceptCargo(id: String): Result<Unit> = resultOf{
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
        Unit

    }

    override suspend fun getActiveCargos(): Result<List<CargoInfo>> = resultOf {
        withContext(Dispatchers.IO) {
            val currentUserId = supabaseClient.auth.currentUserOrNull()?.id
                ?: error("User is not signed in")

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
        }
    }

    override suspend fun getMyCargos(): Result<List<CargoInfo>> = resultOf {
        withContext(Dispatchers.IO){
            val currentUserId = supabaseClient.auth.currentUserOrNull()?.id
                ?: error("User is not signed in")

            val response = supabaseClient
                .from("cargos")
                .select(columns = Columns.raw("*, profiles(*)")) {
                    filter {
                        eq("client_id",currentUserId)
                    }
                }
                .decodeList<CargoDto>()
            response.map { it.toCargoInfo() }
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
        val initialCargos = getActiveCargos().getOrThrow()
        send(initialCargos)

        val channel = supabaseClient.realtime.channel("active-cargos-realtime")
        val changeFlow = channel.postgresChangeFlow<PostgresAction.Update>(schema = "public") {
            table = "cargos"
        }

        channel.subscribe()

        val job = launch {
            changeFlow.collectLatest {
                val updatedCargos = getActiveCargos().getOrThrow()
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

        val initial = getAvailableCargos().getOrThrow()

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

                val updatedCargos = getAvailableCargos().getOrThrow()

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

    private suspend fun <T> resultOf(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Result.failure(error)
    }
}
























