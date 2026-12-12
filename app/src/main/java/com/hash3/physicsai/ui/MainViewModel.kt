package com.hash3.physicsai.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hash3.physicsai.PhysicsAiApp
import com.hash3.physicsai.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class MainViewModel : ViewModel() {
    private val app = PhysicsAiApp.instance
    private val chatDao = app.database.chatDao()
    private val taskDao = app.database.taskDao()
    private val settingsStore = app.settingsStore
    private val geminiService = GeminiService()

    val sessions: StateFlow<List<ChatSessionEntity>> = chatDao.getAllSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<TaskEntity>> = taskDao.getAllTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val apiKey = settingsStore.apiKeyFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")
    val proxyUrl = settingsStore.proxyUrlFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")
    val modelName = settingsStore.modelNameFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "gemini-3.8-flash")

    private val _currentSessionId = MutableStateFlow<String?>(null)
    val currentSessionId: StateFlow<String?> = _currentSessionId.asStateFlow()

    private val _currentMessages = MutableStateFlow<List<ChatMessageEntity>>(emptyList())
    val currentMessages: StateFlow<List<ChatMessageEntity>> = _currentMessages.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        viewModelScope.launch {
            sessions.collect { list ->
                if (list.isNotEmpty() && _currentSessionId.value == null) {
                    selectSession(list.first().id)
                } else if (list.isEmpty() && _currentSessionId.value == null) {
                    createNewSession("New Chat")
                }
            }
        }
    }

    fun createNewSession(title: String): String {
        val newId = UUID.randomUUID().toString()
        val session = ChatSessionEntity(id = newId, title = title)
        viewModelScope.launch {
            chatDao.insertSession(session)
            _currentSessionId.value = newId
            _currentMessages.value = emptyList()
        }
        return newId
    }

    fun selectSession(sessionId: String) {
        _currentSessionId.value = sessionId
        viewModelScope.launch {
            chatDao.getMessagesForSession(sessionId).collect { msgs ->
                if (_currentSessionId.value == sessionId) {
                    _currentMessages.value = msgs
                }
            }
        }
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            chatDao.deleteMessagesForSession(sessionId)
            chatDao.deleteSession(sessionId)
            if (_currentSessionId.value == sessionId) {
                val remaining = sessions.value
                if (remaining.isNotEmpty()) {
                    selectSession(remaining.first().id)
                } else {
                    createNewSession("New Chat")
                }
            }
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            chatDao.clearAllSessions()
            createNewSession("New Chat")
        }
    }

    fun sendMessage(prompt: String, enableWebSearch: Boolean) {
        val sessionId = _currentSessionId.value ?: createNewSession(prompt.take(30))
        _errorMessage.value = null

        viewModelScope.launch {
            // If first message in session, update session title
            val existingMsgs = chatDao.getMessagesListForSession(sessionId)
            if (existingMsgs.isEmpty()) {
                val title = if (prompt.length > 25) prompt.take(25) + "..." else prompt
                chatDao.insertSession(ChatSessionEntity(id = sessionId, title = title))
            }

            val userMsg = ChatMessageEntity(sessionId = sessionId, role = "user", content = prompt)
            chatDao.insertMessage(userMsg)

            _isGenerating.value = true
            try {
                val history = chatDao.getMessagesListForSession(sessionId)
                val response = geminiService.generateContent(
                    apiKey = apiKey.value,
                    proxyUrl = proxyUrl.value,
                    modelName = modelName.value,
                    history = history,
                    prompt = prompt,
                    enableWebSearch = enableWebSearch
                )

                val modelMsg = ChatMessageEntity(
                    sessionId = sessionId,
                    role = "model",
                    content = response.text
                )
                chatDao.insertMessage(modelMsg)
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage ?: "Network or API error occurred"
            } finally {
                _isGenerating.value = false
            }
        }
    }

    fun regenerateLastResponse() {
        val msgs = _currentMessages.value
        if (msgs.isEmpty()) return
        val lastUserMsg = msgs.lastOrNull { it.role == "user" } ?: return
        sendMessage(lastUserMsg.content, false)
    }

    // Tasks
    fun addTask(title: String) {
        viewModelScope.launch {
            taskDao.insertTask(TaskEntity(title = title))
        }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch {
            taskDao.updateTask(task)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            taskDao.deleteTask(task)
        }
    }

    fun saveApiKey(key: String) {
        viewModelScope.launch {
            settingsStore.saveApiKey(key)
        }
    }

    fun saveProxyUrl(url: String) {
        viewModelScope.launch {
            settingsStore.saveProxyUrl(url)
        }
    }

    fun saveModel(model: String) {
        viewModelScope.launch {
            settingsStore.saveModelName(model)
        }
    }
}