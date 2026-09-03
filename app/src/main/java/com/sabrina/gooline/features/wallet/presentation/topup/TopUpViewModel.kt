package com.sabrina.gooline.features.wallet.presentation.topup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TopUpViewModel @Inject constructor(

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

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                delay(1200)
                val checkoutUrl = "https://checkout.gooline.uz/pay?provider=${currentState.selectedProvider.name.lowercase()}&amount=${currentState.parsedAmount}"

                _events.send(TopUpEvent.NavigateToPaymentGateway(checkoutUrl))
            }catch (e: Exception){
                val message = e.message ?: "To'lovni amalga oshirishda xatolik yuz berdi"
                _state.update { it.copy(errorMessage = message) }
                _events.send(TopUpEvent.ShowError(message))
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }
}