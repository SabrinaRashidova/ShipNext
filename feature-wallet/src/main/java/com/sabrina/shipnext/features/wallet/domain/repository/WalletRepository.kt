package com.sabrina.shipnext.features.wallet.domain.repository

import com.sabrina.shipnext.features.wallet.domain.model.TransactionInfo
import com.sabrina.shipnext.features.wallet.domain.model.WalletAccount
import com.sabrina.shipnext.features.wallet.domain.model.WeeklyWalletCredit


interface WalletRepository {
    suspend fun fetchWallet(): Result<WalletAccount>
    suspend fun fetchTransactions(page: Int, pageSize: Int = 20): Result<List<TransactionInfo>>
    suspend fun withdrawFunds(amount: Long, cardId: String): Result<Unit>
    suspend fun fetchWeeklyWalletCredits(): Result<List<WeeklyWalletCredit>>
}
