package com.sabrina.shipnext.feature.auth.navigation

import kotlinx.serialization.Serializable


@Serializable
object AuthGraph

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








