package com.sabrina.shipnext.features.wallet.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.sabrina.shipnext.features.wallet.data.local.entity.BankCardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BankCardDao {

    @Query("SELECT * FROM bank_cards WHERE userId = :userId ORDER BY isPrimary DESC")
    fun getCardsStream(userId: String): Flow<List<BankCardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCards(cards: List<BankCardEntity>)

    @Query("DELETE FROM bank_cards WHERE id = :cardId AND userId = :userId")
    suspend fun deleteCardById(cardId: String, userId: String)

    @Query("SELECT * FROM bank_cards WHERE id = :cardId AND userId = :userId LIMIT 1")
    suspend fun getCardById(cardId: String, userId: String): BankCardEntity?

    @Query("SELECT * FROM bank_cards WHERE userId = :userId AND id != :deletedCardId ORDER BY id LIMIT 1")
    suspend fun getReplacementCard(deletedCardId: String, userId: String): BankCardEntity?

    @Query("DELETE FROM bank_cards WHERE userId = :userId")
    suspend fun clearForUser(userId: String)

    @Transaction
    suspend fun replaceForUser(userId: String, cards: List<BankCardEntity>) {
        clearForUser(userId)
        if (cards.isNotEmpty()) insertCards(cards)
    }

    @Transaction
    suspend fun deleteAndPromoteReplacement(cardId: String, userId: String) {
        val wasPrimary = getCardById(cardId, userId)?.isPrimary == true
        deleteCardById(cardId, userId)
        if (wasPrimary) {
            getReplacementCard(cardId, userId)?.let { markAsPrimary(it.id, userId) }
        }
    }

    @Transaction
    suspend fun setPrimaryCard(primaryCardId: String, userId: String){
        resetAllPrimaryFlags(userId)
        markAsPrimary(primaryCardId, userId)
    }

    @Query("UPDATE bank_cards SET isPrimary = 0 WHERE userId = :userId")
    suspend fun resetAllPrimaryFlags(userId: String)

    @Query("UPDATE bank_cards SET isPrimary = 1 WHERE id = :cardId AND userId = :userId")
    suspend fun markAsPrimary(cardId: String, userId: String)
}
