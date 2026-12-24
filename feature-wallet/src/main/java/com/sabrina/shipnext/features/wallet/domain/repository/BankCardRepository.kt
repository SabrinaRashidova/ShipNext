package com.sabrina.shipnext.features.wallet.domain.repository

import com.sabrina.shipnext.features.wallet.domain.model.BankCard
import kotlinx.coroutines.flow.Flow

interface BankCardRepository {
    fun observeCards(): Flow<List<BankCard>>
    suspend fun syncCards(): Result<Unit>
    suspend fun addCard(cardNumber: String, expiryDate: String, cardholderName: String): Result<Unit>
    suspend fun deleteCard(cardId: String): Result<Unit>
    suspend fun setPrimaryCard(cardId: String): Result<Unit>
}
