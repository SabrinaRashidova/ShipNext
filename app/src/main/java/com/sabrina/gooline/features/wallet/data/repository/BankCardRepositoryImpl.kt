package com.sabrina.gooline.features.wallet.data.repository

import com.sabrina.gooline.features.wallet.data.dto.BankCardDto
import com.sabrina.gooline.features.wallet.data.local.dao.BankCardDao
import com.sabrina.gooline.features.wallet.data.mapper.toDomain
import com.sabrina.gooline.features.wallet.data.mapper.toEntity
import com.sabrina.gooline.features.wallet.domain.model.BankCard
import com.sabrina.gooline.features.wallet.domain.repository.BankCardRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.UUID
import javax.inject.Inject

class BankCardRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
    private val bankCardDao: BankCardDao
) : BankCardRepository {

    override fun observeCards(): Flow<List<BankCard>> {
        val userId = supabaseClient.auth.currentUserOrNull()?.id.orEmpty()
        //  scopes the local cache stream to the signed-in account.
        return bankCardDao.getCardsStream(userId).map { rows -> rows.map { it.toDomain() } }
    }

    override suspend fun syncCards(): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            val userId = requireUserId()
            val remote = supabaseClient.postgrest["bank_cards"].select {
                filter { eq("user_id", userId) }
            }.decodeList<BankCardDto>()
            val entities = remote.map { it.toEntity(userId) }
            //  replaces this user's cache atomically, avoiding a blank cache on insert failure.
            bankCardDao.replaceForUser(userId, entities)
        }
    }

    override suspend fun addCard(cardNumber: String, expiryDate: String, cardholderName: String): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            val cleanPan = cardNumber.filter(Char::isDigit)
            require(cleanPan.length in 13..19) { "Invalid card number" }
            val cardType = when {
                cleanPan.startsWith("8600") -> "UZCARD"
                cleanPan.startsWith("9860") -> "HUMO"
                cleanPan.startsWith("4") -> "VISA"
                cleanPan.startsWith("5") -> "MASTERCARD"
                else -> "UNKNOWN"
            }
            val maskedPan = "${cleanPan.take(4)} **** **** ${cleanPan.takeLast(4)}"
            val cardId = UUID.randomUUID().toString()
            val safeName = cardholderName.ifBlank { "CARD HOLDER" }
            //  atomically assigns first-card primary status on the backend, scoped to auth.uid().
            supabaseClient.postgrest.rpc(
                "add_bank_card_atomic",
                buildJsonObject {
                    put("p_card_id", cardId)
                    put("p_masked_pan", maskedPan)
                    put("p_cardholder_name", safeName)
                    put("p_expiry_date", expiryDate)
                    put("p_card_type", cardType)
                }
            )
            //  refreshes the local copy from the server because it owns primary-card selection.
            syncCards().getOrThrow()
        }
    }

    override suspend fun deleteCard(cardId: String): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            val userId = requireUserId()
            //  deletes and promote a replacement primary card atomically on the server.
            supabaseClient.postgrest.rpc(
                "delete_bank_card_atomic",
                buildJsonObject { put("p_card_id", cardId) }
            )
            bankCardDao.deleteAndPromoteReplacement(cardId, userId)
        }
    }

    override suspend fun setPrimaryCard(cardId: String): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            val userId = requireUserId()
            supabaseClient.postgrest.rpc(
                "set_primary_bank_card_atomic",
                buildJsonObject { put("p_card_id", cardId) }
            )
            bankCardDao.setPrimaryCard(cardId, userId)
        }
    }

    private fun requireUserId(): String = supabaseClient.auth.currentUserOrNull()?.id
        ?: throw IllegalStateException("User not authenticated")
}
