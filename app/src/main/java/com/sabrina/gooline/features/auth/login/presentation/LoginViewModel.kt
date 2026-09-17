package com.sabrina.gooline.features.auth.login.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.gooline.features.auth.core.validation.isValidUzbekPhone
import com.sabrina.gooline.features.auth.core.validation.normalizeUzbekPhone
import com.sabrina.gooline.features.auth.data.RememberMeDataSource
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
    private val authRepository: AuthRepository,
    private val rememberMeDataSource: RememberMeDataSource
) : ViewModel(){

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    private val _effect = Channel<LoginEffect>()
    val effect = _effect.receiveAsFlow()

    val currentRememberMe = _state.value.rememberMe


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
                viewModelScope.launch {
                    rememberMeDataSource.setRememberMe(intent.isChecked)
                }
            }
            LoginIntent.OnLoginClicked -> {
                executeLogin()
            }
        }
    }

    private fun executeLogin(){
        if (_state.value.isLoading) return

        val currentPhone = _state.value.phone
        val currentPassword = _state.value.password
        val currentRememberMe = _state.value.rememberMe

        if (currentPhone.isBlank() && currentPassword.isBlank()){
            viewModelScope.launch {
                _effect.send(
                    LoginEffect.ShowMessage(
                        "Telefon raqami va maxfiy kalitni kiriting"
                    )
                )
            }
            return
        }

        if (!isValidUzbekPhone(currentPhone)){
            viewModelScope.launch {
                _effect.send(
                    LoginEffect.ShowMessage(
                        "Telefon raqamini to'g'ri kiriting"
                    )
                )
            }
            return
        }

        if (currentPassword.isBlank()) {
            viewModelScope.launch {
                _effect.send(
                    LoginEffect.ShowMessage(
                        "Maxfiy kalitni kiriting"
                    )
                )
            }
            return
        }

        if (currentPassword.length < 6) {
            _state.value =
                _state.value.copy(errorMessage = "Iltimos, ma'lumotlarni to'g'ri kiriting")
            return
        }

        val normalizedPhone = normalizeUzbekPhone(currentPhone)

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            val result = authRepository.loginWithPhone(normalizedPhone, currentPassword,currentRememberMe)

            _state.value = _state.value.copy(isLoading = false)

            result.onSuccess {
                _effect.send(LoginEffect.NavigateToHome)
            }.onFailure { error ->
                _state.value = _state.value.copy(errorMessage = error.localizedMessage ?: "Noma'lum xatolik yuz berdi")
            }
        }
    }

}