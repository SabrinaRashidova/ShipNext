package com.sabrina.shipnext.features.wallet.domain.model

data class WeeklyWalletCredit(
    val dayOffset: Int,
    val weekdayNumber: Int,
    val amount: Long,
    val isToday: Boolean
)
