package com.sabrina.gooline.feature.chat.chat_list.presentation

import androidx.lifecycle.ViewModel
import com.sabrina.gooline.feature.chat.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ChatListViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel(){


}