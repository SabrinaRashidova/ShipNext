package com.sabrina.gooline.navigation

import kotlinx.serialization.Serializable

@Serializable
object OrdersRoute

@Serializable
object MainRoute

@Serializable
data class CargoDetailsRoute(val cargoId: String)