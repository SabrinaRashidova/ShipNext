package com.sabrina.shipnext.feature.chat.domain.model

data class ChatInboxItem(
    val conversation: ChatConversation,
    val unreadCount: Int = 0
)
