package com.sabrina.shipnext.notifications.domain

interface PushTokenRepository {
    suspend fun registerCurrentInstallation(installationId: String) : Result<Unit>
}