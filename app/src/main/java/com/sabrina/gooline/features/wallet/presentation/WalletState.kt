package com.sabrina.gooline.features.wallet.presentation

import com.sabrina.gooline.features.wallet.domain.model.BankCard
import com.sabrina.gooline.features.wallet.domain.model.TransactionInfo
import com.sabrina.gooline.features.wallet.presentation.tab.weeklyearning.DayEarning

data class WalletState(
    val balance: Double = 0.0,
    val currency: String = "UZS",
    val weeklyGrowthPercentage: Int = 0,
    val selectionTab: WalletTab = WalletTab.MAIN,
    val transactions: List<TransactionInfo> =  emptyList(),
    val cards: List<BankCard> = emptyList(),
    val isLoading: Boolean = false,
    val isWithdrawLoading: Boolean = false,
    val isLoadingMoreTransactions: Boolean = false,
    val isEndReached: Boolean = false,
    val error: String? = null,
    val weeklyEarnings: List<DayEarning> = emptyList()
)
