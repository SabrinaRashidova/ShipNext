package com.sabrina.gooline.features.my_cargos.presentation

import com.sabrina.gooline.features.orders.domain.model.CargoInfo


data class MyCargosState(
    val isLoading: Boolean = true,
    val cargos: List<CargoInfo> = emptyList(),
    val error: String? = null
)