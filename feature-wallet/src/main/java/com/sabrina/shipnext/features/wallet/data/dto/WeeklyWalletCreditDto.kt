package com.sabrina.shipnext.features.wallet.data.dto

import com.sabrina.shipnext.features.wallet.domain.model.WeeklyWalletCredit
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeeklyWalletCreditDto(
    @SerialName("day_offset") val dayOffset: Int,
    @SerialName("weekday_number") val weekdayNumber: Int,
    @SerialName("amount") val amount: Long,
    @SerialName("is_today") val isToday: Boolean
){
    fun toDomain() = WeeklyWalletCredit(
        dayOffset = dayOffset,
        weekdayNumber = weekdayNumber,
        amount = amount,
        isToday = isToday
    )
}


