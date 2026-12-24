package com.sabrina.shipnext.features.cargo_detail.presentation

import com.sabrina.shipnext.features.orders.domain.model.CargoInfo


data class CargoDetailsState(
    val isLoading: Boolean = false,
    val cargo: CargoInfo? = null,
    val error: String? = null,
    val isAccepting: Boolean = false,
    val isAcceptedSuccess: Boolean = false
)
