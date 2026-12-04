package com.sabrina.gooline.feature.chat.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.gooline.feature.chat.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ChatUiState())
    val state: StateFlow<ChatUiState> = _state.asStateFlow()

    private var loadJob: Job? = null
    private var requestedCargoId: String? = null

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
                    error = null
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
                        isLoading = false
                    )
                }

                chatRepository.observeMessages(conversation.id).collect { messages ->
                    _state.update { it.copy(messages = messages) }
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

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}