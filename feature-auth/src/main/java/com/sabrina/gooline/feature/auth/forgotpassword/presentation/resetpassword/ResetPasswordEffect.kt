package com.sabrina.gooline.feature.auth.forgotpassword.presentation.resetpassword

sealed interface ResetPasswordEffect {
    data object NavigateToLogin : ResetPasswordEffect
    data class ShowMessage(val message: String) : ResetPasswordEffect
}