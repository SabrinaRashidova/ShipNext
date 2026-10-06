package com.sabrina.gooline.features.wallet.data.mapper

import com.sabrina.gooline.features.wallet.data.local.entity.BankCardEntity
import com.sabrina.gooline.features.wallet.data.remote.dto.BankCargoDto
import com.sabrina.gooline.features.wallet.domain.BankCard
import com.sabrina.gooline.features.wallet.domain.CardType

fun BankCargoDto.toEntity(): BankCardEntity {
    return BankCardEntity(
        id = cardId,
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
        cardType = when(cardType.uppercase()){
            "UZCARD" -> CardType.UZCARD
            "HUMO" -> CardType.HUMO
            "VISA" -> CardType.VISA
            "MASTERCARD" -> CardType.MASTERCARD
            else -> CardType.UNKNOWN
        },
        isPrimary = isPrimary
    )
}