package com.sabrina.shipnext.features.wallet.data.mapper

import com.sabrina.shipnext.features.wallet.data.dto.BankCardDto
import com.sabrina.shipnext.features.wallet.data.local.entity.BankCardEntity
import com.sabrina.shipnext.features.wallet.domain.model.BankCard
import com.sabrina.shipnext.features.wallet.domain.model.CardType

fun BankCardDto.toEntity(userId: String): BankCardEntity {
    return BankCardEntity(
        id = cardId,
        userId = userId,
        panMasked = maskedPan,
        cardholderName = cardholderName,
        expiryDate = expiryDate,
        cardType = cardType,
        isPrimary = isPrimary
    )
}

fun BankCardEntity.toDomain(): BankCard {
    return BankCard(
        id = id,
        panMasked = panMasked,
        cardholderName = cardholderName,
        expiryDate = expiryDate,
        cardType = when (cardType.uppercase()) {
            "UZCARD" -> CardType.UZCARD
            "HUMO" -> CardType.HUMO
            "VISA" -> CardType.VISA
            "MASTERCARD" -> CardType.MASTERCARD
            else -> CardType.UNKNOWN
        },
        isPrimary = isPrimary
    )
}
