package com.sabrina.gooline.features.wallet.data.repository

import com.sabrina.gooline.features.wallet.data.dto.WalletDto
import com.sabrina.gooline.features.wallet.data.dto.WalletTransactionDto
import com.sabrina.gooline.features.wallet.data.dto.WeeklyWalletCreditDto
import com.sabrina.gooline.features.wallet.data.mapper.toDomain
import com.sabrina.gooline.features.wallet.domain.model.TransactionInfo
import com.sabrina.gooline.features.wallet.domain.model.WalletAccount
import com.sabrina.gooline.features.wallet.domain.model.WeeklyWalletCredit
import com.sabrina.gooline.features.wallet.domain.repository.WalletRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject

class WalletRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : WalletRepository {

    override suspend fun fetchWallet(): Result<WalletAccount> = runCatching {
        val userId = supabaseClient.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("User not authenticated")
        supabaseClient.postgrest["wallets"]
            .select { filter { eq("user_id", userId) } }
            .decodeSingle<WalletDto>()
            .toDomain()
    }

    override suspend fun fetchTransactions(
        page: Int,
        pageSize: Int
    ): Result<List<TransactionInfo>> = runCatching {
        require(page > 0 && pageSize > 0) { "Page and page size must be positive" }
        val userId = supabaseClient.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("User not authenticated")
        val fromIndex = (page - 1) * pageSize
        val toIndex = fromIndex + pageSize - 1
        supabaseClient.postgrest["wallet_transactions"]
            .select {
                filter { eq("user_id", userId) }
                order("created_at", order = Order.DESCENDING)
                range(fromIndex.toLong(), toIndex.toLong())
            }
            .decodeList<WalletTransactionDto>()
            .map { it.toDomain() }
    }

    override suspend fun withdrawFunds(amount: Double, cardId: String): Result<Unit> = runCatching {
        require(amount > 0) { "Withdrawal amount must be positive" }
        withContext(Dispatchers.IO) {
            supabaseClient.auth.currentUserOrNull()?.id
                ?: throw IllegalStateException("User not authenticated")
            //  the migration performs balance check, debit and ledger insert atomically.
            supabaseClient.postgrest.rpc(
                "wallet_withdraw_atomic",
                buildJsonObject {
                    put("p_amount", amount)
                    put("p_card_id", cardId)
                }
            )
        }
    }

    override suspend fun fetchWeeklyWalletCredits(): Result<List<WeeklyWalletCredit>> = runCatching {
        supabaseClient.auth.currentUserOrNull() ?: throw IllegalStateException("User not authenticated")
        supabaseClient.postgrest
            .rpc("get_weekly_wallet_credits")
            .decodeList<WeeklyWalletCreditDto>()
            .map { it.toDomain() }
    }
}
