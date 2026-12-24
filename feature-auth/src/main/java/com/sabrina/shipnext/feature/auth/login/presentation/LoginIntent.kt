package com.sabrina.shipnext.feature.auth.login.presentation

sealed interface LoginIntent {
    data class OnPhoneChanged(val phone: String) : LoginIntent
    data class OnPasswordChanged(val password: String) : LoginIntent
    object OnTogglePasswordVisibility : LoginIntent
    data class OnToggleRememberMe(val isChecked: Boolean) : LoginIntent
    object OnLoginClicked : LoginIntent
}