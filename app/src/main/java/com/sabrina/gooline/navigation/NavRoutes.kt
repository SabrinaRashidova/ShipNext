package com.sabrina.gooline.navigation

import kotlinx.serialization.Serializable


@Serializable
object AuthGraph

@Serializable
object MainGraph

@Serializable
object LoginRoute

@Serializable
object RegisterRoute

@Serializable
object OrdersRoute

@Serializable
object ProcessRoute

@Serializable
object WalletRoute

@Serializable
object ProfileRoute

@Serializable
data class CargoDetailsRoute(val cargoId: String)

@Serializable
object TopUpRoute












