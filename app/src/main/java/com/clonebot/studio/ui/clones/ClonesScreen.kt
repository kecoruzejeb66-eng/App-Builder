package com.clonebot.studio.ui.clones
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*\nimport androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clonebot.studio.CloneBotApp
import com.clonebot.studio.data.CloneInstance
import com.clonebot.studio.data.CloneTask
import com.clonebot.studio.ui.sandbox.SandboxActivityDialog
import com.clonebot.studio.ui.task.TaskWriterDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClonesScreen(modifier: Modifier = Modifier) {
    val repo = CloneBotApp.instance.cloneRepository
    val clones by repo.clones.collectAsState()
    val tasks by repo.tasks.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedCloneForSandbox by remember { mutableStateOf<CloneInstance?>(null) }
    var selectedCloneForTask by remember { mutableStateOf<CloneInstance?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Gradient Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF6200EE), Color(0xFF3700B3))
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "CloneBot Studio",
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge
                        );
                        Text(
                            text = "Isolated App Instances & AI Bots",
                            color = Color.LightGray,
                            fontSize = 14.sp
                        )
                    }
                    FloatingActionButton(
                        onClick = { showAddDialog = true },
                        containerColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Clone", tint = Color.Black)
                    }
                }
            }

            if (clones.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No cloned apps yet. Tap '+' to add one!", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(clones) { clone ->
                        val task = tasks.find { it.instanceId == clone.instanceId }
                        CloneCard(
                            clone = clone,
                            task = task,
                            onOpenApp = { selectedCloneForSandbox = clone },
                            onAiTask = { selectedCloneForTask = clone },
                            onToggleRun = { if (task != null) repo.toggleTaskRunning(task.taskId) },
                            onDelete = { repo.deleteClone(clone.instanceId) }
                        )
                    }
                }
            }
        }

        if (showAddDialog) {
            AddCloneDialog(onDismiss = { showAddDialog = false }, onAdd = { template, name, badge, acc, qty ->
                repo.addClone(template, name, badge, acc, qty)
                showAddDialog = false
            })
        }

        selectedCloneForSandbox?.let {
            SandboxActivityDialog(clone = it, onDismiss = { selectedCloneForSandbox = null })
        }

        selectedCloneForTask?.let {
            TaskWriterDialog(clone = it, onDismiss = { selectedCloneForTask = null })
        }
    }
}

@Composable
fun CloneCard(
    clone: CloneInstance,
    task: CloneTask?,
    onOpenApp: () -> Unit,
    onAiTask: () -> Unit,
    onToggleRun: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(clone.badge, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(clone.displayName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(clone.accountName, fontSize = 12.sp, color = Color.Gray)
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("Isolated DB: ${clone.dbPath}", fontSize = 11.sp, color = Color.DarkGray)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isRunning = task?.isRunning == true
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isRunning) Color(0xFF2E7D32).copy(alpha = 0.2f) else Color(0xFF424242)
                ) {
                    Text(
                        text = if (isRunning) "AI Running (Every ${task?.intervalMinutes ?: 60}m)" else "Idle / Stopped",
                        color = if (isRunning) Color(0xFF81C784) else Color.LightGray,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Switch(
                    checked = isRunning,
                    onCheckedChange = { onToggleRun() }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenApp,
                    modifier = Modifier.weight(1.0f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Open", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Open App")
                }
                OutlinedButton(
                    onClick = onAiTask,
                    modifier = Modifier.weight(1.0f)
                ) {
                    Icon(Icons.Default.SmartToy, contentDescription = "AI Task", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("AI Task")
                }
            }
        }
    }
}

@Composable
fun AddCloneDialog(onDismiss: () -> Unit, onAdd: (String, String, String, String, Int) -> Unit) {
    var template by remember { mutableStateOf("telegram") }
    var displayName by remember { mutableStateOf("Telegram") }
    var badge by remember { mutableStateOf("TG") }
    var accountName by remember { mutableStateOf("Alt Account") }
    var quantity by remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add / Clone App") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("App Display Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = badge,
                    onValueChange = { badge = it },
                    label = { Text("Short Badge (e.g. TG, WA)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = accountName,
                    onValueChange = { accountName = it },
                    label = { Text("Account Label / Owner") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Clone Multiplier / Quantity (1-20)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val qty = quantity.toIntOrNull() ?: 1
                onAdd(template, displayName, badge, accountName, qty)
            }) {
                Text("Create Clones")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}