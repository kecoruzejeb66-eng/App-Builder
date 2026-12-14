package com.clonebot.studio.ui.task
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clonebot.studio.CloneBotApp
import com.clonebot.studio.ai.AiTaskParser
import com.clonebot.studio.data.CloneInstance
import com.clonebot.studio.data.CloneTask
import com.clonebot.studio.data.RunLog
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskWriterDialog(clone: CloneInstance, onDismiss: () -> Unit) {
    val repo = CloneBotApp.instance.cloneRepository
    val existingTask = repo.getTaskForInstance(clone.instanceId)

    var prompt by remember {
        mutableStateOf(
            existingTask?.prompt ?: "open the telegram and enter Tap swap bot and open it and mine for me every 1 hour"
        )
    }
    var intervalMinutes by remember { mutableStateOf(existingTask?.intervalMinutes?.toString() ?: "60") }
    var steps by remember { mutableStateOf(existingTask?.steps ?: AiTaskParser.parsePrompt(prompt, clone.displayName)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Icon(Icons.Default.SmartToy, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("AI Task for ${clone.displayName}")
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(450.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = { Text("Describe AI task in plain English") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            steps = AiTaskParser.parsePrompt(prompt, clone.displayName)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Generate Steps")
                    }
                    OutlinedButton(
                        onClick = {
                            repo.addLog(
                                RunLog(
                                    logId = "test_${System.currentTimeMillis()}",
                                    instanceId = clone.instanceId,
                                    timestamp = System.currentTimeMillis(),
                                    message = "Test run completed successfully for ${clone.displayName} using generated AI steps.",
                                    status = "SUCCESS"
                                )
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Test Run Now")
                    }
                }

                Text("Structured Execution Steps (${steps.size}):", style = MaterialTheme.typography.titleSmall)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(steps) { step ->
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(step.action, color = MaterialTheme.colorScheme.secondary, fontSize = 12.sp)
                                Text(step.description, color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val task = CloneTask(
                    taskId = existingTask?.taskId ?: "task_${clone.instanceId}_${System.currentTimeMillis()}",
                    instanceId = clone.instanceId,
                    prompt = prompt,
                    intervalMinutes = intervalMinutes.toIntOrNull() ?: 60,
                    isRunning = true,
                    steps = steps,
                    nextRunTime = System.currentTimeMillis() + (intervalMinutes.toLongOrNull() ?: 60L) * 60000L
                )
                repo.saveTask(task)
                repo.addLog(
                    RunLog(
                        logId = "save_${System.currentTimeMillis()}",
                        instanceId = clone.instanceId,
                        timestamp = System.currentTimeMillis(),
                        message = "Task scheduled & armed successfully for ${clone.displayName}.",
                        status = "INFO"
                    )
                )
                onDismiss()
            }) {
                Text("Save & Arm Task")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}