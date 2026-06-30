package com.sabrina.gooline.features.auth.login.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.gooline.features.auth.domain.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel(){

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    private val _effect = Channel<LoginEffect>()
    val effect = _effect.receiveAsFlow()


    fun handleIntent(intent: LoginIntent){
        when(intent){
            is LoginIntent.OnPhoneChanged ->{
                _state.value = _state.value.copy(phone = intent.phone, errorMessage = null)
            }
            is LoginIntent.OnPasswordChanged -> {
                _state.value = _state.value.copy(password = intent.password, errorMessage = null)
            }
            LoginIntent.OnTogglePasswordVisibility -> {
                _state.value = _state.value.copy(isPasswordVisible = !_state.value.isPasswordVisible)
            }
            is LoginIntent.OnToggleRememberMe -> {
                _state.value = _state.value.copy(rememberMe = intent.isChecked)
            }
            LoginIntent.OnLoginClicked -> {
                executeLogin()
            }
        }
    }

    private fun executeLogin(){
        val currentPhone = _state.value.phone
        val currentPassword = _state.value.password

        if (currentPhone.isBlank() || currentPassword.length < 6) {
            _state.value =
                _state.value.copy(errorMessage = "Iltimos, ma'lumotlarni to'g'ri kiriting")
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            val result = authRepository.loginWithPhone(currentPhone, currentPassword)

            _state.value = _state.value.copy(isLoading = false)

            result.onSuccess {
                _effect.send(LoginEffect.NavigateToHome)
            }.onFailure { error ->
                _state.value = _state.value.copy(errorMessage = error.localizedMessage ?: "Noma'lum xatolik yuz berdi")
            }

            _state.value = _state.value.copy(isLoading = false)

            _effect.send(LoginEffect.NavigateToHome)
        }
    }

}