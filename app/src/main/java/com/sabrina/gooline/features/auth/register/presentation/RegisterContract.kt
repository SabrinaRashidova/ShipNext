package com.sabrina.gooline.features.auth.register.presentation

data class RegisterState(
    val name: String = "",
    val phone: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

sealed interface RegisterIntent {
    data class OnNameChanged(val name: String) : RegisterIntent
    data class OnPhoneChanged(val phone: String) : RegisterIntent
    data class OnPasswordChanged(val password: String): RegisterIntent
    data class OnConfirmPasswordChanged(val confirmPassword: String) : RegisterIntent
    object OnTogglePasswordVisibility: RegisterIntent
    object OnToggleConfirmPasswordVisibility: RegisterIntent
    object OnRegisterClicked: RegisterIntent
}

sealed interface RegisterEffect {
    object NavigateToHome : RegisterEffect
}