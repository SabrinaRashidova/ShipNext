package com.sabrina.shipnext.feature.auth.forgotpassword.presentation.forgotpasswordotp

data class ForgotPasswordOtpState(
    val otp: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
