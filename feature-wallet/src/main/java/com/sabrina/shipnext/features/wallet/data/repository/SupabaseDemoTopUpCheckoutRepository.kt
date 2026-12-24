package com.sabrina.shipnext.features.wallet.data.repository

import com.sabrina.shipnext.features.wallet.data.dto.DemoTopUpPaymentDto
import com.sabrina.shipnext.features.wallet.domain.model.DemoTopUpOutcome
import com.sabrina.shipnext.features.wallet.domain.model.DemoTopUpPayment
import com.sabrina.shipnext.features.wallet.domain.repository.TopUpCheckoutRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject

class SupabaseDemoTopUpCheckoutRepository @Inject constructor(
    private val supabaseClient: SupabaseClient
) : TopUpCheckoutRepository {
    override suspend fun createDemoPayment(
        amount: Long,
        provider: String,
    ): Result<DemoTopUpPayment> = runCatching {
        checkSignedIn()

        val response = supabaseClient.postgrest.rpc(
            "create_demo_topup",
            buildJsonObject {
                put("p_amount", amount)
                put("p_provider", provider)
            }
        )

        response.decodeList<DemoTopUpPaymentDto>()
            .single()
            .toDomain()
    }

    override suspend fun resoveDemoPayment(
        paymentId: String,
        outcome: DemoTopUpOutcome,
    ): Result<String> = runCatching {
        checkSignedIn()

        supabaseClient.postgrest.rpc(
            "resolve_demo_topup",
            buildJsonObject {
                put("p_payment_id", paymentId)
                put("p_outcome", outcome.name)
            }
        )

        when (outcome) {
            DemoTopUpOutcome.APPROVE -> "COMPLETED"
            DemoTopUpOutcome.DECLINE -> "DECLINED"
            DemoTopUpOutcome.CANCEL -> "CANCELLED"
        }
    }

    private fun checkSignedIn(){
        check(supabaseClient.auth.currentUserOrNull() != null) {
            "Please sign in before making a demo top-up."
        }
    }
}