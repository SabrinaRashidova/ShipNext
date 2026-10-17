package com.sabrina.gooline.features.wallet.data.dto

import com.sabrina.gooline.features.wallet.domain.model.WeeklyWalletCredit
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeeklyWalletCreditDto(
    @SerialName("day_offset") val dayOffset: Int,
    @SerialName("weekday_number") val weekdayNumber: Int,
    @SerialName("amount") val amount: Double,
    @SerialName("is_today") val isToday: Boolean
){
    fun toDomain() = WeeklyWalletCredit(
        dayOffset = dayOffset,
        weekdayNumber = weekdayNumber,
        amount = amount,
        isToday = isToday
    )
}


