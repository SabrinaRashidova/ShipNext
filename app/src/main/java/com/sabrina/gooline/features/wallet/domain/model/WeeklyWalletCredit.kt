package com.sabrina.gooline.features.wallet.domain.model

data class WeeklyWalletCredit(
    val dayOffset: Int,
    val weekdayNumber: Int,
    val amount: Double,
    val isToday: Boolean
)
