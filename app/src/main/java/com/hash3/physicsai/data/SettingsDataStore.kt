package com.hash3.physicsai.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsDataStore(private val context: Context) {
    companion object {
        val API_KEY = stringPreferencesKey("api_key")
        val PROXY_URL = stringPreferencesKey("proxy_url")
        val MODEL_NAME = stringPreferencesKey("model_name")
    }

    val apiKeyFlow: Flow<String> = context.dataStore.data
        .map { preferences -> preferences[API_KEY] ?: "" }

    val proxyUrlFlow: Flow<String> = context.dataStore.data
        .map { preferences -> preferences[PROXY_URL] ?: "https://hash3appbuilder.lovable.app/api/public/runtime/409aec70-aa69-4b8a-b33d-251d7a642247/gemini" }

    val modelNameFlow: Flow<String> = context.dataStore.data
        .map { preferences -> preferences[MODEL_NAME] ?: "gemini-3.8-flash" }

    suspend fun saveApiKey(key: String) {
        context.dataStore.edit { preferences ->
            preferences[API_KEY] = key
        }
    }

    suspend fun saveProxyUrl(url: String) {
        context.dataStore.edit { preferences ->
            preferences[PROXY_URL] = url
        }
    }

    suspend fun saveModelName(model: String) {
        context.dataStore.edit { preferences ->
            preferences[MODEL_NAME] = model
        }
    }
}