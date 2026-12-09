package com.sabrina.gooline.notifications.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DevicePushTokenDto(
    val token: String,
    @SerialName("user_id") val userId: String
)
