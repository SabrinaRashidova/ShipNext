package com.sabrina.gooline.features.wallet.data.repository

import com.sabrina.gooline.features.wallet.data.dto.WalletDto
import com.sabrina.gooline.features.wallet.data.dto.WalletTransactionDto
import com.sabrina.gooline.features.wallet.domain.repository.WalletRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class WalletRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : WalletRepository {
    override suspend fun fetchWallet(): Result<WalletDto> = runCatching {
        val currentUserId = supabaseClient.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("User not authenticatod")

        supabaseClient.postgrest["wallets"]
            .select {
                filter { eq("user_id",currentUserId) }
            }
            .decodeSingle<WalletDto>()
    }

    override suspend fun fetchTransactions(
        page: Int,
        pageSize: Int,
    ): Result<List<WalletTransactionDto>> = runCatching {
        val currentUserId = supabaseClient.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("User not authenticatod")

        val fromIndex = (page - 1) * pageSize
        val toIndex = fromIndex + pageSize - 1

        supabaseClient.postgrest["wallet_transactions"]
            .select {
                filter { eq("user_id",currentUserId) }
                order("created_at", order = Order.DESCENDING)
                range(fromIndex.toLong(),toIndex.toLong())
            }
            .decodeList<WalletTransactionDto>()
    }

    override suspend fun withdrawFunds(
        amount: Double,
        cardNumber: String,
    ): Result<Unit> = runCatching{
        withContext(Dispatchers.IO) {
            val currentUserId = supabaseClient.auth.currentUserOrNull()?.id
                ?: throw IllegalStateException("User not authenticated")
            val wallet = fetchWallet().getOrThrow()
            if (wallet.balance < amount){
                throw IllegalStateException("Mablag' yetarli emas")
            }
            val updatedBalance = wallet.balance - amount

            supabaseClient.postgrest["wallets"].update(
                mapOf("balance" to updatedBalance)
            ) {
                filter { eq("id",wallet.id) }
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
    ): Result<Unit> =  runCatching{
        withContext(Dispatchers.IO){
            val currentUserId = supabaseClient.auth.currentUserOrNull()?.id
                ?: throw IllegalStateException("User not authenticated")

            val wallet = fetchWallet().getOrThrow()
            val updatedBalance = wallet.balance + amount

            supabaseClient.postgrest["wallets"].update(
                mapOf("balance" to updatedBalance)
            ){
                filter { eq("id",wallet.id) }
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
}