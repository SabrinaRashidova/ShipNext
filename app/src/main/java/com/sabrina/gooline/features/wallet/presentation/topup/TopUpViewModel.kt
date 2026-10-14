package com.sabrina.gooline.features.wallet.presentation.topup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.gooline.features.wallet.domain.enum.DemoTopUpOutcome
import com.sabrina.gooline.features.wallet.domain.model.DemoTopUpPayment
import com.sabrina.gooline.features.wallet.domain.repository.TopUpCheckoutRepository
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
    private val topUpCheckoutRepository: TopUpCheckoutRepository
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
            TopUpIntent.InitiatePayment -> createDemoPayment()
            is TopUpIntent.ResolveDemoPayment -> resolveDemoPayment(intent.outcome)
        }
    }


    private fun createDemoPayment() {
        val currentState = _state.value
        if (!currentState.isValidAmount || currentState.isLoading) return

        // mark loading before launch so rapid taps cannot start duplicate checkout requests.
        _state.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            topUpCheckoutRepository.createDemoPayment(
                currentState.parsedAmount,
                currentState.selectedProvider.displayName
            )
                .onSuccess { payment ->
                    _state.update { it.copy(isLoading = false, checkoutPayment = payment, errorMessage = null) }
                }
                .onFailure { error->
                    showError(
                        error.localizedMessage ?: "Could not start the demo payment."
                    )
                }
        }
    }

    private fun resolveDemoPayment(outcome: DemoTopUpOutcome) {
        val payment = _state.value.checkoutPayment ?: return
        if (_state.value.isResolvingPayment) return

        _state.update {
            it.copy(isResolvingPayment = true, errorMessage = null)
        }

        viewModelScope.launch {
            topUpCheckoutRepository.resoveDemoPayment(
                paymentId = payment.id,
                outcome = outcome
            )
                .onSuccess { status->
                    _state.update {
                        it.copy(
                            isResolvingPayment = false,
                            checkoutPayment = null,
                            errorMessage = null
                        )
                    }
                    _events.send(TopUpEvent.PaymentResolved(status))
                }
                .onFailure { error->
                    _state.update { it.copy(isResolvingPayment = false) }
                    _events.send(
                        TopUpEvent.ShowError(error.localizedMessage ?:  "Could not resolve the demo payment.")
                    )
                }
        }
    }

    private suspend fun showError(message: String){
        _state.update { it.copy(isLoading = false, errorMessage = message) }
        _events.send(TopUpEvent.ShowError(message))
    }
}
