package com.sabrina.gooline.features.auth.forgotpassword.presentation.forgotpassword

sealed interface ForgotPasswordEffect {
    data class NavigateToOtp(
        val phone: String
    ) : ForgotPasswordEffect

    data class ShowMessage(
        val message: String
    ) : ForgotPasswordEffect
}