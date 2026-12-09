package com.hash3.hash2ai.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hash3.hash2ai.data.SupabaseClient
import com.hash3.hash2ai.model.AiModel
import com.hash3.hash2ai.model.ChatMessage
import com.hash3.hash2ai.model.ChatSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val supabaseClient = SupabaseClient()

    val availableModels = listOf(
        AiModel("hash2-pro", "Hash2 Pro", "Advanced reasoning, deep logic and complex code generation.", ""),
        AiModel("hash2-flash", "Hash2 Flash", "Lightning fast responses for daily tasks and chats.", "")
    )

    private val _selectedModel = MutableStateFlow(availableModels[0])
    val selectedModel: StateFlow<AiModel> = _selectedModel.asStateFlow()

    private val _sessions = MutableStateFlow<List<ChatSession>>(emptyList())
    val sessions: StateFlow<List<ChatSession>> = _sessions.asStateFlow()

    private val _currentSession = MutableStateFlow<ChatSession?>(null)
    val currentSession: StateFlow<ChatSession?> = _currentSession.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        createNewChat()
    }

    fun selectModel(model: AiModel) {
        _selectedModel.value = model
    }

    fun createNewChat() {
        val newSession = ChatSession(
            id = UUID.randomUUID().toString(),
            title = "New Conversation",
            createdAt = System.currentTimeMillis()
        )
        _sessions.value = listOf(newSession) + _sessions.value
        _currentSession.value = newSession
        _messages.value = emptyList()
    }

    fun selectSession(session: ChatSession) {
        _currentSession.value = session
        _messages.value = emptyList()
    }

    fun sendMessage(prompt: String) {
        val session = _currentSession.value ?: return
        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            sessionId = session.id,
            role = "user",
            content = prompt,
            timestamp = System.currentTimeMillis()
        )

        _messages.value = _messages.value + userMsg

        if (_messages.value.size == 1) {
            val updatedTitle = if (prompt.length > 25) prompt.take(25) + "..." else prompt
            _sessions.value = _sessions.value.map {
                if (it.id == session.id) it.copy(title = updatedTitle) else it
            }
            _currentSession.value = session.copy(title = updatedTitle)
        }

        _isLoading.value = true

        viewModelScope.launch {
            kotlinx.coroutines.delay(1200)

            val aiReplyText = generateAiResponse(prompt, _selectedModel.value.id)
            val aiMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                sessionId = session.id,
                role = "model",
                content = aiReplyText,
                timestamp = System.currentTimeMillis()
            )

            _messages.value = _messages.value + aiMsg
            _isLoading.value = false
        }
    }

    private fun generateAiResponse(prompt: String, modelId: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("hello") || lower.contains("hi") -> "Hello! I am Hash2 AI, powered by advanced neural architectures. How can I assist you today?"
            lower.contains("code") || lower.contains("kotlin") || lower.contains("function") -> """
                Here is a clean Kotlin implementation:

                ```kotlin
                fun calculateHash(input: String): String {
                    return input.hashCode().toString(16)
                }
                ```
                Let me know if you would like me to expand this snippet!
            """.trimIndent()
            lower.contains("quantum") -> "Quantum computing leverages quantum mechanics principles like superposition and entanglement to perform complex calculations exponentially faster than classical computers."
            else -> "I've processed your request regarding \"$prompt\". Using ${_selectedModel.value.name}, I can confirm that this is a fascinating topic with multiple avenues for exploration. Would you like a deeper breakdown or specific code examples?"
        }
    }
}