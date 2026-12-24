package com.sabrina.shipnext.features.wallet.presentation

sealed interface WalletIntent {
    data object LoadWalletData :  WalletIntent
    data object RefreshWalletData : WalletIntent
    data class SelectedTab(val tab: WalletTab) : WalletIntent
    data class Withdraw(val amount: Long, val cardId: String) : WalletIntent
    data object LoadMoreTransactions :  WalletIntent
    data class SetPrimaryCard(val cardId: String): WalletIntent
    data class DeleteCard(val cardId: String) : WalletIntent
}
