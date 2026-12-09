package com.hash3.sararawaai.data

import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class Repository(private val sessionManager: SessionManager) {
    private val gson = Gson()

    suspend fun login(email: String, pass: String): Result<Pair<String, String>> = withContext(Dispatchers.IO) {
        try {
            val res = Hash3Database.login(email, pass)
            val token = res.get("token")?.asString ?: throw Exception("Missing token in login response")
            val userId = res.get("userId")?.asString ?: res.get("user_id")?.asString ?: ""
            sessionManager.saveSession(token, userId, email)
            Result.success(Pair(token, userId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(email: String, pass: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val res = Hash3Database.register(email, pass)
            val message = res.get("message")?.asString ?: "Registration successful. Please check your email to confirm."
            Result.success(message)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchChats(): List<ChatSession> = withContext(Dispatchers.IO) {
        val token = sessionManager.getToken() ?: return@withContext emptyList()
        try {
            val response = Hash3Database.list(token, "chats", limit = 50, offset = 0)
            val records = response.getAsJsonArray("records") ?: return@withContext emptyList()
            records.mapNotNull { elem ->
                val rec = elem.asJsonObject
                val data = rec.getAsJsonObject("data") ?: JsonObject()
                val id = rec.get("id")?.asString ?: return@mapNotNull null
                val title = data.get("title")?.asString ?: "Untitled Chat"
                val modeStr = data.get("mode")?.asString ?: "CHAT"
                val mode = runCatching { AppMode.valueOf(modeStr) }.getOrDefault(AppMode.CHAT)
                val createdAt = data.get("createdAt")?.asLong ?: System.currentTimeMillis()
                ChatSession(id = id, title = title, createdAt = createdAt, lastUpdated = createdAt, mode = mode)
            }.sortedByDescending { session -> session.createdAt }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun createChat(title: String, mode: AppMode): ChatSession = withContext(Dispatchers.IO) {
        val token = sessionManager.getToken()
        val newId = UUID.randomUUID().toString()
        val newSession = ChatSession(id = newId, title = title, mode = mode)
        
        if (token != null) {
            try {
                val obj = JsonObject().apply {
                    addProperty("title", title)
                    addProperty("mode", mode.name)
                    addProperty("createdAt", newSession.createdAt)
                }
                Hash3Database.create(token, "chats", obj)
            } catch (_: Exception) {}
        }
        newSession
    }

    suspend fun deleteChat(chatId: String) = withContext(Dispatchers.IO) {
        val token = sessionManager.getToken() ?: return@withContext
        try {
            Hash3Database.delete(token, "chats", chatId)
        } catch (_: Exception) {}
    }

    suspend fun fetchMessages(chatId: String): List<ChatMessage> = withContext(Dispatchers.IO) {
        val token = sessionManager.getToken() ?: return@withContext emptyList()
        try {
            val response = Hash3Database.list(token, "messages", limit = 100, offset = 0)
            val records = response.getAsJsonArray("records") ?: return@withContext emptyList()
            records.mapNotNull { elem ->
                val rec = elem.asJsonObject
                val data = rec.getAsJsonObject("data") ?: JsonObject()
                val recChatId = data.get("chatId")?.asString ?: return@mapNotNull null
                if (recChatId != chatId) return@mapNotNull null
                
                val senderStr = data.get("sender")?.asString ?: "USER"
                val sender = if (senderStr == "AI") MessageSender.AI else MessageSender.USER
                val content = data.get("content")?.asString ?: ""
                val img = data.get("generatedImageUrl")?.asString
                val vid = data.get("generatedVideoUrl")?.asString
                val timestamp = data.get("timestamp")?.asLong ?: System.currentTimeMillis()
                val id = rec.get("id")?.asString ?: UUID.randomUUID().toString()
                
                ChatMessage(
                    id = id,
                    chatId = chatId,
                    sender = sender,
                    content = content,
                    timestamp = timestamp,
                    generatedImageUrl = img,
                    generatedVideoUrl = vid
                )
            }.sortedBy { msg -> msg.timestamp }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun saveMessage(message: ChatMessage) = withContext(Dispatchers.IO) {
        val token = sessionManager.getToken() ?: return@withContext
        try {
            val obj = JsonObject().apply {
                addProperty("chatId", message.chatId)
                addProperty("sender", message.sender.name)
                addProperty("content", message.content)
                addProperty("timestamp", message.timestamp)
                message.generatedImageUrl?.let { addProperty("generatedImageUrl", it) }
                message.generatedVideoUrl?.let { addProperty("generatedVideoUrl", it) }
            }
            Hash3Database.create(token, "messages", obj)
        } catch (_: Exception) {}
    }

    fun logout() {
        sessionManager.clearSession()
    }
}
