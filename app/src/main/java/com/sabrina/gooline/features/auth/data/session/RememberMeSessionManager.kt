package com.sabrina.gooline.features.auth.data.session

import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.auth.exception.AuthSessionMissingException
import io.github.jan.supabase.auth.user.UserSession

class RememberMeSessionManager(
    private val sessionManager: SessionManager
) : SessionManager{

    @Volatile
    private var shouldRemember = false

    fun setRememberMe(value: Boolean) {
        shouldRemember = value
    }

    override suspend fun saveSession(session: UserSession) {
        if (shouldRemember) {
            sessionManager.saveSession(session)
        } else {
            sessionManager.deleteSession()
        }
    }

    override suspend fun loadSession(): UserSession? {
        return sessionManager.loadSession()
    }

    override suspend fun deleteSession() {
        sessionManager.deleteSession()
    }
}