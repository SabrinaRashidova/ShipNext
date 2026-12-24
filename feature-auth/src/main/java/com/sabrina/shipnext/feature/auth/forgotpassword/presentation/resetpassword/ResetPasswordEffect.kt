package com.sabrina.shipnext.feature.auth.forgotpassword.presentation.resetpassword

sealed interface ResetPasswordEffect {
    data object NavigateToLogin : ResetPasswordEffect
    data class ShowMessage(val message: String) : ResetPasswordEffect
}