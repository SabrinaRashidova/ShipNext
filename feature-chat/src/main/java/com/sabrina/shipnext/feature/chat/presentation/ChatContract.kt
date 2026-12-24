package com.sabrina.shipnext.feature.chat.presentation

import com.sabrina.shipnext.feature.chat.domain.model.ChatConversation
import com.sabrina.shipnext.feature.chat.domain.model.ChatMessage
import com.sabrina.shipnext.feature.chat.domain.model.ChatReadCursor

data class ChatUiState(
    val conversation: ChatConversation? = null,
    val messages: List<ChatMessage> =  emptyList(),
    val currentUserId: String? = null,
    val messageInput: String = "",
    val isLoading: Boolean = false,
    val isSending: Boolean = false,
    val error: ChatUiError? = null,
    val imageUrls: Map<String, String> = emptyMap(),
    val failedImagePaths: Set<String> = emptySet(),
    val readCursors: List<ChatReadCursor> = emptyList()
)
enum class ChatUiError {
    LOAD_FAILED,
    SEND_FAILED,
    INVALID_IMAGE
}