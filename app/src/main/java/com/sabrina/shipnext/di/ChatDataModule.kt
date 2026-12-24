package com.sabrina.shipnext.di

import com.sabrina.shipnext.feature.chat.data.repository.SupabaseChatRepository
import com.sabrina.shipnext.feature.chat.domain.repository.ChatRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ChatDataModule {
    @Binds
    @Singleton
    abstract fun bindChatRepository(
        repository: SupabaseChatRepository
    ): ChatRepository
}
