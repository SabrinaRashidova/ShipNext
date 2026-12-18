package com.sabrina.gooline.feature.chat.chat_list.presentation

import com.sabrina.gooline.feature.chat.domain.model.ChatInboxItem

data class ChatListUiState(
    val conversations: List<ChatInboxItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)