package com.hash3.sararawaai.ui.chat

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hash3.sararawaai.data.AttachmentFile
import com.hash3.sararawaai.ui.chat.components.*
import com.hash3.sararawaai.ui.theme.*
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(viewModel: ChatViewModel) {
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val userEmail by viewModel.currentUserEmail.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val activeSessionId by viewModel.activeSessionId.collectAsState()
    val messages by viewModel.messages.collectAsState()
    val currentMode by viewModel.currentMode.collectAsState()
    val attachments by viewModel.attachedFiles.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val userQuota by viewModel.userQuota.collectAsState()
    val apiKey by viewModel.apiKey.collectAsState()

    var inputText by remember { mutableStateOf("") }
    var showVoiceModal by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val file = AttachmentFile(
                id = UUID.randomUUID().toString(),
                name = it.lastPathSegment ?: "Attached File",
                mimeType = "document/*",
                sizeFormatted = "1.2 MB",
                uriString = it.toString()
            )
            viewModel.addAttachment(file)
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val bg = if (isDarkMode) DarkBg else LightBg
    val textColor = if (isDarkMode) DarkText else LightText

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                SidebarDrawer(
                    isDarkMode = isDarkMode,
                    userEmail = userEmail,
                    activeSessionId = activeSessionId,
                    sessions = sessions,
                    currentMode = currentMode,
                    userQuota = userQuota,
                    apiKey = apiKey,
                    onSaveApiKey = { viewModel.saveApiKey(it) },
                    onNewChatClick = {
                        viewModel.createNewSession()
                        coroutineScope.launch { drawerState.close() }
                    },
                    onSelectSession = {
                        viewModel.selectSession(it)
                        coroutineScope.launch { drawerState.close() }
                    },
                    onDeleteSession = { viewModel.deleteSession(it) },
                    onModeSwitch = {
                        viewModel.createNewSession(mode = it)
                        coroutineScope.launch { drawerState.close() }
                    },
                    onToggleDarkMode = { viewModel.toggleDarkMode() },
                    onLogout = { viewModel.logout() }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        val titleText = when(currentMode) {
                            com.hash3.sararawaai.data.AppMode.CHAT -> "SARARAWA AI Chat"
                            com.hash3.sararawaai.data.AppMode.IMAGE_GEN -> "SARARAWA Image Studio"
                            com.hash3.sararawaai.data.AppMode.VIDEO_10S -> "10s Video Creator"
                        }
                        Text(titleText, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor)
                    },
                    navigationIcon = {
                        IconButton(onClick = { coroutineScope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Open Drawer", tint = textColor)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = bg)
                )
            },
            containerColor = bg
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Message Feed
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            MessageItem(
                                message = msg,
                                isDarkMode = isDarkMode,
                                onRegenerate = { viewModel.sendMessage(msg.content) },
                                onSpeak = { viewModel.speakText(it) }
                            )
                        }
                    }

                    // Sticky Bottom Prompt Bar
                    PromptInputBar(
                        isDarkMode = isDarkMode,
                        text = inputText,
                        onTextChange = { inputText = it },
                        currentMode = currentMode,
                        onModeChange = { viewModel.currentMode.value = it },
                        attachments = attachments,
                        onAttachClick = { filePickerLauncher.launch("*/*") },
                        onRemoveAttachment = { viewModel.removeAttachment(it) },
                        onVoiceClick = { showVoiceModal = true },
                        onSendClick = {
                            viewModel.sendMessage(inputText)
                            inputText = ""
                        },
                        isGenerating = isGenerating
                    )
                }

                if (showVoiceModal) {
                    VoiceRecorderModal(
                        isDarkMode = isDarkMode,
                        onCancel = { showVoiceModal = false },
                        onFinish = { spokenText ->
                            showVoiceModal = false
                            inputText = spokenText
                        }
                    )
                }
            }
        }
    }
}
