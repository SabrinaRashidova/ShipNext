package com.sabrina.gooline.features.auth.login.presentation

sealed interface LoginEffect {
    object NavigateToHome: LoginEffect
    data class ShowToast(val message: String): LoginEffect
}
