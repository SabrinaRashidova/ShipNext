package com.sabrina.gooline

import com.sabrina.gooline.features.cargo.domain.model.CargoInfo
import com.sabrina.gooline.features.orders.domain.OrdersRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FakeOrdersRepository: OrdersRepository {

    private var availableCargosList = mutableListOf<CargoInfo>()
    private val activeCargosStateFlow = MutableStateFlow<List<CargoInfo>>(emptyList())
    private var shouldReturnError = false

    fun setAvailableCargos(cargos: List<CargoInfo>) {
        availableCargosList.clear()
        availableCargosList.addAll(cargos)
    }

    fun setActiveCargos(cargos: List<CargoInfo>) {
        activeCargosStateFlow.value = cargos
    }

    fun setShouldReturnError(value: Boolean){
        shouldReturnError = value
    }

    override val cargoAcceptedEvent: SharedFlow<String>
        get() = TODO("Not yet implemented")

    override suspend fun getAvailableCargos(): List<CargoInfo> {
        if (shouldReturnError) {
            throw Exception("Failed to fetch available cargos")
        }
        return availableCargosList
    }

    override suspend fun getCargoById(id: String): CargoInfo? {
        if (shouldReturnError){
            throw Exception("Failed to fetch cargo details")
        }
        return availableCargosList.find { it.id == id }
            ?: activeCargosStateFlow.value.find { it.id == id }
    }

    override suspend fun acceptCargo(id: String): Boolean {
        if (shouldReturnError) return false

        val targetCargo = availableCargosList.find { it.id == id} ?: return false
        availableCargosList.remove(targetCargo)

        activeCargosStateFlow.update { currentActive ->
            currentActive + targetCargo.copy(status = "accepted")
        }

        return true
    }

    override suspend fun getActiveCargos(): List<CargoInfo> {
        if (shouldReturnError) {
            throw Exception("Failed to fetch active cargos")
        }
        return activeCargosStateFlow.value
    }

    override suspend fun getMyCargos(): List<CargoInfo> {
        TODO("Not yet implemented")
    }

    override suspend fun reportCargoIssue(
        cargoId: String,
        reason: String,
        description: String?,
    ): Result<Unit> {
        return if (shouldReturnError){
            Result.failure(Exception("Failed to report issue"))
        }else {
            Result.success(Unit)
        }
    }

    override fun observeActiveCargosStream(): Flow<List<CargoInfo>> {
        return activeCargosStateFlow.asStateFlow()
    }

    override fun observeAvailableCargoStream(): Flow<List<CargoInfo>> {
        return activeCargosStateFlow.asStateFlow()
    }

    override suspend fun updateCargoStatus(
        cargoId: String,
        newStatus: String,
    ): Result<Unit> {
        TODO("Not yet implemented")
    }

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
        TODO("Not yet implemented")
    }
}