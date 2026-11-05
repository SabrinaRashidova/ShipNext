package com.sabrina.gooline.features.wallet.presentation.tab.weeklyearning

data class DayEarning(
    val weekdayNumber: Int,
    val amount: Long,
    val isToday: Boolean = false
)
