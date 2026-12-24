package com.sabrina.shipnext.feature.auth.forgotpassword.presentation.forgotpassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.shipnext.feature.auth.core.validation.isValidUzbekPhone
import com.sabrina.shipnext.feature.auth.core.validation.normalizeUzbekPhone
import com.sabrina.shipnext.feature.auth.forgotpassword.domain.PasswordRecoveryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val repository: PasswordRecoveryRepository
) : ViewModel(){

    private val _state = MutableStateFlow(ForgotPasswordState())
    val state = _state.asStateFlow()

    private val _effect = Channel<ForgotPasswordEffect>()
    val effect = _effect.receiveAsFlow()

    fun handleIntent(intent: ForgotPasswordIntent){
        when(intent) {
            is ForgotPasswordIntent.OnPhoneChanged -> {
                _state.update {
                    it.copy(
                        phone = intent.phone,
                        errorMessage = null
                    )
                }
            }
            ForgotPasswordIntent.OnSendOtpClicked -> sendOtp()
        }
    }

    private fun sendOtp(){
        if (_state.value.isLoading) return

        val currentPhone = _state.value.phone
        if (!isValidUzbekPhone(currentPhone)){
            viewModelScope.launch {
                _effect.send(
                    ForgotPasswordEffect.ShowMessage(
                        "Telefon raqamini to'g'ri kiriting"
                    )
                )
            }
            return
        }

        val normalizedPhone = normalizeUzbekPhone(currentPhone)
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true
            )

            val result = repository.sendOtp(normalizedPhone)
            _state.value = _state.value.copy(isLoading = false)

            result
                .onSuccess {
                    _effect.send(
                        ForgotPasswordEffect.NavigateToOtp(
                            normalizedPhone
                        )
                    )
                }
                .onFailure { error->
                    _effect.send(
                        ForgotPasswordEffect.ShowMessage(
                            error.localizedMessage ?:  "SMS kodini yuborishda xatolik yuz berdi"
                        )
                    )
                }
        }
    }
}