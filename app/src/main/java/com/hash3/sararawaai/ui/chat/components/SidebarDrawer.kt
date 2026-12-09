package com.hash3.sararawaai.ui.chat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hash3.sararawaai.data.AppMode
import com.hash3.sararawaai.data.ChatSession
import com.hash3.sararawaai.data.UserQuota
import com.hash3.sararawaai.ui.theme.*

@Composable
fun SidebarDrawer(
    isDarkMode: Boolean,
    userEmail: String?,
    activeSessionId: String?,
    sessions: List<ChatSession>,
    currentMode: AppMode,
    userQuota: UserQuota,
    apiKey: String,
    onSaveApiKey: (String) -> Unit,
    onNewChatClick: () -> Unit,
    onSelectSession: (String) -> Unit,
    onDeleteSession: (String) -> Unit,
    onModeSwitch: (AppMode) -> Unit,
    onToggleDarkMode: () -> Unit,
    onLogout: () -> Unit
) {
    val bg = if (isDarkMode) DarkBg else LightBg
    val cardBg = if (isDarkMode) DarkCard else LightCard
    val textColor = if (isDarkMode) DarkText else LightText
    val subtextColor = if (isDarkMode) DarkSubtext else LightSubtext

    var showSettingsDialog by remember { mutableStateOf(false) }
    var keyInput by remember { mutableStateOf(apiKey) }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(290.dp)
            .background(bg)
            .padding(16.dp)
    ) {
        // Header Brand & Settings Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AccentPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "SARARAWA",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = textColor
                )
            }
            IconButton(onClick = { showSettingsDialog = true }) {
                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = textColor)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // New Chat Button
        Button(
            onClick = onNewChatClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("New Conversation", fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Quick Mode Switches
        Text("CREATIVE TOOLS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = subtextColor)
        Spacer(modifier = Modifier.height(8.dp))

        ModeChip(
            title = "Text Chat AI",
            icon = Icons.Default.ChatBubbleOutline,
            isSelected = currentMode == AppMode.CHAT,
            isDarkMode = isDarkMode,
            onClick = { onModeSwitch(AppMode.CHAT) }
        )
        ModeChip(
            title = "Image Studio",
            icon = Icons.Default.Image,
            isSelected = currentMode == AppMode.IMAGE_GEN,
            isDarkMode = isDarkMode,
            onClick = { onModeSwitch(AppMode.IMAGE_GEN) }
        )
        ModeChip(
            title = "10s Video Generator",
            icon = Icons.Default.Videocam,
            isSelected = currentMode == AppMode.VIDEO_10S,
            isDarkMode = isDarkMode,
            onClick = { onModeSwitch(AppMode.VIDEO_10S) }
        )

        Spacer(modifier = Modifier.height(20.dp))
        Text("RECENT CHATS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = subtextColor)
        Spacer(modifier = Modifier.height(8.dp))

        // Chat history list
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(sessions, key = { it.id }) { session ->
                val isSelected = session.id == activeSessionId
                val itemBg = if (isSelected) {
                    if (isDarkMode) DarkSurface else LightSurface
                } else Color.Transparent

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(itemBg)
                        .clickable { onSelectSession(session.id) }
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val icon = when(session.mode) {
                        AppMode.CHAT -> Icons.Default.ChatBubbleOutline
                        AppMode.IMAGE_GEN -> Icons.Default.Image
                        AppMode.VIDEO_10S -> Icons.Default.Videocam
                    }
                    Icon(icon, contentDescription = null, tint = if (isSelected) AccentPrimary else subtextColor, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = session.title,
                        color = textColor,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { onDeleteSession(session.id) },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = subtextColor, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        Divider(color = if (isDarkMode) DarkSurface else LightSurface)
        Spacer(modifier = Modifier.height(12.dp))

        // Usage Quota Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Credits Remaining", fontSize = 12.sp, color = subtextColor)
                    Text("${userQuota.remainingCredits}/${userQuota.dailyLimit}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AccentPrimary)
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = userQuota.remainingCredits.toFloat() / userQuota.dailyLimit,
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                    color = AccentPrimary,
                    trackColor = if (isDarkMode) DarkSurface else LightSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Footer: Dark Mode Toggle & Logout
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onToggleDarkMode) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Toggle Theme",
                        tint = textColor
                    )
                }
                Text(
                    text = if (isDarkMode) "Dark" else "Light",
                    fontSize = 13.sp,
                    color = textColor
                )
            }

            IconButton(onClick = onLogout) {
                Icon(Icons.Default.Logout, contentDescription = "Logout", tint = ErrorRed)
            }
        }
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("AI Model Settings", color = textColor, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Enter your OpenAI / OpenRouter API Key for live AI responses (optional):", fontSize = 13.sp, color = subtextColor)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = keyInput,
                        onValueChange = { keyInput = it },
                        label = { Text("API Key") },
                        placeholder = { Text("sk-...") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveApiKey(keyInput)
                        showSettingsDialog = false
                    }
                ) {
                    Text("Save Key")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("Cancel")
                }
            },
            containerColor = cardBg
        )
    }
}

@Composable
private fun ModeChip(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    isDarkMode: Boolean,
    onClick: () -> Unit
) {
    val bg = if (isSelected) AccentPrimary.copy(alpha = 0.15f) else Color.Transparent
    val contentColor = if (isSelected) AccentPrimary else (if (isDarkMode) DarkText else LightText)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = title, fontSize = 14.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = contentColor)
    }
}
