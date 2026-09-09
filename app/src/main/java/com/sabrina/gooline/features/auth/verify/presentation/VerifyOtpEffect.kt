package com.sabrina.gooline.features.auth.verify.presentation

sealed interface VerifyOtpEffect {
    data object NavigateToHome : VerifyOtpEffect

    data class ShowMessage(
        val message: String
    ) : VerifyOtpEffect
}