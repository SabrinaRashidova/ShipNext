package com.sabrina.gooline.feature.auth.register.presentation

sealed interface RegisterEffect {
    data class NavigateToVerifyOtp(
        val phone: String
    ) : RegisterEffect

    data class ShowMessage(
        val message: String
    ) : RegisterEffect
}