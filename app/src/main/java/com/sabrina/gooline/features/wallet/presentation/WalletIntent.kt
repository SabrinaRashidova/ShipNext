package com.sabrina.gooline.features.wallet.presentation

sealed interface WalletIntent {
    data object LoadWalletData :  WalletIntent
    data object RefreshWalletData : WalletIntent
    data class SelectedTab(val tab: WalletTab) : WalletIntent
    data class Withdraw(val amount: Double, val cardNumber: String) : WalletIntent
    data object LoadMoreTransactions :  WalletIntent
}