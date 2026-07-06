package com.sabrina.gooline.features.active_orders.presentation

import com.sabrina.gooline.core.components.CargoInfo

data class ActiveOrdersState(
    val isLoading: Boolean = false,
    val activeCargos: List<CargoInfo> = emptyList(),
    val error: String? = null
)
