package com.sabrina.gooline.notifications.domain

interface PushTokenRepository {
    suspend fun registerCurrentInstallation(installationId: String) : Result<Unit>
}