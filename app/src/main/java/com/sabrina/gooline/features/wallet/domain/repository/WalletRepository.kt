package com.sabrina.gooline.features.wallet.domain.repository

import com.sabrina.gooline.features.wallet.domain.model.TransactionInfo
import com.sabrina.gooline.features.wallet.domain.model.WalletAccount
import com.sabrina.gooline.features.wallet.domain.model.WeeklyWalletCredit

interface WalletRepository {
    //  expose domain models here so presentation and domain no longer depend on API DTOs.
    suspend fun fetchWallet(): Result<WalletAccount>
    suspend fun fetchTransactions(page: Int, pageSize: Int = 20): Result<List<TransactionInfo>>
    suspend fun withdrawFunds(amount: Double, cardId: String): Result<Unit>
    suspend fun fetchWeeklyWalletCredits(): Result<List<WeeklyWalletCredit>>
}
