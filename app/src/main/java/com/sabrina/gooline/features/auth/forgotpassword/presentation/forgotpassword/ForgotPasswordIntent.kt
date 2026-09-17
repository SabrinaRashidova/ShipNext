package com.sabrina.gooline.features.auth.forgotpassword.presentation.forgotpassword

sealed interface ForgotPasswordIntent {
    data class OnPhoneChanged(
        val phone: String
    ) : ForgotPasswordIntent

    data object OnSendOtpClicked : ForgotPasswordIntent
}