package com.sabrina.gooline.feature.chat.chat_list.presentation

import com.sabrina.gooline.feature.chat.domain.model.ChatConversation

data class ChatListUiState(
    val conversations: List<ChatConversation> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)