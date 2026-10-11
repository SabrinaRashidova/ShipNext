package com.sabrina.gooline.features.wallet.presentation.topup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.gooline.features.wallet.domain.repository.WalletRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TopUpViewModel @Inject constructor(
    private val walletRepository: WalletRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TopUpState())
    val state: StateFlow<TopUpState> = _state.asStateFlow()

    private val _events = Channel<TopUpEvent>()
    val events = _events.receiveAsFlow()


    fun onIntent(intent: TopUpIntent){
        when(intent) {
            is TopUpIntent.SelectProvider -> {
                _state.update { it.copy(selectedProvider = intent.provider) }
            }
            is TopUpIntent.OnAmountChanged -> {
                val digitsOnly = intent.amount.filter { it.isDigit() }
                if (digitsOnly.length <= 9){
                    _state.update { it.copy(amountText = digitsOnly) }
                }
            }
            is TopUpIntent.SelectPresetAmount -> {
                _state.update { it.copy(amountText = intent.amount.toString()) }
            }
            TopUpIntent.InitiatePayment -> initiatePayment()
        }
    }


    private fun initiatePayment() {
        val currentState = _state.value
        if (!currentState.isValidAmount || currentState.isLoading) return

     //set loading before launching so rapid taps cannot start duplicate top-ups.
        _state.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            walletRepository.topUpBalance(
                currentState.parsedAmount,
                currentState.selectedProvider.displayName
            )
                .onSuccess {
                    _state.update { it.copy(isLoading = false) }
                    _events.send(TopUpEvent.PaymentSuccess)
                }
                .onFailure { error->
                    val message = error.localizedMessage ?: "To'lovni amalga oshirishda xatolik yuz berdi"
                    _state.update { it.copy(isLoading = false, errorMessage = message) }
                    _events.send(TopUpEvent.ShowError(message))
                }
        }
    }
}
