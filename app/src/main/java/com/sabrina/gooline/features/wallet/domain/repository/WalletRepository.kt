package com.sabrina.gooline.features.wallet.domain.repository

import com.sabrina.gooline.features.wallet.data.dto.WalletDto
import com.sabrina.gooline.features.wallet.data.dto.WalletTransactionDto

interface WalletRepository {
    suspend fun fetchWallet(): Result<WalletDto>
    suspend fun fetchTransactions(page: Int, pageSize: Int = 20): Result<List<WalletTransactionDto>>
    suspend fun withdrawFunds(amount: Double,cardNumber: String): Result<Unit>
    suspend fun topUpBalance(amount: Long,provider: String): Result<Unit>
}