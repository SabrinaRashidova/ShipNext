package com.sabrina.gooline.features.wallet.domain.model

import com.sabrina.gooline.features.wallet.domain.enum.CardType

data class BankCard(
    val id: String,
    val panMasked: String,
    val cardholderName: String? = null,
    val expiryDate: String,
    val cardType: CardType = CardType.UZCARD,
    val isPrimary: Boolean = false
)