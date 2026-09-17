package com.sabrina.gooline.features.auth.data.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sabrina.gooline.features.auth.core.storage.dataStore
import com.sabrina.gooline.features.auth.data.RememberMeDataSource
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.auth.user.UserSession
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RememberMeSessionManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val rememberMeDataSource: RememberMeDataSource
) : SessionManager{

    companion object {
        private val SESSION_KEY =
            stringPreferencesKey("supabase_session")
    }

    private val json = Json {
        ignoreUnknownKeys = true
    }

    override suspend fun saveSession(session: UserSession) {
        val shouldRemember = rememberMeDataSource.rememberMe.first()

        if (!shouldRemember) {
            deleteSession()
            return
        }

        val serializedSession = json.encodeToString(session)
        context.dataStore.edit { preferences ->
            preferences[SESSION_KEY] = serializedSession
        }
    }

    override suspend fun loadSession(): UserSession? {
        val shouldRemember = rememberMeDataSource.rememberMe.first()

        if (!shouldRemember){
            return null
        }

        val preferences = context.dataStore.data.first()
        val serializedSession = preferences[SESSION_KEY] ?: return null

        return try {
            json.decodeFromString<UserSession>(serializedSession)
        }catch (e: Exception){
            deleteSession()
            null
        }
    }

    override suspend fun deleteSession() {
        context.dataStore.edit { preferences ->
            preferences.remove(SESSION_KEY)
        }
    }
}



















