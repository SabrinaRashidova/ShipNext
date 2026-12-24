package com.sabrina.shipnext.feature.chat.chat_list.presentation

import com.sabrina.shipnext.feature.chat.domain.model.ChatInboxItem

data class ChatListUiState(
    val conversations: List<ChatInboxItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)