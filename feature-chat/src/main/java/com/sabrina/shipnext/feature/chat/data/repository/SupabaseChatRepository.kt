package com.sabrina.shipnext.feature.chat.data.repository

import android.util.Log
import com.sabrina.shipnext.feature.chat.data.dto.CargoChatParticipantsDto
import com.sabrina.shipnext.feature.chat.data.dto.ChatConversationDto
import com.sabrina.shipnext.feature.chat.data.dto.ChatMessageDto
import com.sabrina.shipnext.feature.chat.data.dto.ChatMessageIdDto
import com.sabrina.shipnext.feature.chat.data.dto.ChatParticipantsDto
import com.sabrina.shipnext.feature.chat.data.dto.ChatReadCursorDto
import com.sabrina.shipnext.feature.chat.data.dto.CreateChatConversationDto
import com.sabrina.shipnext.feature.chat.data.dto.CreateChatMessageDto
import com.sabrina.shipnext.feature.chat.data.dto.toDomain
import com.sabrina.shipnext.feature.chat.domain.model.ChatConversation
import com.sabrina.shipnext.feature.chat.domain.model.ChatInboxItem
import com.sabrina.shipnext.feature.chat.domain.model.ChatMessage
import com.sabrina.shipnext.feature.chat.domain.model.ChatReadCursor
import com.sabrina.shipnext.feature.chat.domain.repository.ChatRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.minutes

class SupabaseChatRepository @Inject constructor(
    private val supabaseClient: SupabaseClient
) : ChatRepository {

    val chatConversations = "chat_conversations"
    val chatMessages = "chat_messages"

    override suspend fun getCurrentUserId(): String?  {
        val id = supabaseClient.auth.currentUserOrNull()?.id
        Log.d("ChatSync", "getCurrentUserId:$id ")
        return id
    }

    override suspend fun getOrCreateConversation(cargoId: String): Result<ChatConversation> = resultOf {
        require(cargoId.isNotBlank()) {"Cargo ID is required."}

        val userId = supabaseClient.auth.currentUserOrNull()?.id ?: error("Please sign in to open this chat.")

        findConversation(cargoId)?.let {
            return@resultOf it.toDomainFor(userId)
        }

        val cargoParticipants = supabaseClient
            .from("cargos")
            .select(columns = Columns.raw("client_id, accepted_by")) {
                filter { eq("id", cargoId) }
            }
            .decodeSingleOrNull<CargoChatParticipantsDto>()
            ?: error("Cargo not found or you cannot access it.")

        val clientId = cargoParticipants.clientId
            ?: error("This cargo has no client assigned.")

        val driverId = cargoParticipants.driverId
            ?: error("Chat is available after a driver accepts the cargo.")

        check(userId == clientId || userId == driverId) {
            "You are not a participant in this cargo."
        }

        try {
            supabaseClient
                .from("chat_conversations")
                .insert(
                    CreateChatConversationDto(
                        cargoId = cargoId,
                        clientId = clientId,
                        driverId = driverId
                    )
                )
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            findConversation(cargoId)?.let { return@resultOf it.toDomain() }
            throw error
        }

        findConversation(cargoId)?.toDomainFor(userId)
            ?: error("Conversation was created but could not be loaded.")
    }

    override fun observeMessages(conversationId: String): Flow<List<ChatMessage>> = channelFlow {
        require(conversationId.isNotBlank()) {"Conversation ID is required."}
       awaitSignedInUserId()
        val channel = supabaseClient.realtime.channel( "chat-messages-$conversationId")
        val inserts = channel.postgresChangeFlow<PostgresAction.Insert>(
            schema = "public"
        ) {
            table = "chat_messages"
            filter("conversation_id", FilterOperator.EQ, conversationId)
        }

        val updates = channel.postgresChangeFlow<PostgresAction.Update>(schema = "public"){
            table = "chat_messages"
            filter("conversation_id", FilterOperator.EQ, conversationId)
        }

        val insertsJob = launch {
            inserts.collect {
                send(loadMessages(conversationId))
            }
        }

        val messageUpdatesJob = launch {
            updates.collect {
                send(loadMessages(conversationId))
            }
        }

        send(loadMessages(conversationId))
        channel.subscribe(blockUntilSubscribed = true)
        send(loadMessages(conversationId))

        awaitClose {
            insertsJob.cancel()
            messageUpdatesJob.cancel()
            launch {
                supabaseClient.realtime.removeChannel(channel)
            }
        }
    }

    override fun observeReadCursors(conversationId: String): Flow<List<ChatReadCursor>> = channelFlow {
        require(conversationId.isNotBlank()) { "Conversation ID is required." }
        awaitSignedInUserId()

        val channel = supabaseClient.realtime.channel("chat-read-cursors-$conversationId")

        val inserts = channel.postgresChangeFlow<PostgresAction.Insert>(
            schema = "public"
        ){
            table = "chat_conversation_reads"
            filter("conversation_id", FilterOperator.EQ, conversationId)
        }

        val updates = channel.postgresChangeFlow<PostgresAction.Update>(
            schema = "public"
        ){
            table = "chat_conversation_reads"
            filter("conversation_id", FilterOperator.EQ, conversationId)
        }

        val insertJob = launch {
            inserts.collect { send(loadReadCursors(conversationId)) }
        }
        val updateJob = launch {
            updates.collect { send(loadReadCursors(conversationId)) }
        }

        send(loadReadCursors(conversationId))
        channel.subscribe(blockUntilSubscribed = true)
        send(loadReadCursors(conversationId))

        awaitClose {
            insertJob.cancel()
            updateJob.cancel()
            launch { supabaseClient.realtime.removeChannel(channel) }
        }
    }

    override suspend fun sendMessage(
        conversationId: String,
        body: String,
    ): Result<Unit> =  resultOf {
        require(conversationId.isNotBlank()) { "Conversation ID is required." }
        require(body.isNotBlank()) { "Message cannot be empty." }
        require(body.length <= 4000) { "Message is too long." }

        val senderId = supabaseClient.auth.currentUserOrNull()?.id
            ?: error("Please sign in to send a message.")

        supabaseClient
            .from("chat_messages")
            .insert(
                CreateChatMessageDto(
                    conversationId = conversationId,
                    senderId = senderId,
                    body = body.trim()
                )
            )
    }

    override suspend fun sendImage(
        conversationId: String,
        imageBytes: ByteArray,
        mimeType: String,
        caption: String?,
    ): Result<Unit> = resultOf{
        require(conversationId.isNotBlank()) { "Conversation ID is required." }
        require(imageBytes.isNotEmpty()) { "The selected image is empty." }
        require(imageBytes.size <= 5 * 1024 * 1024) {
            "Image must be 5 MB or smaller."
        }
        require(mimeType in setOf("image/jpeg", "image/png", "image/webp")) {
            "Unsupported image type."
        }

        val senderId = supabaseClient.auth.currentUserOrNull()?.id ?: error("Please sing in to send an image")

        val extension = when(mimeType){
            "image/jpeg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> error("Unsupported image type.")
        }

        val path = "$conversationId/$senderId/${java.util.UUID.randomUUID()}.$extension"
        val bucket = supabaseClient.storage.from("chat-attachments")

        bucket.upload(path,imageBytes) {
            contentType = io.ktor.http.ContentType.parse(mimeType)
            upsert = false
        }

        try {
            supabaseClient
                .from("chat_messages")
                .insert(
                    CreateChatMessageDto(
                        conversationId = conversationId,
                        senderId = senderId,
                        body = caption?.trim()?.takeIf { it.isNotEmpty() },
                        attachmentPath = path
                    )
                )
        } catch (error: Exception) {
            try {
                kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
                    bucket.delete(path)
                }
            } catch (cleanupError: Exception) {
                error.addSuppressed(cleanupError)
            }
            throw error
        }

    }

    override suspend fun getAttachmentUrl(path: String): Result<String> = resultOf {
        require(path.isNotBlank())  {"Attachment path is required." }

        supabaseClient.storage
            .from("chat-attachments")
            .createSignedUrl(path = path, expiresIn = 60.minutes)
    }

    override suspend fun getMessages(conversationId: String): Result<List<ChatMessage>> = resultOf{
        require(conversationId.isNotBlank()) { "Conversation ID is required." }

        val userId = awaitSignedInUserId()
        Log.d("ChatSync", "getMessages userId=$userId conversationId=$conversationId")

        val messages = loadMessages(conversationId)

        Log.d("ChatSync", "getMessages count=${messages.size}")
        messages
    }

    override suspend fun editMessages(
        messageId: String,
        newBody: String,
    ): Result<Unit> =  resultOf{
        val senderId = supabaseClient.auth.currentUserOrNull()?.id
            ?: error("Please sign in to edit a message.")

        val body = newBody.trim()
        require(messageId.isNotBlank()) {"Message ID is required."}
        require(body.isNotEmpty()) {"Message cannot be empty"}
        require(body.length <= 4000) {"Message is too long"}

        supabaseClient
            .from("chat_messages")
            .update({
                set("body",body)
            }){
                filter {
                    eq("id", messageId)
                    eq("sender_id", senderId)
                }
            }
    }

    override suspend fun deleteMessage(messageId: String,attachmentPath: String?): Result<Unit> = resultOf{
        val senderId = supabaseClient.auth.currentUserOrNull()?.id
            ?: error("Please sign in to delete a message.")

        require(messageId.isNotBlank()) {"Message ID is required."}

        supabaseClient
            .from("chat_messages")
            .update({
                set("is_deleted",true)
            }) {
                filter {
                    eq("id",messageId)
                    eq("sender_id",senderId)
                }
            }
        if (!attachmentPath.isNullOrBlank()) {
            try {
                supabaseClient.storage
                    .from("chat-attachments")
                    .delete(attachmentPath)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                Log.e(
                    "ChatSync",
                    "Message was marked deleted, but attachment cleanup failed",
                    error
                )
            }
        }
    }

    override suspend fun markConversationRead(
        conversationId: String,
        lastReadAt: String,
    ): Result<Unit> = resultOf{
        require(conversationId.isNotBlank()) { "Conversation ID is required." }
        require(lastReadAt.isNotBlank()) {"Read timestamp is required."}

        val userId = awaitSignedInUserId()

        supabaseClient
            .from("chat_conversation_reads")
            .upsert(
                listOf(
                    ChatReadCursorDto(
                        conversationId = conversationId,
                        userId = userId,
                        lastReadAt = lastReadAt
                    )
                )
            ){
                onConflict = "conversation_id,user_id"
            }
    }

    override suspend fun getMyConversations(): Result<List<ChatInboxItem>> = resultOf{
        val userId = awaitSignedInUserId()

        val asClient = supabaseClient
            .from(chatConversations)
            .select {
                filter { eq("client_id",userId) }
            }
            .decodeList<ChatConversationDto>()

        val asDriver = supabaseClient
            .from(chatConversations)
            .select {
                filter { eq("driver_id", userId) }
            }
            .decodeList<ChatConversationDto>()

        val readCursors = supabaseClient
            .from("chat_conversation_reads")
            .select {
                filter { eq("user_id", userId) }
            }
            .decodeList<ChatReadCursorDto>()

        val lastReadByConversation = readCursors.associate {
            it.conversationId to it.lastReadAt
        }

        val inboxItems = mutableListOf<ChatInboxItem>()

        for (dto in (asClient + asDriver).distinctBy { it.id }) {
            val conversation = dto.toDomainFor(userId)
            val unreadCount = loadUnreadCount(
                conversationId = dto.id,
                userId = userId,
                lastReadAt = lastReadByConversation[dto.id]
            )
            inboxItems += ChatInboxItem(conversation, unreadCount)
        }

        inboxItems
    }

    private suspend fun findConversation(
        cargoId: String
    ): ChatConversationDto? =
        supabaseClient
            .from("chat_conversations")
            .select {
                filter { eq("cargo_id", cargoId) }
            }
            .decodeSingleOrNull<ChatConversationDto>()

    private suspend fun loadMessages(
        conversationId: String
    ): List<ChatMessage> =
        supabaseClient
            .from("chat_messages")
            .select {
                filter { eq("conversation_id", conversationId) }
                order("created_at", order = Order.ASCENDING)
            }
            .decodeList<ChatMessageDto>()
            .map { it.toDomain() }


    private suspend fun awaitSignedInUserId(): String {
        val status = supabaseClient.auth.sessionStatus.first{
            it !is SessionStatus.Initializing
        }

        check(status is SessionStatus.Authenticated) {
            "Supabase session is not authenticated."
        }

        return supabaseClient.auth.currentUserOrNull()?.id
            ?: error("Authenticated status has no current user.")
    }


    private suspend fun <T> resultOf(
        block: suspend () -> T
    ): Result<T> =
        try {
            Result.success(block())
        }catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Result.failure(error)
        }

    private suspend fun ChatConversationDto.toDomainFor(
        currentUserId: String
    ): ChatConversation {
        val otherParticipantId = if (currentUserId == clientId) driverId else clientId

        val profile = supabaseClient
            .from("profiles")
            .select(columns = Columns.raw("name, phone")) {
                filter { eq("id",otherParticipantId) }
            }
            .decodeSingleOrNull<ChatParticipantsDto>()

        return toDomain().copy(
            otherParticipantName = profile?.name,
            otherParticipantPhone = profile?.phone
        )
    }

    private suspend fun loadReadCursors(
        conversationId: String
    ): List<ChatReadCursor> =
        supabaseClient
            .from("chat_conversation_reads")
            .select {
                filter { eq("conversation_id", conversationId) }
            }
            .decodeList<ChatReadCursorDto>()
            .map { it.toDomain() }

    private suspend fun loadUnreadCount(
        conversationId: String,
        userId: String,
        lastReadAt: String?
    ): Int{
        val messages = supabaseClient
            .from(chatMessages)
            .select(columns = Columns.raw("id")) {
                filter {
                    eq("conversation_id", conversationId)
                    neq("sender_id", userId)
                    eq("is_deleted", false)
                    if (lastReadAt != null) {
                        gt("created_at", lastReadAt)
                    }
                }
            }
            .decodeList<ChatMessageIdDto>()

        return messages.size
    }
}