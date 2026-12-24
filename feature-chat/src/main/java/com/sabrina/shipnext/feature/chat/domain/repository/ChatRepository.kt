package com.sabrina.shipnext.feature.chat.domain.repository

import com.sabrina.shipnext.feature.chat.domain.model.ChatConversation
import com.sabrina.shipnext.feature.chat.domain.model.ChatInboxItem
import com.sabrina.shipnext.feature.chat.domain.model.ChatMessage
import com.sabrina.shipnext.feature.chat.domain.model.ChatReadCursor
import kotlinx.coroutines.flow.Flow

interface ChatRepository {


    fun observeMessages(
        conversationId: String
    ): Flow<List<ChatMessage>>

    fun observeReadCursors(conversationId: String): Flow<List<ChatReadCursor>>

    suspend fun getCurrentUserId(): String?

    suspend fun getOrCreateConversation(
        cargoId: String
    ): Result<ChatConversation>

    suspend fun sendMessage(
        conversationId: String,
        body: String
    ): Result<Unit>

    suspend fun sendImage(
        conversationId: String,
        imageBytes: ByteArray,
        mimeType: String,
        caption: String? = null
    ): Result<Unit>

    suspend fun getAttachmentUrl(path: String) : Result<String>

    suspend fun getMessages(conversationId: String) : Result<List<ChatMessage>>

    suspend fun editMessages(messageId: String,newBody: String) : Result<Unit>

    suspend fun deleteMessage(messageId: String,attachmentPath: String?) : Result<Unit>

    suspend fun markConversationRead(
        conversationId: String,
        lastReadAt: String
    ): Result<Unit>

    suspend fun getMyConversations(): Result<List<ChatInboxItem>>


}