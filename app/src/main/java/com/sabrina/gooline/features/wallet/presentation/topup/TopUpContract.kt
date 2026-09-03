package com.sabrina.gooline.features.wallet.presentation.topup

data class TopUpState(
    val selectedProvider: PaymentProvider = PaymentProvider.CLICK,
    val amountText: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String ? = null
){
    val parsedAmount: Long
        get() = amountText.toLongOrNull() ?: 0L

    val isValidAmount: Boolean
        get() = parsedAmount >= 5000L
}

sealed interface TopUpIntent {
    data class SelectProvider(val provider: PaymentProvider) : TopUpIntent
    data class OnAmountChanged(val amount: String) : TopUpIntent
    data class SelectPresetAmount(val amount: Long) : TopUpIntent
    data object InitiatePayment : TopUpIntent
}

sealed interface TopUpEvent {
    data class NavigateToPaymentGateway(val url: String) : TopUpEvent
    data class ShowError(val message: String) : TopUpEvent
    data object PaymentSuccess: TopUpEvent
}