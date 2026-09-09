package com.sabrina.gooline.features.auth.verify.presentation

sealed interface VerifyOtpIntent{
    data class OnOtpChanged(
        val otp: String
    ) : VerifyOtpIntent

    data object OnVerifyClicked : VerifyOtpIntent

    data object OnResendClicked : VerifyOtpIntent
}
