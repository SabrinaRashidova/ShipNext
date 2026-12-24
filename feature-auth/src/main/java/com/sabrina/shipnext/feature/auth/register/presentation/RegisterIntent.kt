package com.sabrina.shipnext.feature.auth.register.presentation

sealed interface RegisterIntent {
    data class OnNameChanged(val name: String) : RegisterIntent
    data class OnPhoneChanged(val phone: String) : RegisterIntent
    data class OnPasswordChanged(val password: String): RegisterIntent
    data class OnConfirmPasswordChanged(val confirmPassword: String) : RegisterIntent
    object OnTogglePasswordVisibility: RegisterIntent
    object OnToggleConfirmPasswordVisibility: RegisterIntent
    object OnRegisterClicked: RegisterIntent
}