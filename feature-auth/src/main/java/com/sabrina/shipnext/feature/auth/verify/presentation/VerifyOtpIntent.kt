package com.sabrina.shipnext.feature.auth.verify.presentation

sealed interface VerifyOtpIntent{
    data class OnOtpChanged(
        val otp: String
    ) : VerifyOtpIntent

    data object OnVerifyClicked : VerifyOtpIntent

    data object OnResendClicked : VerifyOtpIntent
}
