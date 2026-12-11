package com.hash3.puchreck.data

import android.content.Context

class SessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("puch_reck_managed_session", Context.MODE_PRIVATE)
    
    val token: String get() = prefs.getString("token", "").orEmpty()
    val userId: String get() = prefs.getString("user_id", "").orEmpty()
    val hasSession: Boolean get() = token.isNotBlank() && userId.isNotBlank()

    fun save(token: String, userId: String) {
        prefs.edit()
            .putString("token", token)
            .putString("user_id", userId)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
