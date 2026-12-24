package com.sabrina.shipnext.feature.auth.forgotpassword.presentation.forgotpasswordotp

sealed interface ForgotPasswordOtpIntent {

    data class OnOtpChanged(val otp: String) : ForgotPasswordOtpIntent
    data object OnVerifyClicked : ForgotPasswordOtpIntent
}