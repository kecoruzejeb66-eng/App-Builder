package com.hash3.physicsai.ui.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.hash3.physicsai.data.GeminiService
import com.hash3.physicsai.data.TaskEntity
import com.hash3.physicsai.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    tasks: List<TaskEntity>,
    apiKey: String,
    proxyUrl: String,
    onAddTask: (String) -> Unit,
    onUpdateTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onBack: () -> Unit
) {
    var newTaskTitle by remember { mutableStateOf("") }
    var isAiBreakingDown by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val geminiService = remember { GeminiService() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Physics Tasks & AI Breakdown", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextCharcoal)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
            )
        },
        containerColor = PureWhite
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newTaskTitle,
                    onValueChange = { newTaskTitle = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Add study task or experiment...") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldGreen,
                        cursorColor = EmeraldGreen
                    )
                )

                Button(
                    onClick = {
                        if (newTaskTitle.isNotBlank()) {
                            onAddTask(newTaskTitle)
                            newTaskTitle = ""
                        }
                    },
                    modifier = Modifier.height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add", tint = PureWhite)
                }
            }

            Button(
                onClick = {
                    if (!isAiBreakingDown && tasks.isNotEmpty()) {
                        isAiBreakingDown = true
                        scope.launch {
                            try {
                                val uncompleted = tasks.filter { !it.isCompleted }.joinToString(", ") { it.title }
                                if (uncompleted.isNotBlank()) {
                                    val response = geminiService.generateContent(
                                        apiKey = apiKey,
                                        proxyUrl = proxyUrl,
                                        modelName = "gemini-3.8-flash",
                                        history = emptyList(),
                                        prompt = "Break down these physics study tasks into 3 actionable subtasks each: $uncompleted",
                                        enableWebSearch = false
                                    )
                                    val lines = response.text.split("\n")
                                    for (line in lines) {
                                        val cleaned = line.trim().removePrefix("-").removePrefix("*").trim()
                                        if (cleaned.length > 5 && (cleaned.startsWith("1") || cleaned.startsWith("2") || cleaned.startsWith("3") || cleaned.contains(":"))) {
                                            onAddTask(cleaned)
                                        }
                                    }
                                }
                            } catch (e: Exception) {
                                // Ignore or handle errors safely
                            } finally {
                                isAiBreakingDown = false
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldLight),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (isAiBreakingDown) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = EmeraldGreen, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AI Breaking Down Tasks...", color = EmeraldGreenDark, fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = EmeraldGreenDark)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AI Break Down Tasks", color = EmeraldGreenDark, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Your Tasks (${tasks.size})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tasks) { task ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceGray
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Checkbox(
                                    checked = task.isCompleted,
                                    onCheckedChange = { checked ->
                                        onUpdateTask(task.copy(isCompleted = checked))
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = EmeraldGreen)
                                )
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextCharcoal,
                                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null
                                )
                            }
                            IconButton(onClick = { onDeleteTask(task) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Task", tint = TextMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}
