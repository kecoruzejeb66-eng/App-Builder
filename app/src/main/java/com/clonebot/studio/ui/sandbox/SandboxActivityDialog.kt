package com.clonebot.studio.ui.sandbox
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clonebot.studio.CloneBotApp
import com.clonebot.studio.data.CloneInstance
import com.clonebot.studio.data.RunLog

@Composable
fun SandboxActivityDialog(clone: CloneInstance, onDismiss: () -> Unit) {
    val repo = CloneBotApp.instance.cloneRepository
    var isRunningAi by remember { mutableStateOf(true) }
    var stepCounter by remember { mutableIntStateOf(3) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(clone.displayName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text("Isolated DB: ${clone.dbPath}", fontSize = 11.sp, color = Color.Gray)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                // Floating Overlay Control Pill Simulation inside Sandbox
                Card(
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (isRunningAi) "AI Running - Step $stepCounter/6" else "Manual Takeover / Paused",
                            color = Color.White,
                            fontSize = 13.sp
                        );
                        IconButton(
                            onClick = { isRunningAi = !isRunningAi },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (isRunningAi) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Pause/Resume",
                                tint = Color.White
                            )
                        }
                    }
                }

                // Simulated App Content Screen
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF121212))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        alignment = Alignment.CenterHorizontally
                    ) {
                        Text(clone.badge, fontSize = 48.sp, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Simulated Screen for ${clone.displayName}", color = Color.White, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Account: ${clone.accountName}", color = Color.Gray, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (isRunningAi) "[AI Automation Active: Tapping Tap Swap Bot & Mining Tokens...]" else "[Manual Interactive Mode: Tap screen or use app controls]",
                            color = if (isRunningAi) Color(0xFF81C784) else Color(0xFFFFB74D),
                            fontSize = 12.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }

                // Bottom Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            repo.addLog(
                                RunLog(
                                    logId = "manual_${System.currentTimeMillis()}",
                                    instanceId = clone.instanceId,
                                    timestamp = System.currentTimeMillis(),
                                    message = "Manual action performed in ${clone.displayName} sandbox.",
                                    status = "SUCCESS"
                                )
                            )
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text("Manual Action", color = Color.Black)
                    }
                    Button(
                        onClick = {
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                    ) {
                        Text("Stop & Exit", color = Color.White)
                    }
                }
            }
        }
    }
}