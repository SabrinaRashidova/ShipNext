package com.sabrina.shipnext.feature.chat.data.dto

import com.sabrina.shipnext.feature.chat.domain.model.ChatConversation
import com.sabrina.shipnext.feature.chat.domain.model.ChatMessage
import com.sabrina.shipnext.feature.chat.domain.model.ChatReadCursor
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
    val body: String?,
    @SerialName("attachment_path") val attachmentPath: String? = null,
    @SerialName("created_at") val createdAt: String,
    @SerialName("is_deleted")
    val isDeleted: Boolean = false
)

@Serializable
data class CreateChatConversationDto(
    @SerialName("cargo_id") val cargoId: String,
    @SerialName("client_id") val clientId: String,
    @SerialName("driver_id") val driverId: String
)

@Serializable
data class CargoChatParticipantsDto(
    @SerialName("client_id") val clientId: String? = null,
    @SerialName("accepted_by") val driverId: String? = null
)

@Serializable
data class CreateChatMessageDto(
    @SerialName("conversation_id") val conversationId: String,
    @SerialName("sender_id") val senderId: String,
    val body: String? = null,
    @SerialName("attachment_path") val attachmentPath: String? = null,
)

@Serializable
data class ChatParticipantsDto(
    val name: String? = null,
    val phone: String? = null
)

@Serializable
data class ChatReadCursorDto(
    @SerialName("conversation_id") val conversationId: String,
    @SerialName("user_id") val userId: String,
    @SerialName("last_read_at") val lastReadAt: String
)

@Serializable
data class ChatMessageIdDto(
    val id: String
)

fun ChatConversationDto.toDomain() = ChatConversation(
    id = id,
    cargoId = cargoId,
    clientId = clientId,
    driverId = driverId,
    createdAt = createdAt
)

fun ChatMessageDto.toDomain() = ChatMessage(
    id = id,
    conversationId = conversationId,
    senderId = senderId,
    body = body,
    attachmentPath = attachmentPath,
    createdAt = createdAt,
    isDeleted = isDeleted
)

fun ChatReadCursorDto.toDomain() = ChatReadCursor(
    conversationId = conversationId,
    userId = userId,
    lastReadAt = lastReadAt
)
