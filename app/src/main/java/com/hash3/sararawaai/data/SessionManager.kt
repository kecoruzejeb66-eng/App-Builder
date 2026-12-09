package com.hash3.sararawaai.data

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("sararawa_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TOKEN = "app_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_IS_DARK = "is_dark_mode"
        private const val KEY_API_KEY = "ai_api_key"
        private const val KEY_API_ENDPOINT = "ai_api_endpoint"
    }

    fun saveSession(token: String, userId: String, email: String) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USER_ID, userId)
            .putString(KEY_USER_EMAIL, email)
            .apply()
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)
    fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)
    fun getUserEmail(): String? = prefs.getString(KEY_USER_EMAIL, null)
    
    fun isDarkMode(): Boolean = prefs.getBoolean(KEY_IS_DARK, true)
    fun setDarkMode(dark: Boolean) {
        prefs.edit().putBoolean(KEY_IS_DARK, dark).apply()
    }

    fun getApiKey(): String? = prefs.getString(KEY_API_KEY, null)
    fun setApiKey(key: String?) {
        prefs.edit().putString(KEY_API_KEY, key).apply()
    }

    fun getApiEndpoint(): String = prefs.getString(KEY_API_ENDPOINT, "https://api.openai.com/v1/chat/completions") ?: "https://api.openai.com/v1/chat/completions"
    fun setApiEndpoint(endpoint: String) {
        prefs.edit().putString(KEY_API_ENDPOINT, endpoint).apply()
    }
}
