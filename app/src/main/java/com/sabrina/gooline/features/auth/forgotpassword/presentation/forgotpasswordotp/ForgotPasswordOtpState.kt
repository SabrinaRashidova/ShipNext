package com.sabrina.gooline.features.auth.forgotpassword.presentation.forgotpasswordotp

data class ForgotPasswordOtpState(
    val otp: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
