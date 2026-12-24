package com.sabrina.shipnext.feature.auth.forgotpassword.presentation.forgotpasswordotp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.shipnext.feature.auth.forgotpassword.domain.PasswordRecoveryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ForgotPasswordOtpViewModel @Inject constructor(
    private val repository: PasswordRecoveryRepository
) : ViewModel(){

    private val _state = MutableStateFlow(ForgotPasswordOtpState())
    val state = _state.asStateFlow()

    private val _effect = Channel<ForgotPasswordOtpEffect>()
    val effect = _effect.receiveAsFlow()

    fun handleIntent(intent: ForgotPasswordOtpIntent,phone: String){
        when(intent){
            is ForgotPasswordOtpIntent.OnOtpChanged -> {
                val filteredOtp = intent.otp.filter { it.isDigit() }.take(6)
                _state.value = _state.value.copy(
                    otp = filteredOtp,
                    errorMessage = null
                )
            }
            ForgotPasswordOtpIntent.OnVerifyClicked -> {
                verifyOtp(phone)
            }
        }
    }

    private fun verifyOtp(phone: String) {
        if (_state.value.isLoading) return

        val otp = _state.value.otp
        if (otp.length != 6) {
            viewModelScope.launch {
                _effect.send(
                    ForgotPasswordOtpEffect.ShowMessage("6 xonali kodni kiriting")
                )
            }
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            val result = repository.verifyOtp(
                phone = phone,
                otp = otp
            )

            _state.value = _state.value.copy(isLoading = false)

            result
                .onSuccess {
                    _effect.send(ForgotPasswordOtpEffect.NavigateToResetPassword)
                }
                .onFailure { error->
                    _effect.send(
                        ForgotPasswordOtpEffect.ShowMessage(error.localizedMessage ?: "Tasdiqlash kodi noto'g'ri")
                    )
                }
        }
    }
}