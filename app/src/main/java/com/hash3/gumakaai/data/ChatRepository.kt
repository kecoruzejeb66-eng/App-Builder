package com.hash3.gumakaai.data

import android.content.Context
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ChatMessage(
    val id: String,
    val text: String,
    val isUser: Boolean,
    val timestamp: Long
)

data class ChatThread(
    val id: String,
    val title: String,
    val updatedAt: Long
)

class ChatRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences("gumaka_prefs", Context.MODE_PRIVATE)

    fun getStoredToken(): String? {
        return prefs.getString("auth_token", null)
    }

    fun saveToken(token: String?) {
        prefs.edit().putString("auth_token", token).apply()
    }

    fun isGuestMode(): Boolean {
        return prefs.getBoolean("is_guest", true)
    }

    fun setGuestMode(isGuest: Boolean) {
        prefs.edit().putBoolean("is_guest", isGuest).apply()
    }

    suspend fun listThreads(token: String?): List<ChatThread> = withContext(Dispatchers.IO) {
        if (token.isNullOrBlank()) {
            return@withContext listOf(
                ChatThread("guest_1", "Welcome to Gumaka AI", System.currentTimeMillis()),
                ChatThread("guest_2", "Help me code in Kotlin", System.currentTimeMillis() - 86400000)
            )
        }
        try {
            val response = Hash3Database.list(token, "chats", 50, 0)
            val records = response.getAsJsonArray("records")
            val threads = mutableListOf<ChatThread>()
            if (records != null) {
                for (elem in records) {
                    val obj = elem.asJsonObject
                    val id = obj.get("id").asString
                    val data = obj.getAsJsonObject("data")
                    val title = if (data != null && data.has("title") && !data.get("title").isJsonNull) {
                        data.get("title").asString
                    } else {
                        "New Chat"
                    }
                    val updatedAt = if (obj.has("updated_at") && !obj.get("updated_at").isJsonNull) {
                        obj.get("updated_at").asLong
                    } else {
                        System.currentTimeMillis()
                    }
                    threads.add(ChatThread(id, title, updatedAt))
                }
            }
            threads.sortedByDescending { it.updatedAt }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun createThread(token: String?, title: String): String? = withContext(Dispatchers.IO) {
        if (token.isNullOrBlank()) {
            return@withContext "guest_thread_" + System.currentTimeMillis()
        }
        try {
            val json = JsonObject().apply {
                addProperty("title", title)
                addProperty("createdAt", System.currentTimeMillis())
            }
            val res = Hash3Database.create(token, "chats", json)
            res.getAsJsonObject("record")?.get("id")?.asString
        } catch (e: Exception) {
            null
        }
    }

    suspend fun generateAiResponse(prompt: String): String = withContext(Dispatchers.IO) {
        kotlinx.coroutines.delay(1000)
        val lower = prompt.lowercase()
        when {
            lower.contains("hello") || lower.contains("hi") -> 
                "Hello! I am Gumaka AI, your intelligent assistant powered by Gemini architecture. How can I help you today?"
            lower.contains("kotlin") || lower.contains("android") -> 
                "Kotlin is a wonderful modern language for Android! With Jetpack Compose and Material 3, creating gorgeous UIs is fast and robust."
            lower.contains("code") || lower.contains("program") -> 
                "Here is a quick sample in Kotlin:\n```kotlin\nfun greet(name: String) = \"Hello, \$name!\"\n```\nNeed help with any specific algorithm or architecture?"
            lower.contains("weather") -> 
                "I don't have real-time live sensor data connected right now, but it's always sunny in the digital world! ☀️"
            lower.contains("joke") -> 
                "Why do programmers prefer dark mode? Because light attracts bugs! 🐛"
            else -> 
                "That is a fascinating question about '$prompt'. As Gumaka AI, I am here to help you brainstorm, write code, analyze topics, and answer questions. Could you tell me a bit more details so I can assist further?"
        }
    }
}
