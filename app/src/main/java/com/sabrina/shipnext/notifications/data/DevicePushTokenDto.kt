package com.sabrina.shipnext.notifications.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DevicePushTokenDto(
    @SerialName("installation_id") val installationId: String,
    @SerialName("user_id") val userId: String
)
