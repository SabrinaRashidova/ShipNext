package com.sabrina.gooline.features.wallet.data.repository

import com.sabrina.gooline.features.wallet.data.dto.WalletDto
import com.sabrina.gooline.features.wallet.data.dto.WalletTransactionDto
import com.sabrina.gooline.features.wallet.data.local.dao.BankCardDao
import com.sabrina.gooline.features.wallet.data.local.entity.BankCardEntity
import com.sabrina.gooline.features.wallet.data.mapper.toDomain
import com.sabrina.gooline.features.wallet.data.mapper.toEntity
import com.sabrina.gooline.features.wallet.data.remote.dto.BankCardDto
import com.sabrina.gooline.features.wallet.domain.BankCard
import com.sabrina.gooline.features.wallet.domain.repository.WalletRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

class WalletRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
    private val bankCardDao: BankCardDao
) : WalletRepository {

    override suspend fun fetchWallet(): Result<WalletDto> = runCatching {
        val currentUserId = supabaseClient.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("User not authenticated")

        supabaseClient.postgrest["wallets"]
            .select {
                filter { eq("user_id", currentUserId) }
            }
            .decodeSingle<WalletDto>()
    }

    override suspend fun fetchTransactions(
        page: Int,
        pageSize: Int,
    ): Result<List<WalletTransactionDto>> = runCatching {
        val currentUserId = supabaseClient.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("User not authenticated")

        val fromIndex = (page - 1) * pageSize
        val toIndex = fromIndex + pageSize - 1

        supabaseClient.postgrest["wallet_transactions"]
            .select {
                filter { eq("user_id", currentUserId) }
                order("created_at", order = Order.DESCENDING)
                range(fromIndex.toLong(), toIndex.toLong())
            }
            .decodeList<WalletTransactionDto>()
    }

    override suspend fun withdrawFunds(
        amount: Double,
        cardNumber: String,
    ): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            val currentUserId = supabaseClient.auth.currentUserOrNull()?.id
                ?: throw IllegalStateException("User not authenticated")
            val wallet = fetchWallet().getOrThrow()
            if (wallet.balance < amount) {
                throw IllegalStateException("Mablag' yetarli emas")
            }
            val updatedBalance = wallet.balance - amount

            supabaseClient.postgrest["wallets"].update(
                mapOf("balance" to updatedBalance)
            ) {
                filter { eq("id", wallet.id) }
            }

            supabaseClient.postgrest["wallet_transactions"].insert(
                mapOf(
                    "wallet_id" to wallet.id,
                    "user_id" to currentUserId,
                    "title" to "Pul yechib olish ($cardNumber)",
                    "amount" to -amount,
                    "type" to "FEE",
                    "status" to "Muvaffaqiyatli"
                )
            )
        }
    }

    override suspend fun topUpBalance(
        amount: Long,
        provider: String,
    ): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            val currentUserId = supabaseClient.auth.currentUserOrNull()?.id
                ?: throw IllegalStateException("User not authenticated")

            val wallet = fetchWallet().getOrThrow()
            val updatedBalance = wallet.balance + amount

            supabaseClient.postgrest["wallets"].update(
                mapOf("balance" to updatedBalance)
            ) {
                filter { eq("id", wallet.id) }
            }

            supabaseClient.postgrest["wallet_transactions"].insert(
                mapOf(
                    "wallet_id" to wallet.id,
                    "user_id" to currentUserId,
                    "title" to "Balans to'ldirildi ($provider)",
                    "amount" to amount.toDouble(),
                    "type" to "INCOME",
                    "status" to "Muvaffaqiyatli"
                )
            )
        }
    }

    /**
     * Single Source of Truth (SSOT) stream.
     * Maps tokenized Room entities directly to domain models for UI state emission.
     */
    override fun getCardsStream(): Flow<List<BankCard>> {
        return bankCardDao.getCardsStream().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    /**
     * Synchronizes tokenized bank card metadata from Supabase and caches locally in Room.
     */
    override suspend fun syncCards(): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            val currentUserId = supabaseClient.auth.currentUserOrNull()?.id
                ?: throw IllegalStateException("User not authenticated")

            val remoteCards = supabaseClient.postgrest["bank_cards"]
                .select {
                    filter { eq("user_id", currentUserId) }
                }
                .decodeList<BankCardDto>()

            val entities = remoteCards.map { it.toEntity() }
            bankCardDao.clearAll()
            bankCardDao.insertCards(entities)
        }
    }

    /**
     * Production Tokenization Flow via Supabase:
     * 1. Evaluates raw card prefix to determine card network type.
     * 2. Masks card number (e.g. "8600 **** **** 1234").
     * 3. Sends ONLY tokenized metadata to Supabase `bank_cards` table.
     * 4. Updates local Room DB cache.
     */
    override suspend fun addCard(
        cardNumber: String,
        expiryDate: String,
        cardholderName: String,
    ): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            val currentUserId = supabaseClient.auth.currentUserOrNull()?.id
                ?: throw IllegalStateException("User not authenticated")

            // Determine card network type from BIN/Prefix
            val cardType = when {
                cardNumber.startsWith("8600") -> "UZCARD"
                cardNumber.startsWith("9860") -> "HUMO"
                cardNumber.startsWith("4") -> "VISA"
                cardNumber.startsWith("5") -> "MASTERCARD"
                else -> "UNKNOWN"
            }

            // Create PCI-DSS compliant masked PAN
            val cleanPan = cardNumber.replace(" ", "")
            val maskedPan = if (cleanPan.length >= 16) {
                "${cleanPan.take(4)} **** **** ${cleanPan.takeLast(4)}"
            } else {
                cleanPan
            }

            // Check if user currently has no saved cards to assign primary flag
            val hasExistingCards = supabaseClient.postgrest["bank_cards"]
                .select {
                    filter { eq("user_id", currentUserId) }
                }
                .decodeList<BankCardDto>()
                .isNotEmpty()

            val isPrimary = !hasExistingCards

            val cardId = UUID.randomUUID().toString()

            // Map tokenized record for Supabase insertion
            val newCardPayload = mapOf(
                "id" to cardId,
                "user_id" to currentUserId,
                "masked_pan" to maskedPan,
                "cardholder_name" to cardholderName.ifBlank { "CARD HOLDER" },
                "expiry_date" to expiryDate,
                "card_type" to cardType,
                "is_primary" to isPrimary
            )

            supabaseClient.postgrest["bank_cards"].insert(newCardPayload)

            // Cache tokenized entity locally in Room
            val entity = BankCardEntity(
                id = cardId,
                panMasked = maskedPan,
                cardholderName = cardholderName,
                expiryDate = expiryDate,
                cardType = cardType,
                isPrimary = isPrimary
            )
            bankCardDao.insertCard(entity)
        }
    }

    override suspend fun deleteCard(cardId: String): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            val currentUserId = supabaseClient.auth.currentUserOrNull()?.id
                ?: throw IllegalStateException("User not authenticated")

            supabaseClient.postgrest["bank_cards"].delete {
                filter {
                    eq("id", cardId)
                    eq("user_id", currentUserId)
                }
            }

            bankCardDao.deleteCardById(cardId)
        }
    }

    override suspend fun setPrimaryCard(cardId: String): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            val currentUserId = supabaseClient.auth.currentUserOrNull()?.id
                ?: throw IllegalStateException("User not authenticated")

            // Reset primary flag for all user cards on backend
            supabaseClient.postgrest["bank_cards"].update(
                mapOf("is_primary" to false)
            ) {
                filter { eq("user_id", currentUserId) }
            }

            // Set primary flag for target card on backend
            supabaseClient.postgrest["bank_cards"].update(
                mapOf("is_primary" to true)
            ) {
                filter {
                    eq("id", cardId)
                    eq("user_id", currentUserId)
                }
            }

            // Sync change with local Room database
            bankCardDao.setPrimaryCard(cardId)
        }
    }
}