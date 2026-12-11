package com.hash3.physicsai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.hash3.physicsai.data.ChatRepository
import com.hash3.physicsai.data.ChatMessage
import com.hash3.physicsai.data.ChatSession
import com.hash3.physicsai.data.GeminiService
import com.hash3.physicsai.data.PhysicsTaskItem
import com.hash3.physicsai.ui.components.SidebarDrawer
import com.hash3.physicsai.ui.screens.*
import com.hash3.physicsai.ui.theme.PhysicsAITheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var chatRepository: ChatRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        chatRepository = ChatRepository(applicationContext)

        setContent {
            PhysicsAITheme {
                var isInitialized by remember { mutableStateOf(false) }
                var sessions by remember { mutableStateOf(listOf<ChatSession>()) }
                var currentSessionId by remember { mutableStateOf<String?>(null) }
                var messages by remember { mutableStateOf(listOf<ChatMessage>()) }
                var tasks by remember { mutableStateOf(listOf<PhysicsTaskItem>()) }
                var isGenerating by remember { mutableStateOf(false) }
                var enableWebSearch by remember { mutableStateOf(false) }
                var drawerOpen by remember { mutableStateOf(false) }
                var currentScreen by remember { mutableStateOf("chat") }

                val coroutineScope = rememberCoroutineScope()

                LaunchedEffect(Unit) {
                    val ok = chatRepository.ensureLoggedIn()
                    if (ok) {
                        val list = chatRepository.getSessions()
                        sessions = list
                        tasks = chatRepository.getTasks()
                        if (list.isNotEmpty()) {
                            currentSessionId = list[0].id
                            messages = chatRepository.getMessages(list[0].id)
                        } else {
                            val newId = chatRepository.createSession("New Chat")
                            if (newId != null) {
                                currentSessionId = newId
                                sessions = chatRepository.getSessions()
                            }
                        }
                    }
                    isInitialized = true
                }

                fun loadSession(sessionId: String) {
                    currentSessionId = sessionId
                    coroutineScope.launch {
                        messages = chatRepository.getMessages(sessionId)
                    }
                }

                fun createNewChat() {
                    coroutineScope.launch {
                        val title = "New Physics Chat"
                        val newId = chatRepository.createSession(title)
                        if (newId != null) {
                            sessions = chatRepository.getSessions()
                            currentSessionId = newId
                            messages = emptyList()
                        }
                        drawerOpen = false
                        currentScreen = "chat"
                    }
                }

                fun deleteSession(sessionId: String) {
                    coroutineScope.launch {
                        chatRepository.deleteSession(sessionId)
                        sessions = chatRepository.getSessions()
                        if (currentSessionId == sessionId) {
                            if (sessions.isNotEmpty()) {
                                currentSessionId = sessions[0].id
                                messages = chatRepository.getMessages(sessions[0].id)
                            } else {
                                createNewChat()
                            }
                        }
                    }
                }

                fun sendMessage(text: String) {
                    val sessionId = currentSessionId ?: return
                    coroutineScope.launch {
                        val userMsgTime = System.currentTimeMillis()
                        val userMsg = ChatMessage("temp_${userMsgTime}", "user", text, userMsgTime)
                        messages = messages + userMsg
                        chatRepository.addMessage(sessionId, "user", text)

                        sessions = chatRepository.getSessions()
                        isGenerating = true

                        val apiKey = chatRepository.getSavedApiKey()
                        val proxyUrl = chatRepository.getSavedProxyUrl()
                        val model = chatRepository.getSavedModel()
                        val history = messages.dropLast(1)

                        val geminiRes = GeminiService.queryGemini(apiKey, proxyUrl, model, history, text, enableWebSearch)
                        isGenerating = false

                        chatRepository.addMessage(sessionId, "ai", geminiRes.text, geminiRes.sources)
                        messages = chatRepository.getMessages(sessionId)
                    }
                }

                fun retryLast() {
                    val lastUserMsg = messages.lastOrNull { it.sender == "user" }
                    if (lastUserMsg != null) {
                        messages = messages.dropLastWhile { it.id == messages.last().id }
                        sendMessage(lastUserMsg.text)
                    }
                }

                if (!isInitialized) {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                } else {
                    ModalNavigationDrawer(
                        drawerState = rememberDrawerState(initialValue = if (drawerOpen) DrawerValue.Open else DrawerValue.Closed),
                        drawerContent = {
                            ModalDrawerSheet {
                                SidebarDrawer(
                                    sessions = sessions,
                                    currentSessionId = currentSessionId,
                                    onNewChat = { createNewChat() },
                                    onSelectSession = { id ->
                                        loadSession(id)
                                        drawerOpen = false
                                        currentScreen = "chat"
                                    },
                                    onDeleteSession = { id -> deleteSession(id) },
                                    onOpenImageGen = {
                                        currentScreen = "image"
                                        drawerOpen = false
                                    },
                                    onOpenTasks = {
                                        currentScreen = "tasks"
                                        drawerOpen = false
                                    },
                                    onOpenSettings = {
                                        currentScreen = "settings"
                                        drawerOpen = false
                                    },
                                    onCloseDrawer = { drawerOpen = false }
                                )
                            }
                        },
                        gesturesEnabled = currentScreen == "chat"
                    ) {
                        when (currentScreen) {
                            "chat" -> {
                                ChatScreen(
                                    sessionId = currentSessionId,
                                    sessions = sessions,
                                    messages = messages,
                                    isGenerating = isGenerating,
                                    enableWebSearch = enableWebSearch,
                                    onToggleWebSearch = { enableWebSearch = it },
                                    onOpenDrawer = { drawerOpen = true },
                                    onNewChat = { createNewChat() },
                                    onSendMessage = { text -> sendMessage(text) },
                                    onRetryLast = { retryLast() }
                                )
                            }
                            "image" -> {
                                ImageGenScreen(onBack = { currentScreen = "chat" })
                            }
                            "tasks" -> {
                                TasksScreen(
                                    tasks = tasks,
                                    onBack = { currentScreen = "chat" },
                                    onAddTask = { title, cat, desc ->
                                        coroutineScope.launch {
                                            chatRepository.addTask(title, cat, desc)
                                            tasks = chatRepository.getTasks()
                                        }
                                    },
                                    onToggleTask = { task, completed ->
                                        coroutineScope.launch {
                                            chatRepository.updateTaskStatus(task.id, completed, task.title, task.category, task.description)
                                            tasks = chatRepository.getTasks()
                                        }
                                    },
                                    onDeleteTask = { id ->
                                        coroutineScope.launch {
                                            chatRepository.deleteTask(id)
                                            tasks = chatRepository.getTasks()
                                        }
                                    },
                                    onSolveWithAI = { taskPrompt ->
                                        currentScreen = "chat"
                                        sendMessage(taskPrompt)
                                    }
                                )
                            }
                            "settings" -> {
                                SettingsScreen(
                                    chatRepository = chatRepository,
                                    onBack = { currentScreen = "chat" }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}