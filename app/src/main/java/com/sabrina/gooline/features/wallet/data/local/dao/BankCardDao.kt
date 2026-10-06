package com.sabrina.gooline.features.wallet.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.sabrina.gooline.features.wallet.data.local.entity.BankCardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BankCardDao {

    @Query("SELECT * FROM bank_cards ORDER BY isPrimary DESC")
    fun getCardsStream(): Flow<List<BankCardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: BankCardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCards(cards: List<BankCardEntity>)

    @Query("DELETE FROM bank_cards where id = :cardId")
    suspend fun deleteCardById(cardId: String)

    @Query("DELETE FROM bank_cards")
    suspend fun clearAll()

    @Transaction
    suspend fun setPrimaryCard(primaryCardId: String){
        resetAllPrimaryFlags()
        markAsPrimary(primaryCardId)
    }

    @Query("UPDATE bank_cards SET isPrimary = 0")
    suspend fun resetAllPrimaryFlags()

    @Query("UPDATE bank_cards SET isPrimary = 1 WHERE id = :cardId")
    suspend fun markAsPrimary(cardId: String)
}