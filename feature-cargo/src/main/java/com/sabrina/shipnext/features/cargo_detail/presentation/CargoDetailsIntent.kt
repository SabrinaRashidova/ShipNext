package com.sabrina.shipnext.features.cargo_detail.presentation

sealed interface CargoDetailsIntent {
    data class LoadCargoDetails(val id: String) : CargoDetailsIntent
    object AcceptCargo : CargoDetailsIntent
}