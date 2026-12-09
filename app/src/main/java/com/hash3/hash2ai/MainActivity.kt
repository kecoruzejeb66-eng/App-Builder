package com.hash3.hash2ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hash3.hash2ai.ui.components.DrawerContent
import com.hash3.hash2ai.ui.screens.ChatScreen
import com.hash3.hash2ai.ui.screens.SettingsScreen
import com.hash3.hash2ai.ui.theme.Hash2AiTheme
import com.hash3.hash2ai.viewmodel.ChatViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Hash2AiTheme(darkTheme = true) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Hash2AiAppRoot()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Hash2AiAppRoot() {
    val navController = rememberNavController()
    val chatViewModel = viewModel<ChatViewModel>()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    val sessions by chatViewModel.sessions.collectAsState()
    val currentSession by chatViewModel.currentSession.collectAsState()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerContent(
                sessions = sessions,
                currentSessionId = currentSession?.id,
                onNewChat = {
                    chatViewModel.createNewChat()
                    coroutineScope.launch { drawerState.close() }
                    navController.navigate("chat") {
                        popUpTo("chat") { inclusive = true }
                    }
                },
                onSelectSession = { session ->
                    chatViewModel.selectSession(session)
                    coroutineScope.launch { drawerState.close() }
                    navController.navigate("chat") {
                        popUpTo("chat") { inclusive = true }
                    }
                },
                onOpenSettings = {
                    coroutineScope.launch { drawerState.close() }
                    navController.navigate("settings")
                }
            )
        }
    ) {
        NavHost(
            navController = navController,
            startDestination = "chat"
        ) {
            composable("chat") {
                ChatScreen(
                    viewModel = chatViewModel,
                    onOpenDrawer = {
                        coroutineScope.launch { drawerState.open() }
                    },
                    onOpenSettings = {
                        navController.navigate("settings")
                    }
                )
            }
            composable("settings") {
                SettingsScreen(
                    viewModel = chatViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
