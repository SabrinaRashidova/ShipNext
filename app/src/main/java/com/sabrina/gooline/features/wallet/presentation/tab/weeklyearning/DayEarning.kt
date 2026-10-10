package com.sabrina.gooline.features.wallet.presentation.tab.weeklyearning

data class DayEarning(
    val dayLabel: String,
    val amount: Double,
    val isToday: Boolean = false
)
