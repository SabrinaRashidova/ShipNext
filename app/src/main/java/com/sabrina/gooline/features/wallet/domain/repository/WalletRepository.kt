package com.sabrina.gooline.features.wallet.domain.repository

import com.sabrina.gooline.features.wallet.data.dto.WalletDto
import com.sabrina.gooline.features.wallet.data.dto.WalletTransactionDto
import com.sabrina.gooline.features.wallet.domain.model.BankCard
import kotlinx.coroutines.flow.Flow

interface WalletRepository {
    suspend fun fetchWallet(): Result<WalletDto>
    suspend fun fetchTransactions(page: Int, pageSize: Int = 20): Result<List<WalletTransactionDto>>
    suspend fun withdrawFunds(amount: Double,cardNumber: String): Result<Unit>
    suspend fun topUpBalance(amount: Long,provider: String): Result<Unit>

    fun getCardsStream(): Flow<List<BankCard>>

    suspend fun syncCards(): Result<Unit>
    suspend fun addCard(cardNumber: String, expiryDate: String,cardholderName: String): Result<Unit>
    suspend fun deleteCard(cardId: String): Result<Unit>
    suspend fun setPrimaryCard(cardId: String): Result<Unit>
}