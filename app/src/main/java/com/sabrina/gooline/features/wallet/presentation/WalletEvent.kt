package com.sabrina.gooline.features.wallet.presentation

sealed interface WalletEvent {
    data object WithdrawSuccess : WalletEvent
    data class ShowError(val message: String) : WalletEvent
}