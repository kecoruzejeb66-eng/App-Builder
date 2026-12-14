package com.clonebot.studio.ui.schedules
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clonebot.studio.CloneBotApp

@Composable
fun SchedulesScreen(modifier: Modifier = Modifier) {
    val repo = CloneBotApp.instance.cloneRepository
    val tasks by repo.tasks.collectAsState()
    val clones by repo.clones.collectAsState()

    Column(modifier = modifier.fillMaxSize()) {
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
            Column {
                Text("Active Schedules", color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text("Automated AI task loops & trigger intervals", color = Color.LightGray, fontSize = 14.sp)
            }
        }

        if (tasks.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No active schedules.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(tasks) { task ->
                    val clone = clones.find { it.instanceId == task.instanceId }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(clone?.displayName ?: task.instanceId, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (task.isRunning) Color(0xFF2E7D32).copy(alpha = 0.2f) else Color(0xFF424242)
                                ) {
                                    Text(
                                        text = if (task.isRunning) "ARMED" else "STOPPED",
                                        color = if (task.isRunning) Color(0xFF81C784) else Color.LightGray,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Prompt: ${task.prompt}", fontSize = 13.sp, color = Color.LightGray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Runs every ${task.intervalMinutes} minutes", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }
        }
    }
}