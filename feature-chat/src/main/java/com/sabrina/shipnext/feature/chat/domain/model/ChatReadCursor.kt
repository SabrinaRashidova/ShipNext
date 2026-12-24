package com.sabrina.shipnext.feature.chat.domain.model

data class ChatReadCursor(
    val conversationId: String,
    val userId: String,
    val lastReadAt: String
)
