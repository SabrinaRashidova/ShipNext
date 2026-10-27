package com.sabrina.gooline.features.wallet.presentation.tab.weeklyearning

data class DayEarning(
    val weekdayNumber: Int,
    val amount: Double,
    val isToday: Boolean = false
)
