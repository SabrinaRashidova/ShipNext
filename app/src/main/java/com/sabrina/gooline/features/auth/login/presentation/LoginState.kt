package com.sabrina.gooline.features.auth.login.presentation

data class LoginState(
    val phone: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val rememberMe: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)