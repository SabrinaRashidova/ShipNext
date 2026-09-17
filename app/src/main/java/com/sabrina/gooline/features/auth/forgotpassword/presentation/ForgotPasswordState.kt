package com.sabrina.gooline.features.auth.forgotpassword.presentation

data class ForgotPasswordState(
    val phone: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
