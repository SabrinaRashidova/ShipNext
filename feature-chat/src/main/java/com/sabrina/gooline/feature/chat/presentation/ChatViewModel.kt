package com.sabrina.gooline.feature.chat.presentation

import androidx.lifecycle.ViewModel
import com.sabrina.gooline.feature.chat.domain.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject

class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _state = MutableStateFlow(Chat)
}