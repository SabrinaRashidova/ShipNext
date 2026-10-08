package com.sabrina.gooline.features.wallet.presentation.components.cards.addcard

sealed interface AddCardUiState {
    data object Idle : AddCardUiState
    data object SubmittingCard : AddCardUiState
    data class AwaitingOtp(
        val transactionId: String,
        val maskedPhone: String = "+998 (90) ***-**-12"
    ) : AddCardUiState
    data object VerifyingOtp : AddCardUiState
    data object Success : AddCardUiState
    data class Error(val message: String) : AddCardUiState
}