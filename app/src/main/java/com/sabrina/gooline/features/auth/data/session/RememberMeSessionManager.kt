package com.sabrina.gooline.features.auth.data.session

import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.auth.exception.AuthSessionMissingException
import io.github.jan.supabase.auth.user.UserSession

class RememberMeSessionManager(
    private val sessionManager: SessionManager
) : SessionManager{

    private var rememberMe = false

    fun setRememberMe(value: Boolean) {
        rememberMe = value
    }

    override suspend fun saveSession(session: UserSession) {
        if (rememberMe) {
            sessionManager.saveSession(session)
        } else {
            sessionManager.deleteSession()
        }
    }

    override suspend fun loadSession(): UserSession? {
        if (!rememberMe){
            throw AuthSessionMissingException(111)
        }
        return sessionManager.loadSession()
    }

    override suspend fun deleteSession() {
        sessionManager.deleteSession()
    }
}