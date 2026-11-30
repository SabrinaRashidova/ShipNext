package com.sabrina.gooline.feature.chat.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatConversationDto(
    val id: String,
    @SerialName("cargo_id") val cargoId: String,
    @SerialName("client_id") val clientId: String,
    @SerialName("driver_id") val driverId: String,
    @SerialName("created_at") val createdAt: String

)

@Serializable
data class ChatMessageDto(
    val id: String,
    @SerialName("conversation_id") val conversationId: String,
    @SerialName("sender_id") val senderId: String,
    val body: String,
    @SerialName("created_at") val createdAt: String
)

@Serializable
data class CreateChatConversationDto(
    @SerialName("cargo_id") val cargoId: String,
    @SerialName("client_id") val clientId: String,
    @SerialName("driver_id") val driverId: String
)