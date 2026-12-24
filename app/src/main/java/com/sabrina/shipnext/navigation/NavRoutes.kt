package com.sabrina.shipnext.navigation

import kotlinx.serialization.Serializable

@Serializable
object MainGraph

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

@Serializable
object MyCargosRoute

@Serializable
object AboutAppRoute

@Serializable
object SettingsRoute


@Serializable
data class ChatRoute(val cargoId: String)

@Serializable
object ChatListRoute





