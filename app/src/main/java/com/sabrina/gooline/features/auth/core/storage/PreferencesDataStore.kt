package com.sabrina.gooline.features.auth.core.storage

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

val Context.dataStore by preferencesDataStore(
    name = "gooline_preferences"
)