package com.sabrina.gooline.features.orders.domain

import com.sabrina.gooline.domain.model.CargoInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow

interface OrdersRepository {
    val cargoAcceptedEvent: SharedFlow<String>

    suspend fun getAvailableCargos(): Result<List<CargoInfo>>
    suspend fun getCargoById(id: String):Result<CargoInfo?>
    suspend fun getActiveCargos(): Result<List<CargoInfo>>
    suspend fun getMyCargos(): Result<List<CargoInfo>>
    suspend fun acceptCargo(id: String): Result<Unit>
    suspend fun reportCargoIssue(cargoId: String, reason: String, description: String? = null) : Result<Unit>

    fun observeActiveCargosStream(): Flow<List<CargoInfo>>
    fun observeAvailableCargoStream(): Flow<List<CargoInfo>>

    suspend fun updateCargoStatus(cargoId: String, newStatus: String): Result<Unit>
    suspend fun createCargo(
        fromCity: String,
        toCity: String,
        weight: Double,
        volume: Double,
        transportType: String,
        price: Double,
        clientName: String,
        clientPhone: String
    )
}


















