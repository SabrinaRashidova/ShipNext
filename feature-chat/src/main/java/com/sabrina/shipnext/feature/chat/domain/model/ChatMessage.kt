package com.sabrina.shipnext.feature.chat.domain.model

data class ChatMessage(
    val id: String,
    val conversationId: String,
    val senderId: String,
    val body: String?,
    val attachmentPath: String?,
    val createdAt: String,
    val isDeleted: Boolean = false
)
