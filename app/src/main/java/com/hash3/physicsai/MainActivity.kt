package com.hash3.physicsai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hash3.physicsai.ui.MainViewModel
import com.hash3.physicsai.ui.chat.ChatScreen
import com.hash3.physicsai.ui.components.SidebarDrawer
import com.hash3.physicsai.ui.imagegen.ImageGenScreen
import com.hash3.physicsai.ui.settings.SettingsScreen
import com.hash3.physicsai.ui.tasks.TasksScreen
import com.hash3.physicsai.ui.theme.PhysicsAITheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PhysicsAITheme {
                val navController = rememberNavController()
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val coroutineScope = rememberCoroutineScope()

                val sessions by viewModel.sessions.collectAsState()
                val currentSessionId by viewModel.currentSessionId.collectAsState()
                val messages by viewModel.currentMessages.collectAsState()
                val isGenerating by viewModel.isGenerating.collectAsState()
                val errorMessage by viewModel.errorMessage.collectAsState()
                val tasks by viewModel.tasks.collectAsState()
                val apiKey by viewModel.apiKey.collectAsState()
                val proxyUrl by viewModel.proxyUrl.collectAsState()
                val modelName by viewModel.modelName.collectAsState()

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet {
                            SidebarDrawer(
                                sessions = sessions,
                                currentSessionId = currentSessionId,
                                onNewChat = {
                                    viewModel.createNewSession("New Chat")
                                },
                                onSelectSession = { sessionId ->
                                    viewModel.selectSession(sessionId)
                                },
                                onDeleteSession = { sessionId ->
                                    viewModel.deleteSession(sessionId)
                                },
                                onOpenImageGen = {
                                    navController.navigate("imagegen")
                                },
                                onOpenTasks = {
                                    navController.navigate("tasks")
                                },
                                onOpenSettings = {
                                    navController.navigate("settings")
                                },
                                onClose = {
                                    coroutineScope.launch { drawerState.close() }
                                }
                            )
                        }
                    }
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = "chat"
                    ) {
                        composable("chat") {
                            ChatScreen(
                                messages = messages,
                                isGenerating = isGenerating,
                                errorMessage = errorMessage,
                                currentModel = modelName,
                                onOpenDrawer = {
                                    coroutineScope.launch { drawerState.open() }
                                },
                                onSendMessage = { prompt, webSearch ->
                                    viewModel.sendMessage(prompt, webSearch)
                                },
                                onRegenerate = {
                                    viewModel.regenerateLastResponse()
                                },
                                onNewChat = {
                                    viewModel.createNewSession("New Chat")
                                }
                            )
                        }
                        composable("imagegen") {
                            ImageGenScreen(
                                apiKey = apiKey,
                                proxyUrl = proxyUrl,
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable("tasks") {
                            TasksScreen(
                                tasks = tasks,
                                apiKey = apiKey,
                                proxyUrl = proxyUrl,
                                onAddTask = { title ->
                                    viewModel.addTask(title)
                                },
                                onUpdateTask = { task ->
                                    viewModel.updateTask(task)
                                },
                                onDeleteTask = { task ->
                                    viewModel.deleteTask(task)
                                },
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable("settings") {
                            SettingsScreen(
                                currentApiKey = apiKey,
                                currentProxyUrl = proxyUrl,
                                currentModel = modelName,
                                onSaveApiKey = { key ->
                                    viewModel.saveApiKey(key)
                                },
                                onSaveProxyUrl = { url ->
                                    viewModel.saveProxyUrl(url)
                                },
                                onSaveModel = { model ->
                                    viewModel.saveModel(model)
                                },
                                onClearHistory = {
                                    viewModel.clearAllHistory()
                                },
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}