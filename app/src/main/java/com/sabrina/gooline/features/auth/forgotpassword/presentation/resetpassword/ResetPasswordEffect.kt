package com.sabrina.gooline.features.auth.forgotpassword.presentation.resetpassword

sealed interface ResetPasswordEffect {
    data object NavigateToLogin : ResetPasswordEffect
    data class ShowMessage(val message: String) : ResetPasswordEffect
}