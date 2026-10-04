package com.sabrina.gooline.features.wallet.presentation.components.weeklyearning

data class DayEarning(
    val dayLabel: String,
    val amount: Double,
    val isToday: Boolean = false
)
