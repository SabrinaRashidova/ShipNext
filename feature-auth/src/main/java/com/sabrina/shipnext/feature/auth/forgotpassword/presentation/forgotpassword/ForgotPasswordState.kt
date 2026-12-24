package com.sabrina.shipnext.feature.auth.forgotpassword.presentation.forgotpassword

data class ForgotPasswordState(
    val phone: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
