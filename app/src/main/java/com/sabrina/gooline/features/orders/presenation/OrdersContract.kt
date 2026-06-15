package com.sabrina.gooline.features.orders.presenation

import com.sabrina.gooline.core.components.CargoInfo

data class OrdersState(
    val isLoading: Boolean = false,
    val cargos: List<CargoInfo> = emptyList(),
    val error : String? = null
)

sealed interface OrdersIntent {
    object LoadCargos : OrdersIntent
    object RefreshCargos: OrdersIntent
}