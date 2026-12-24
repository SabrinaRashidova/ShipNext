package com.sabrina.shipnext.feature.auth.core.storage

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

val Context.dataStore by preferencesDataStore(
    name = "shipnext_preferences"
)