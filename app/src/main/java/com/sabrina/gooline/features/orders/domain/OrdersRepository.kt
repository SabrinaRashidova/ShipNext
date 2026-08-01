package com.sabrina.gooline.features.orders.domain

import com.sabrina.gooline.core.components.cargo.CargoInfo
import com.sabrina.gooline.domain.model.CargoInfo
import kotlinx.coroutines.flow.Flow

interface OrdersRepository {
    suspend fun getAvailableCargos(): List<CargoInfo>
    suspend fun getCargoById(id: String): CargoInfo?
    suspend fun acceptCargo(id: String): Boolean
    suspend fun getActiveCargos(): List<CargoInfo>
    suspend fun reportCargoIssue(cargoId: String, reason: String, description: String? = null) : Result<Unit>

    fun observeActiveCargosStream(): Flow<List<CargoInfo>>
}

