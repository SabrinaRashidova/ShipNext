package com.sabrina.gooline.features.auth.forgotpassword.presentation.resetpassword

sealed interface ResetPasswordIntent {
    data class OnPasswordChanged(val password: String) : ResetPasswordIntent
    data class OnConfirmPasswordChanged(val password: String) : ResetPasswordIntent
    data object OnTogglePasswordVisibility : ResetPasswordIntent
    data object OnToggleConfirmPasswordVisibility : ResetPasswordIntent
    data object OnResetPasswordClicked : ResetPasswordIntent
}