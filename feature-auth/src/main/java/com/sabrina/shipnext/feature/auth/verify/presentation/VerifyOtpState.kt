package com.sabrina.shipnext.feature.auth.verify.presentation

data class VerifyOtpState(
    val phone: String = "",
    val otp: String = "",
    val isLoading: Boolean = false,
    val isResending: Boolean = false,
    val resendSeconds: Int = 0,
    val errorMessage: String? = null
)
