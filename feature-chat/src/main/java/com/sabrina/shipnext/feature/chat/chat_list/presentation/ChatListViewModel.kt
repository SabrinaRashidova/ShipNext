package com.sabrina.shipnext.feature.chat.chat_list.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.shipnext.feature.chat.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatListViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel(){

    private val _state = MutableStateFlow(ChatListUiState())
    val state = _state.asStateFlow()

    fun loadConversations(){
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            chatRepository.getMyConversations()
                .onSuccess { conversations ->
                    _state.update {
                        it.copy(
                            conversations = conversations,
                            isLoading = false
                        )
                    }
                }
                .onFailure {error->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Could not load conversations."
                        )
                    }
                }
        }
    }
}