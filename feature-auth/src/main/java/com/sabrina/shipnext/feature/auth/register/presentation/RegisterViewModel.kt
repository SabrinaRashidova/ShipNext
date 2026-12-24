package com.sabrina.shipnext.feature.auth.register.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.shipnext.feature.auth.core.validation.isValidUzbekPhone
import com.sabrina.shipnext.feature.auth.core.validation.normalizeUzbekPhone
import com.sabrina.shipnext.feature.auth.domain.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterState())
    val state: StateFlow<RegisterState> = _state.asStateFlow()

    private val _effect = Channel<RegisterEffect>()
    val effect = _effect.receiveAsFlow()

    fun handleIntent(intent: RegisterIntent) {
        when (intent) {
            is RegisterIntent.OnNameChanged -> {
                _state.value = _state.value.copy(name = intent.name, errorMessage = null)
            }
            is RegisterIntent.OnPhoneChanged -> {
                _state.value = _state.value.copy(phone = intent.phone, errorMessage = null)
            }
            is RegisterIntent.OnPasswordChanged -> {
                _state.value = _state.value.copy(password = intent.password, errorMessage = null)
            }
            is RegisterIntent.OnConfirmPasswordChanged -> {
                _state.value = _state.value.copy(confirmPassword = intent.confirmPassword, errorMessage = null)
            }
            RegisterIntent.OnTogglePasswordVisibility -> {
                _state.value = _state.value.copy(isPasswordVisible = !_state.value.isPasswordVisible)
            }
            RegisterIntent.OnToggleConfirmPasswordVisibility -> {
                _state.value = _state.value.copy(isConfirmPasswordVisible = !_state.value.isConfirmPasswordVisible)
            }
            RegisterIntent.OnRegisterClicked -> {
                executeRegister()
            }
        }
    }

    private fun executeRegister() {
        if (_state.value.isLoading) return

        val currentName = _state.value.name
        val currentPhone = _state.value.phone
        val currentPassword = _state.value.password
        val currentConfirmPassword = _state.value.confirmPassword

        if (currentName.isBlank()){
            _state.value = _state.value.copy(
                errorMessage = "Ismingizni kiriting"
            )
            return
        }

        if (!isValidUzbekPhone(currentPhone)){
            _state.value = _state.value.copy(
                errorMessage = "Telefon raqamingizni to'g'ri kiriting"
            )
            return
        }

        if (currentPassword.length < 6){
            _state.value = _state.value.copy(
                errorMessage = "Maxfiy kalit kamida 6 ta belgidan iborat bo'lishi kerak"
            )
            return
        }

        if (currentPassword != currentConfirmPassword) {
            _state.value = _state.value.copy(
                errorMessage = "Kiritilgan maxfiy kalitlar bir-biriga mos kelmadi!"
            )
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            val normalizedPhone = normalizeUzbekPhone(currentPhone)

            val result = authRepository.registerWithPhone(
                name = currentName,
                phone = normalizedPhone,
                password = currentPassword
            )

            _state.value = _state.value.copy(isLoading = false)

            result.onSuccess {
                _effect.send(RegisterEffect.NavigateToVerifyOtp(phone = normalizedPhone))
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    errorMessage = error.localizedMessage ?: "Ro'yxatdan o'tishda xatolik yuz berdi"
                )
            }
        }
    }
}