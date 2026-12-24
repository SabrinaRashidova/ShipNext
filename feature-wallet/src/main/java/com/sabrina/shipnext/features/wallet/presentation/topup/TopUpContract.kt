package com.sabrina.shipnext.features.wallet.presentation.topup

import com.sabrina.shipnext.features.wallet.domain.model.DemoTopUpOutcome
import com.sabrina.shipnext.features.wallet.domain.model.DemoTopUpPayment

data class TopUpState(
    val selectedProvider: PaymentProvider = PaymentProvider.CLICK,
    val amountText: String = "",
    val isLoading: Boolean = false,
    val isResolvingPayment: Boolean = false,
    val checkoutPayment: DemoTopUpPayment? = null,
    val errorMessage: String ? = null
){
    val parsedAmount: Long
        get() = amountText.toLongOrNull() ?: 0L

    val isValidAmount: Boolean
        get() = parsedAmount in 5_000L..50_000_000L
}

sealed interface TopUpIntent {
    data class SelectProvider(val provider: PaymentProvider) : TopUpIntent
    data class OnAmountChanged(val amount: String) : TopUpIntent
    data class SelectPresetAmount(val amount: Long) : TopUpIntent
    data object InitiatePayment : TopUpIntent
    data class ResolveDemoPayment(val outcome: DemoTopUpOutcome): TopUpIntent
}

sealed interface TopUpEvent {
    data class PaymentResolved(val status: String) : TopUpEvent
    data class ShowError(val message: String) : TopUpEvent
}
