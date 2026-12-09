package com.sabrina.gooline.notifications.domain

interface PushTokenRepository {
    suspend fun registerCurrentToken(token: String) : Result<Unit>
}