package com.sabrina.gooline.features.auth.forgotpassword.presentation.resetpassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.gooline.features.auth.forgotpassword.domain.PasswordRecoveryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResetPasswordViewModel @Inject constructor(
    private val repository: PasswordRecoveryRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ResetPasswordState())
    val state = _state.asStateFlow()

    private val _effect = Channel<ResetPasswordEffect>()
    val effect = _effect.receiveAsFlow()

    fun handleIntent(intent: ResetPasswordIntent) {
        when(intent){
            is ResetPasswordIntent.OnConfirmPasswordChanged -> {
                _state.value = _state.value.copy(
                    confirmPassword = intent.password,
                    errorMessage = null
                )
            }
            is ResetPasswordIntent.OnPasswordChanged -> {
                _state.value = _state.value.copy(
                    password = intent.password,
                    errorMessage = null
                )
            }
            ResetPasswordIntent.OnResetPasswordClicked -> resetPassword()
            ResetPasswordIntent.OnToggleConfirmPasswordVisibility -> {
                _state.value = _state.value.copy(
                    isConfirmPasswordVisible = !_state.value.isConfirmPasswordVisible
                )
            }
            ResetPasswordIntent.OnTogglePasswordVisibility -> {
                _state.value = _state.value.copy(
                    isPasswordVisible = !_state.value.isPasswordVisible
                )
            }
        }
    }

    private fun resetPassword(){
        if (_state.value.isLoading) return

        val currentPassword = _state.value.password
        val currentConfirmPassword = _state.value.confirmPassword

        if (currentPassword.length < 6) {
            viewModelScope.launch {
                _effect.send(ResetPasswordEffect.ShowMessage("Parol kamida 6 ta belgidan iborat bo'lishi kerak"))
            }
            return
        }

        if (currentPassword != currentConfirmPassword) {
            viewModelScope.launch {
                _effect.send(ResetPasswordEffect.ShowMessage("Parollar mos kelmadi"))
            }
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            val result = repository.updatePassword(currentPassword)
            if (result.isSuccess){
                repository.logout()

                _state.value = _state.value.copy(isLoading = false)
                _effect.send(ResetPasswordEffect.NavigateToLogin)
            }else{
                _state.value = _state.value.copy(isLoading = false)
                _effect.send(ResetPasswordEffect.ShowMessage(
                    result.exceptionOrNull()?.localizedMessage ?: "Parolni yangilashda xatolik yuz berdi"
                ))
            }
        }
    }
}