package com.sabrina.shipnext.feature.chat.presentation

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.shipnext.feature.chat.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import kotlin.collections.plus

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val _state = MutableStateFlow(ChatUiState())
    val state: StateFlow<ChatUiState> = _state.asStateFlow()

    private var loadJob: Job? = null
    private var requestedCargoId: String? = null

    private val requestedImagePaths = mutableSetOf<String>()

    fun loadChat(cargoId: String) {
        if (requestedCargoId == cargoId && loadJob?.isActive == true) return

        requestedCargoId = cargoId
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            _state.update {
                it.copy(
                    conversation = null,
                    messages = emptyList(),
                    currentUserId = null,
                    isLoading = true,
                    error = null,
                    imageUrls = emptyMap(),
                    failedImagePaths = emptySet()
                )
            }

            try {
                val userId = chatRepository.getCurrentUserId()
                    ?: error("User is not signed in.")

                val conversation = chatRepository
                    .getOrCreateConversation(cargoId)
                    .getOrThrow()

                _state.update {
                    it.copy(
                        conversation = conversation,
                        currentUserId = userId,
                        isLoading = true
                    )
                }

                launch {
                    chatRepository.observeReadCursors(conversation.id).collect { cursors ->
                        _state.update { current->
                            if (current.conversation?.id == conversation.id) {
                                current.copy(readCursors = cursors)
                            } else {
                                current
                            }
                        }
                    }
                }

                chatRepository.observeMessages(conversation.id).collect { messages ->
                    _state.update { it.copy(messages = messages, isLoading = false) }

                    markCurrentMessagesRead()

                    messages.mapNotNull { it.attachmentPath }
                        .distinct()
                        .forEach (::loadAttachmentUrl)
                }
            }catch (cancelled: CancellationException) {
                throw cancelled
            } catch (e: Exception){
                _state.update {
                    it.copy(isLoading = false, error = ChatUiError.LOAD_FAILED)
                }
            }
        }
    }

    fun refreshMessages() {
        val conversationId = _state.value.conversation?.id
        if (conversationId == null) {
            Log.w("ChatSync", "Refresh skipped: conversation is not loaded")
            return
        }

        Log.d("ChatSync", "Refreshing messages")

        viewModelScope.launch {
            chatRepository.getMessages(conversationId)
                .onSuccess { latestMessages->
                    _state.update { current->
                        if (current.conversation?.id == conversationId){
                            current.copy(messages = latestMessages, error = null)
                        }else{
                            current
                        }
                    }
                    markCurrentMessagesRead()
                }
                .onFailure {error->
                    Log.e("ChatSync", "Message refresh failed", error)
                    _state.update { current->
                        if (current.conversation?.id == conversationId) {
                            current.copy(error = ChatUiError.LOAD_FAILED)
                        } else {
                            current
                        }
                    }
                }
        }
    }


    fun onMessageInputChange(value: String) {
        _state.update { it.copy(messageInput = value) }
    }

    fun sendMessage() {
        val currentState = _state.value
        val conversation = currentState.conversation ?: return
        val body = currentState.messageInput.trim()

        if (body.isEmpty() || currentState.isSending) return

        _state.update { it.copy(isSending = true, error = null) }

        viewModelScope.launch {
            chatRepository.sendMessage(conversation.id,body)
                .onSuccess {
                    _state.update { state ->
                        state.copy(
                            messageInput = if (state.messageInput.trim() == body) {
                                ""
                            } else {
                                state.messageInput
                            },
                            isSending = false
                        )
                    }
                }
                .onFailure {
                    _state.update {
                        it.copy(isSending = false, error = ChatUiError.SEND_FAILED)
                    }
                }
        }
    }

    fun sendImage(uri: Uri){
        val current = _state.value
        val conversation = current.conversation ?: return
        if (current.isSending) return

        val caption = current.messageInput.trim()

        _state.update { it.copy(isSending = true, error = null) }

        viewModelScope.launch {
            val image = try {
                withContext(Dispatchers.IO){
                    readSelectedImage(uri)
                }
            }catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _state.update {
                    it.copy(isSending = false, error = ChatUiError.INVALID_IMAGE)
                }
                return@launch
            }

            chatRepository.sendImage(
                conversationId = conversation.id,
                imageBytes = image.bytes,
                mimeType = image.mimeType,
                caption = caption.ifBlank { null }
            ).onSuccess {
                _state.update { state ->
                    state.copy(
                        messageInput = if (state.messageInput.trim() == caption) "" else state.messageInput,
                        isSending = false
                    )
                }
            }.onFailure {
                _state.update {
                    it.copy(isSending = false, error = ChatUiError.SEND_FAILED)
                }
            }
        }

    }

    private fun readSelectedImage(uri: Uri) : SelectedChatImage {
        val resolver = appContext.contentResolver
        val mimeType = resolver.getType(uri) ?: error("Could not determine image type")

        require(mimeType in setOf("image/jpeg", "image/png", "image/webp")) {"Unsupported image type"}

        val bytes = resolver.openInputStream(uri)?.use { input->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(8 * 1024)
            var totalBytes = 0

            while (true) {
                val count = input.read(buffer)
                if (count < 0) break

                totalBytes += count
                require(totalBytes <= 5 * 1024 * 1024) {
                    "Image must be 5 MB or smaller."
                }

                output.write(buffer, 0, count)
            }
            output.toByteArray()
        } ?: error("Could not read the selected image.")

        require(bytes.isNotEmpty()) { "The selected image is empty." }

        return SelectedChatImage(bytes, mimeType)
    }

    private fun loadAttachmentUrl(path: String) {
        if (_state.value.imageUrls.containsKey(path)) return
        if (!requestedImagePaths.add(path)) return

        viewModelScope.launch {
            chatRepository.getAttachmentUrl(path)
                .onSuccess { url ->
                    _state.update {
                        it.copy(
                            imageUrls = it.imageUrls + (path to url),
                            failedImagePaths = it.failedImagePaths - path
                        )
                    }
                }
                .onFailure {
                    _state.update {
                        it.copy(failedImagePaths = it.failedImagePaths + path)
                    }
                }

            requestedImagePaths.remove(path)
        }
    }

    private data class SelectedChatImage(
        val bytes: ByteArray,
        val mimeType: String
    )

    fun editMessage(messageId: String,newBody: String){
        val conversationId = _state.value.conversation?.id ?: return
        val body = newBody.trim()

        viewModelScope.launch {
            chatRepository.editMessages(messageId,body)
                .onSuccess {
                    _state.update { current->
                        if (current.conversation?.id != conversationId) {
                            current
                        } else {
                            current.copy(
                                messages = current.messages.map { message ->
                                    if (message.id == messageId) message.copy(body = body)
                                    else message
                                },
                                error = null
                            )
                        }
                    }
                }
                .onFailure {
                    _state.update { it.copy(error = ChatUiError.SEND_FAILED) }
                }
        }
    }

    fun deleteMessage(messageId: String,attachmentPath: String?){
        val conversationId = _state.value.conversation?.id ?: return

        viewModelScope.launch {
            chatRepository.deleteMessage(messageId,attachmentPath)
                .onSuccess {
                    _state.update { current->
                        if (current.conversation?.id != conversationId){
                            current
                        }else{
                            current.copy(
                                messages =  current.messages.map { message ->
                                    if (message.id == messageId) {
                                        message.copy(body = null, isDeleted = true)
                                    } else {
                                        message
                                    }
                                }
                            )
                        }
                    }
                }
                .onFailure {
                    _state.update { it.copy(error = ChatUiError.SEND_FAILED) }
                }
        }
    }

    fun markCurrentMessagesRead() {
        val current = _state.value
        val conversationId = current.conversation?.id ?: return
        val latestMessageTime = current.messages.lastOrNull()?.createdAt ?: return

        viewModelScope.launch {
            chatRepository.markConversationRead(conversationId, latestMessageTime)
                .onFailure { error ->
                    Log.e("ChatSync", "Could not mark conversation read", error)
                }
        }
    }
}