package com.sabrina.shipnext.feature.auth.login.presentation

sealed interface LoginEffect {
    object NavigateToHome: LoginEffect
    data class ShowMessage(val message: String): LoginEffect
}
