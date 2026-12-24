package com.sabrina.shipnext.features.wallet.data.dto

import com.sabrina.shipnext.features.wallet.domain.model.DemoTopUpPayment
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DemoTopUpPaymentDto(
    @SerialName("payment_id") val paymentId: String,
    @SerialName("demo_reference") val demoReference: String,
    @SerialName("amount") val amount: Long,
    @SerialName("provider") val provider: String
){

    fun toDomain() = DemoTopUpPayment(
        id = paymentId,
        reference = demoReference,
        amount = amount,
        provider = provider
    )
}
