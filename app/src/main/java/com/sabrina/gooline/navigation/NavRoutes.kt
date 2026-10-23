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
data class VerifyOtpRoute(val phone: String)

@Serializable
object ForgotPasswordRoute

@Serializable
data class ForgotPasswordOtpRoute(val phone: String)

@Serializable
object ResetPasswordRoute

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







