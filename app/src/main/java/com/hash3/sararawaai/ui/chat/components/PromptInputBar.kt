package com.hash3.sararawaai.ui.chat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hash3.sararawaai.data.AppMode
import com.hash3.sararawaai.data.AttachmentFile
import com.hash3.sararawaai.ui.theme.*

@Composable
fun PromptInputBar(
    isDarkMode: Boolean,
    text: String,
    onTextChange: (String) -> Unit,
    currentMode: AppMode,
    onModeChange: (AppMode) -> Unit,
    attachments: List<AttachmentFile>,
    onAttachClick: () -> Unit,
    onRemoveAttachment: (String) -> Unit,
    onVoiceClick: () -> Unit,
    onSendClick: () -> Unit,
    isGenerating: Boolean
) {
    val cardBg = if (isDarkMode) DarkCard else LightCard
    val textColor = if (isDarkMode) DarkText else LightText
    val subtextColor = if (isDarkMode) DarkSubtext else LightSubtext

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.Transparent
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Attachment Chips Row
            if (attachments.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(attachments) { file ->
                        InputAttachmentChip(
                            file = file,
                            isDarkMode = isDarkMode,
                            onRemove = { onRemoveAttachment(file.id) }
                        )
                    }
                }
            }

            // Mode Selector Pill Tabs
            Row(
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isDarkMode) DarkSurface else LightSurface)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ModeTabItem("Chat", currentMode == AppMode.CHAT) { onModeChange(AppMode.CHAT) }
                ModeTabItem("Image", currentMode == AppMode.IMAGE_GEN) { onModeChange(AppMode.IMAGE_GEN) }
                ModeTabItem("10s Video", currentMode == AppMode.VIDEO_10S) { onModeChange(AppMode.VIDEO_10S) }
            }

            // Main Prompt Card Input
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Attachment Plus Button
                    IconButton(onClick = onAttachClick) {
                        Icon(Icons.Default.AddCircleOutline, contentDescription = "Attach File", tint = AccentPrimary)
                    }

                    // Text Field
                    TextField(
                        value = text,
                        onValueChange = onTextChange,
                        placeholder = {
                            val hint = when(currentMode) {
                                AppMode.CHAT -> "Ask SARARAWA AI anything..."
                                AppMode.IMAGE_GEN -> "Describe the image you want to generate..."
                                AppMode.VIDEO_10S -> "Describe a 10-second video scene..."
                            }
                            Text(hint, color = subtextColor, fontSize = 14.sp)
                        },
                        modifier = Modifier.weight(1f),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor
                        ),
                        maxLines = 4
                    )

                    // Voice Recording Button
                    IconButton(onClick = onVoiceClick) {
                        Icon(Icons.Default.Mic, contentDescription = "Voice Input", tint = AccentSecondary)
                    }

                    // Send Button
                    IconButton(
                        onClick = onSendClick,
                        enabled = (text.isNotBlank() || attachments.isNotEmpty()) && !isGenerating,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if ((text.isNotBlank() || attachments.isNotEmpty()) && !isGenerating)
                                    AccentPrimary else if (isDarkMode) DarkSurface else LightSurface
                            )
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(
                                Icons.Default.Send,
                                contentDescription = "Send",
                                tint = if (text.isNotBlank() || attachments.isNotEmpty()) Color.White else subtextColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeTabItem(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) AccentPrimary else Color.Transparent
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color.White else Color.Gray,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun InputAttachmentChip(
    file: AttachmentFile,
    isDarkMode: Boolean,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isDarkMode) DarkSurface else LightSurface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.InsertDriveFile, contentDescription = null, modifier = Modifier.size(16.dp), tint = AccentPrimary)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = file.name,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (isDarkMode) DarkText else LightText
            )
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(onClick = onRemove, modifier = Modifier.size(20.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(14.dp))
            }
        }
    }
}
