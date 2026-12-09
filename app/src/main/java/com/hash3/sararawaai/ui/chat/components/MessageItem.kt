package com.hash3.sararawaai.ui.chat.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.hash3.sararawaai.data.ChatMessage
import com.hash3.sararawaai.data.MessageSender
import com.hash3.sararawaai.ui.theme.*

@Composable
fun MessageItem(
    message: ChatMessage,
    isDarkMode: Boolean,
    onRegenerate: () -> Unit,
    onSpeak: (String) -> Unit
) {
    val context = LocalContext.current
    val isUser = message.sender == MessageSender.USER
    val bubbleColor = if (isUser) {
        if (isDarkMode) UserBubbleDark else UserBubbleLight
    } else {
        if (isDarkMode) AiBubbleDark else AiBubbleLight
    }
    val textColor = if (isUser) Color.White else (if (isDarkMode) DarkText else LightText)
    val subtextColor = if (isDarkMode) DarkSubtext else LightSubtext

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(AccentPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(modifier = Modifier.widthIn(max = 290.dp)) {
            Card(
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = if (isUser) 18.dp else 4.dp,
                    bottomEnd = if (isUser) 4.dp else 18.dp
                ),
                colors = CardDefaults.cardColors(containerColor = bubbleColor)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Text content
                    Text(
                        text = message.content,
                        fontSize = 15.sp,
                        color = textColor,
                        lineHeight = 22.sp
                    )

                    // Generated Image Display
                    message.generatedImageUrl?.let { url ->
                        Spacer(modifier = Modifier.height(10.dp))
                        AsyncImage(
                            model = url,
                            contentDescription = "AI Generated Image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }

                    // Generated 10s Video Render / Display
                    if (message.isGenerating && message.videoRenderProgress != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isDarkMode) DarkBg else LightSurface)
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Rendering 10s AI Video...", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AccentPrimary)
                                Text("${message.videoRenderProgress}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = message.videoRenderProgress.toFloat() / 100f,
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                                color = AccentSecondary,
                                trackColor = if (isDarkMode) DarkSurface else LightCard
                            )
                        }
                    }

                    message.generatedVideoUrl?.let { vidUrl ->
                        Spacer(modifier = Modifier.height(10.dp))
                        VideoPlayerView(videoUrl = vidUrl)
                    }
                }
            }

            // Action Row for AI messages (Copy, Regenerate, Speak)
            if (!isUser && !message.isGenerating) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("AI Reply", message.content))
                            Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = subtextColor, modifier = Modifier.size(16.dp))
                    }

                    IconButton(
                        onClick = { onSpeak(message.content) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "Listen", tint = subtextColor, modifier = Modifier.size(16.dp))
                    }

                    IconButton(
                        onClick = onRegenerate,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Regenerate", tint = subtextColor, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
