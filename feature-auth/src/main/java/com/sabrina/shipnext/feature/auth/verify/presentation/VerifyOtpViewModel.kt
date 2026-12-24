package com.sabrina.shipnext.feature.auth.verify.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.shipnext.feature.auth.domain.OtpRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VerifyOtpViewModel @Inject constructor(
    private val otpRepository: OtpRepository
) : ViewModel() {

    companion object {
        private const val RESEND_COOLDOWN_SECONDS = 30
        private const val OTP_LENGTH = 6
    }

    private val _state = MutableStateFlow(VerifyOtpState())
    val state: StateFlow<VerifyOtpState> = _state.asStateFlow()

    private val _effect = Channel<VerifyOtpEffect>()
    val effect = _effect.receiveAsFlow()

    private var countdownJob: Job? = null

    fun initialize(phone: String) {
        if (_state.value.phone == phone) return

        _state.value = _state.value.copy(
            phone = phone,
            otp = "",
            errorMessage = null
        )

        startResendCooldown()
    }

    fun handleIntent(intent: VerifyOtpIntent){
        when(intent){
            is VerifyOtpIntent.OnOtpChanged -> onOtpChanged(intent.otp)
            is VerifyOtpIntent.OnVerifyClicked -> verifyOtp()
            is VerifyOtpIntent.OnResendClicked -> resendOtp()
        }
    }

    private fun onOtpChanged(value: String){
        val otp = value
            .filter { it.isDigit() }
            .take(OTP_LENGTH)

        _state.value = _state.value.copy(
            otp = otp,
            errorMessage = null
        )
    }

    private fun verifyOtp(){
        val currentState = _state.value
        if (currentState.isLoading) return

        if (currentState.otp.length != OTP_LENGTH){
            viewModelScope.launch {
                _effect.send(
                    VerifyOtpEffect.ShowMessage(
                        "6 xonali kodni kiriting"
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                errorMessage = null
            )

            val result = otpRepository.verifyOtp(
                phone = currentState.phone,
                otp = currentState.otp
            )

            _state.value = _state.value.copy(
                isLoading = false
            )

            result
                .onSuccess {
                    _effect.send(
                        VerifyOtpEffect.NavigateToHome
                    )
                }
                .onFailure {
                    _effect.send(
                        VerifyOtpEffect.ShowMessage(
                            "Tasdiqlash kodi noto'g'ri"
                        )
                    )
                }
        }
    }


    private fun resendOtp(){
        val currentState = _state.value

        if (currentState.isResending) return

        if (currentState.resendSeconds > 0) return

        viewModelScope.launch {
            _state.value = _state.value.copy(
                isResending = true,
                errorMessage = null
            )

            val result = otpRepository.resendOtp(
                phone = currentState.phone
            )

            _state.value = _state.value.copy(
                isResending = false
            )

            result
                .onSuccess {
                    startResendCooldown()
                    _effect.send(
                        VerifyOtpEffect.ShowMessage(
                            "Yangi kod yuborildi"
                        )
                    )
                }
                .onFailure { error->
                    _state.value = _state.value.copy(
                        errorMessage = error.localizedMessage  ?: "Tasdiqlashda xatolik yuz berdi"
                    )
                }
        }
    }

    private fun startResendCooldown() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            for (seconds in RESEND_COOLDOWN_SECONDS downTo 0) {
                _state.value = _state.value.copy(
                    resendSeconds = seconds
                )
                delay(1_000)
            }
        }
    }

    override fun onCleared() {
        countdownJob?.cancel()
        super.onCleared()
    }
}




















