package com.hash3.physicsai.data

import android.content.Context
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ChatMessage(val id: String, val sender: String, val text: String, val timestamp: Long, val sources: List<String> = emptyList())
data class ChatSession(val id: String, val title: String, val timestamp: Long)
data class PhysicsTaskItem(val id: String, val title: String, val category: String, val description: String, val isCompleted: Boolean)

class ChatRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences("physics_ai_auth", Context.MODE_PRIVATE)

    suspend fun ensureLoggedIn(): Boolean = withContext(Dispatchers.IO) {
        var token = prefs.getString("token", null)
        if (token != null) {
            val valid = Hash3Database.session(token)
            if (valid != null) return@withContext true
        }
        val email = "user_${System.currentTimeMillis()}@physics.ai"
        val password = "SecurePass123!"
        try {
            Hash3Database.register(email, password)
        } catch (_: Exception) {}
        try {
            val loginRes = Hash3Database.login(email, password)
            token = loginRes.get("token")?.asString
            if (token != null) {
                prefs.edit().putString("token", token).apply()
                return@withContext true
            }
        } catch (_: Exception) {}
        false
    }

    fun getSavedApiKey(): String {
        return prefs.getString("gemini_api_key", "") ?: ""
    }

    fun saveApiKey(key: String) {
        prefs.edit().putString("gemini_api_key", key).apply()
    }

    fun getSavedProxyUrl(): String {
        return prefs.getString("backend_proxy_url", "") ?: ""
    }

    fun saveProxyUrl(url: String) {
        prefs.edit().putString("backend_proxy_url", url).apply()
    }

    fun getSavedModel(): String {
        return prefs.getString("gemini_model", "gemini-3.8-flash") ?: "gemini-3.8-flash"
    }

    fun saveModel(model: String) {
        prefs.edit().putString("gemini_model", model).apply()
    }

    suspend fun getSessions(): List<ChatSession> = withContext(Dispatchers.IO) {
        val token = prefs.getString("token", null) ?: return@withContext emptyList()
        try {
            val res = Hash3Database.list(token, "chat_sessions", 50, 0)
            val records = res.getAsJsonArray("records") ?: return@withContext emptyList()
            val list = mutableListOf<ChatSession>()
            for (el in records) {
                val obj = el.asJsonObject
                val id = obj.get("id").asString
                val data = obj.getAsJsonObject("data")
                val title = data?.get("title")?.asString ?: "New Chat"
                val timestamp = data?.get("timestamp")?.asLong ?: System.currentTimeMillis()
                list.add(ChatSession(id, title, timestamp))
            }
            list.sortedByDescending { it.timestamp }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun createSession(title: String): String? = withContext(Dispatchers.IO) {
        val token = prefs.getString("token", null) ?: return@withContext null
        try {
            val data = JsonObject().apply {
                addProperty("title", title)
                addProperty("timestamp", System.currentTimeMillis())
            }
            val res = Hash3Database.create(token, "chat_sessions", data)
            res.getAsJsonObject("record")?.get("id")?.asString
        } catch (e: Exception) {
            null
        }
    }

    suspend fun deleteSession(sessionId: String) = withContext(Dispatchers.IO) {
        val token = prefs.getString("token", null) ?: return@withContext
        try {
            Hash3Database.delete(token, "chat_sessions", sessionId)
            val messages = getMessages(sessionId)
            for (m in messages) {
                Hash3Database.delete(token, "chat_messages", m.id)
            }
        } catch (_: Exception) {}
    }

    suspend fun getMessages(sessionId: String): List<ChatMessage> = withContext(Dispatchers.IO) {
        val token = prefs.getString("token", null) ?: return@withContext emptyList()
        try {
            val res = Hash3Database.list(token, "chat_messages", 100, 0)
            val records = res.getAsJsonArray("records") ?: return@withContext emptyList()
            val list = mutableListOf<ChatMessage>()
            for (el in records) {
                val obj = el.asJsonObject
                val data = obj.getAsJsonObject("data")
                if (data?.get("sessionId")?.asString == sessionId) {
                    val id = obj.get("id").asString
                    val sender = data.get("sender").asString
                    val text = data.get("text").asString
                    val timestamp = data.get("timestamp").asLong
                    val sourcesArr = data.getAsJsonArray("sources")
                    val sources = sourcesArr?.map { it.asString } ?: emptyList()
                    list.add(ChatMessage(id, sender, text, timestamp, sources))
                }
            }
            list.sortedBy { it.timestamp }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addMessage(sessionId: String, sender: String, text: String, sources: List<String> = emptyList()) = withContext(Dispatchers.IO) {
        val token = prefs.getString("token", null) ?: return@withContext
        try {
            val data = JsonObject().apply {
                addProperty("sessionId", sessionId)
                addProperty("sender", sender)
                addProperty("text", text)
                addProperty("timestamp", System.currentTimeMillis())
                val arr = com.google.gson.JsonArray()
                sources.forEach { arr.add(it) }
                add("sources", arr)
            }
            Hash3Database.create(token, "chat_messages", data)
        } catch (_: Exception) {}
    }

    suspend fun getTasks(): List<PhysicsTaskItem> = withContext(Dispatchers.IO) {
        val token = prefs.getString("token", null) ?: return@withContext emptyList()
        try {
            val res = Hash3Database.list(token, "tasks", 50, 0)
            val records = res.getAsJsonArray("records") ?: return@withContext emptyList()
            val list = mutableListOf<PhysicsTaskItem>()
            for (el in records) {
                val obj = el.asJsonObject
                val id = obj.get("id").asString
                val data = obj.getAsJsonObject("data")
                val title = data?.get("title")?.asString ?: ""
                val category = data?.get("category")?.asString ?: "General"
                val description = data?.get("description")?.asString ?: ""
                val isCompleted = data?.get("isCompleted")?.asBoolean ?: false
                list.add(PhysicsTaskItem(id, title, category, description, isCompleted))
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addTask(title: String, category: String, description: String) = withContext(Dispatchers.IO) {
        val token = prefs.getString("token", null) ?: return@withContext
        try {
            val data = JsonObject().apply {
                addProperty("title", title)
                addProperty("category", category)
                addProperty("description", description)
                addProperty("isCompleted", false)
            }
            Hash3Database.create(token, "tasks", data)
        } catch (_: Exception) {}
    }

    suspend fun updateTaskStatus(id: String, isCompleted: Boolean, title: String, category: String, description: String) = withContext(Dispatchers.IO) {
        val token = prefs.getString("token", null) ?: return@withContext
        try {
            val data = JsonObject().apply {
                addProperty("title", title)
                addProperty("category", category)
                addProperty("description", description)
                addProperty("isCompleted", isCompleted)
            }
            Hash3Database.update(token, "tasks", id, data)
        } catch (_: Exception) {}
    }

    suspend fun deleteTask(id: String) = withContext(Dispatchers.IO) {
        val token = prefs.getString("token", null) ?: return@withContext
        try {
            Hash3Database.delete(token, "tasks", id)
        } catch (_: Exception) {}
    }
}