package com.sabrina.gooline.features.auth.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.sabrina.gooline.features.auth.core.storage.dataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import okio.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RememberMeDataSource @Inject constructor(
    @ApplicationContext private val context: Context
){

    companion object {
        private val REMEMBER_ME_KEY = booleanPreferencesKey("remember_me")
    }

    val rememberMe: Flow<Boolean> =
        context.dataStore.data
            .catch { exception->
                if (exception is IOException){
                    emit(emptyPreferences())
                }else{
                    throw exception
                }
            }
            .map { preferences ->
                preferences[REMEMBER_ME_KEY] ?: false
            }

    suspend fun setRememberMe(value: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[REMEMBER_ME_KEY] = value
        }
    }
}