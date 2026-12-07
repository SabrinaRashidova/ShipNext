package com.sabrina.gooline.feature.chat.presentation

import com.sabrina.gooline.feature.chat.domain.model.ChatConversation
import com.sabrina.gooline.feature.chat.domain.model.ChatMessage

data class ChatUiState(
    val conversation: ChatConversation? = null,
    val messages: List<ChatMessage> =  emptyList(),
    val currentUserId: String? = null,
    val messageInput: String = "",
    val isLoading: Boolean = false,
    val isSending: Boolean = false,
    val error: ChatUiError? = null
)
enum class ChatUiError {
    LOAD_FAILED,
    SEND_FAILED,
    INVALID_IMAGE
}