package com.sabrina.shipnext.features.wallet.presentation

sealed interface WalletEvent {
    data object WithdrawRequestCreated : WalletEvent
    data class ShowError(val message: String) : WalletEvent
}
