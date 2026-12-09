package com.hash3.gumakaai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hash3.gumakaai.data.ChatRepository
import com.hash3.gumakaai.data.ChatMessage
import com.hash3.gumakaai.data.ChatThread
import kotlinx.coroutines.launch

sealed class Screen {
    object Chat : Screen()
    object Auth : Screen()
    object Settings : Screen()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GumakaApp() {
    val context = LocalContext.current
    val repo = remember { ChatRepository(context) }
    val scope = rememberCoroutineScope()

    var currentScreen by remember { mutableStateOf<Screen>(Screen.Chat) }
    var token by remember { mutableStateOf(repo.getStoredToken()) }
    var isGuest by remember { mutableStateOf(repo.isGuestMode()) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    var threads by remember { mutableStateOf<List<ChatThread>>(emptyList()) }
    var currentThreadId by remember { mutableStateOf<String?>(null) }
    var currentThreadTitle by remember { mutableStateOf("New Chat") }

    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var inputPrompt by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }

    fun loadThreads() {
        scope.launch {
            threads = repo.listThreads(token)
            if (threads.isNotEmpty() && currentThreadId == null) {
                currentThreadId = threads.first().id
                currentThreadTitle = threads.first().title
            } else if (threads.isEmpty()) {
                currentThreadId = "default_1"
                currentThreadTitle = "Gumaka Assistant"
                messages = listOf(
                    ChatMessage("m1", "Hello! I am Gumaka AI. Ask me anything or try out sample prompts below.", false, System.currentTimeMillis())
                )
            }
        }
    }

    LaunchedEffect(token) {
        loadThreads()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(300.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Gumaka AI", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = if (isGuest) "Guest Mode" else "Signed In",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    label = { Text("New Chat") },
                    selected = false,
                    onClick = {
                        scope.launch {
                            val newId = repo.createThread(token, "New Conversation")
                            currentThreadId = newId
                            currentThreadTitle = "New Conversation"
                            messages = listOf(
                                ChatMessage("m_init", "Started a new conversation with Gumaka AI. What's on your mind?", false, System.currentTimeMillis())
                            )
                            drawerState.close()
                        }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                Text(
                    text = "Recent Conversations",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(threads) { item ->
                        NavigationDrawerItem(
                            icon = { Icon(Icons.Default.Edit, contentDescription = null) },
                            label = { Text(item.title, maxLines = 1) },
                            selected = item.id == currentThreadId,
                            onClick = {
                                currentThreadId = item.id
                                currentThreadTitle = item.title
                                messages = listOf(
                                    ChatMessage("m_load_${item.id}", "Resumed chat: ${item.title}", false, System.currentTimeMillis())
                                )
                                scope.launch { drawerState.close() }
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                }

                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                NavigationDrawerItem(
                    icon = { Icon(if (isGuest) Icons.Default.Person else Icons.Default.ExitToApp, contentDescription = null) },
                    label = { Text(if (isGuest) "Register / Sign In" else "Sign Out") },
                    selected = false,
                    onClick = {
                        scope.launch {
                            drawerState.close()
                            if (isGuest) {
                                currentScreen = Screen.Auth
                            } else {
                                repo.saveToken(null)
                                repo.setGuestMode(true)
                                token = null
                                isGuest = true
                                currentScreen = Screen.Chat
                            }
                        }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text("Settings") },
                    selected = currentScreen is Screen.Settings,
                    onClick = {
                        scope.launch {
                            drawerState.close()
                            currentScreen = Screen.Settings
                        }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    ) { 
        when (currentScreen) {
            is Screen.Auth -> {
                AuthScreen(
                    onBack = { currentScreen = Screen.Chat },
                    onSuccess = { newToken ->
                        token = newToken
                        isGuest = false
                        repo.saveToken(newToken)
                        repo.setGuestMode(false)
                        currentScreen = Screen.Chat
                        loadThreads()
                    },
                    onContinueAsGuest = {
                        repo.setGuestMode(true)
                        token = null
                        isGuest = true
                        currentScreen = Screen.Chat
                    }
                )
            }
            is Screen.Settings -> {
                SettingsScreen(
                    isGuest = isGuest,
                    onBack = { currentScreen = Screen.Chat },
                    onAuthClick = { currentScreen = Screen.Auth }
                )
            }
            is Screen.Chat -> {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(currentThreadTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                }
                            },
                            navigationIcon = {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(Icons.Default.Menu, contentDescription = "Menu")
                                }
                            },
                            actions = {
                                if (isGuest) {
                                    TextButton(onClick = { currentScreen = Screen.Auth }) {
                                        Text("Sign In", fontWeight = FontWeight.Bold)
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                        )
                    },
                    bottomBar = {
                        Surface(
                            tonalElevation = 3.dp,
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                if (messages.isEmpty() || messages.size <= 1) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        SuggestionChip(
                                            onClick = { inputPrompt = "Write a Kotlin code snippet" },
                                            label = { Text("💻 Kotlin code") }
                                        )
                                        SuggestionChip(
                                            onClick = { inputPrompt = "Tell me a programming joke" },
                                            label = { Text("😂 Joke") }
                                        )
                                        SuggestionChip(
                                            onClick = { inputPrompt = "What can Gumaka AI do?" },
                                            label = { Text("✨ Capabilities") }
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = inputPrompt,
                                        onValueChange = { inputPrompt = it },
                                        placeholder = { Text("Ask Gumaka AI...") },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 52.dp, max = 120.dp),
                                        shape = RoundedCornerShape(26.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(
                                        onClick = {
                                            if (inputPrompt.isNotBlank() && !isGenerating) {
                                                val userMsgText = inputPrompt.trim()
                                                inputPrompt = ""
                                                val userMsg = ChatMessage("msg_${System.currentTimeMillis()}", userMsgText, true, System.currentTimeMillis())
                                                messages = messages + userMsg
                                                isGenerating = true

                                                scope.launch {
                                                    val aiReplyText = repo.generateAiResponse(userMsgText)
                                                    val aiMsg = ChatMessage("msg_ai_${System.currentTimeMillis()}", aiReplyText, false, System.currentTimeMillis())
                                                    messages = messages + aiMsg
                                                    isGenerating = false
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                                        enabled = inputPrompt.isNotBlank() && !isGenerating
                                    ) {
                                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    val listState = rememberLazyListState()
                    LaunchedEffect(messages.size, isGenerating) {
                        if (messages.isNotEmpty()) {
                            listState.animateScrollToItem(messages.size - 1)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        if (messages.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Star,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Hello, I am Gumaka AI",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Ask me questions, write essays, generate code, or explore ideas together in blue harmony.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        } else {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(vertical = 16.dp)
                            ) {
                                items(messages) { item ->
                                    ChatBubble(msg = item)
                                }
                                if (isGenerating) {
                                    item {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Gumaka AI is thinking...", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(msg: ChatMessage) {
    val isUser = msg.isUser
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Text(
                text = msg.text,
                modifier = Modifier.padding(12.dp),
                color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 15.sp
            )
        }

        if (isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(MaterialTheme.colorScheme.secondary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
    }
}
