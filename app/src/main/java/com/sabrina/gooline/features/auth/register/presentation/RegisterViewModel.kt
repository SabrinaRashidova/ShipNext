package com.sabrina.gooline.features.auth.register.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.gooline.features.auth.domain.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val authRepository: AuthRepository
) : ViewModel(){

    private val _state = MutableStateFlow(RegisterState())
    val state: StateFlow<RegisterState> = _state.asStateFlow()

    private val _effect = Channel<RegisterEffect>()
    val effect = _effect.receiveAsFlow()

    private fun executeRegister(){
        val currentName = _state.value.name
        val currentPhone = _state.value.phone
        val currentPassword = _state.value.password

        if (currentName.isBlank() || currentPhone.isBlank() || currentPassword.length < 6){
            _state.value = _state.value.copy(
                errorMessage = "Iltimos, ma'lumotlarni to'g'ri va to'liq kiriting"
            )
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            val result = authRepository.registerWithPhone(currentPhone,currentPhone,currentPassword)

            _state.value = _state.value.copy(isLoading = false)

            result.onSuccess {
                _effect.send(RegisterEffect.NavigateToHome)
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    errorMessage = error.localizedMessage ?: "Ro'yxatdan o'tishda xatolik yuz berdi"
                )
            }
        }
    }
}