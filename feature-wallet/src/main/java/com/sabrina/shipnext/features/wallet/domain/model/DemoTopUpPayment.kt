package com.sabrina.shipnext.features.wallet.domain.model

data class DemoTopUpPayment(
    val id: String,
    val reference: String,
    val amount: Long,
    val provider: String
)

enum class DemoTopUpOutcome {
    APPROVE,
    DECLINE,
    CANCEL
}