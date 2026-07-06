package com.sabrina.gooline.features.active_orders.presentation

sealed interface ActiveOrdersIntent {
    object LoadActiveCargos : ActiveOrdersIntent
}