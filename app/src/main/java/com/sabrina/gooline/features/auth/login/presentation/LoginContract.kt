package com.sabrina.gooline.features.auth.login.presentation

sealed interface LoginIntent {
    data class OnPhoneChanged(val phone: String) : LoginIntent
    data class OnPasswordChanged(val password: String) : LoginIntent
    object OnTogglePasswordVisibility : LoginIntent
    data class OnToggleRememberMe(val isChecked: Boolean) : LoginIntent
    object OnLoginClicked : LoginIntent
}

data class LoginState(
    val phone: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val rememberMe: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

sealed interface LoginEffect {
    object NavigateToHome: LoginEffect
    data class ShowToast(val message: String): LoginEffect
}
