package com.sabrina.gooline.features.wallet.presentation

sealed interface WalletIntent {
    data object LoadWalletData :  WalletIntent
    data object RefreshWalletData : WalletIntent
    data class SelectedTab(val tab: WalletTab) : WalletIntent
    data class Withdraw(val amount: Double, val cardNumber: String) : WalletIntent
    data object LoadMoreTransactions :  WalletIntent
    data class AddCard(val cardNumber: String, val expiryDate: String, val cardholderName: String) :  WalletIntent
    data class SetPrimaryCard(val cardId: String): WalletIntent
    data class DeleteCard(val cardId: String) : WalletIntent
}