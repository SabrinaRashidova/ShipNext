package com.sabrina.shipnext.features.wallet.domain.model

data class BankCard(
    val id: String,
    val panMasked: String,
    val cardholderName: String? = null,
    val expiryDate: String,
    val cardType: CardType = CardType.UZCARD,
    val isPrimary: Boolean = false
)

enum class CardType(val displayName: String) {
    UZCARD("UzCard"),
    HUMO("Humo"),
    VISA("Visa"),
    MASTERCARD("Mastercard"),
    UNKNOWN("Karta"),
}