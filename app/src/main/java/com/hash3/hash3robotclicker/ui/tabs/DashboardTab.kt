package com.hash3.hash3robotclicker.ui.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.gson.JsonObject
import com.hash3.hash3robotclicker.data.Hash3Database
import com.hash3.hash3robotclicker.data.RecordItem
import com.hash3.hash3robotclicker.data.parseRecords
import com.hash3.hash3robotclicker.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun DashboardTab(token: String) {
    var appsList by remember { mutableStateOf<List<RecordItem>>(emptyList()) }
    var showDialog by remember { mutableStateOf(false) }
    var appName by remember { mutableStateOf("") }
    var cloneCount by remember { mutableStateOf("1") }
    val scope = rememberCoroutineScope()

    fun loadApps() {
        scope.launch {
            try {
                val res = Hash3Database.list(token, "cloned_apps")
                appsList = parseRecords(res)
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(Unit) {
        loadApps()
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = BluePrimary,
                contentColor = TextWhite
            ) {
                Icon(Icons.Default.Add, contentDescription = "Clone App")
            }
        },
        containerColor = DarkBg
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Cloned Apps & Multi-Workers (Up to 100)", style = MaterialTheme.typography.titleMedium, color = TextWhite)
            Spacer(modifier = Modifier.height(12.dp))

            if (appsList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No cloned apps yet. Tap + to clone WhatsApp, Telegram, Freecash, etc.", color = TextGray)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(appsList) { record ->
                        val data = record.data
                        val name = if (data.has("name") && !data.get("name").isJsonNull) data.get("name").asString else "App"
                        val count = if (data.has("count") && !data.get("count").isJsonNull) data.get("count").asString else "1"
                        val status = if (data.has("status") && !data.get("status").isJsonNull) data.get("status").asString else "Idle"

                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkCard),
                            modifier = Modifier
                                .height(160.dp)
                                .fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(name, color = TextWhite, style = MaterialTheme.typography.titleSmall)
                                    Text("x$count", color = CyanHighlight)
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .background(DarkBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(status, color = SuccessGreen, style = MaterialTheme.typography.bodySmall)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(onClick = {
                                        scope.launch {
                                            val updated = JsonObject().apply {
                                                addProperty("name", name)
                                                addProperty("count", count)
                                                addProperty("status", "Running AI Worker...")
                                            }
                                            Hash3Database.update(token, "cloned_apps", record.id, updated)
                                            loadApps()
                                        }
                                    }) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = "Run", tint = CyanHighlight)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Clone Android App", color = TextWhite) },
            text = {
                Column {
                    OutlinedTextField(
                        value = appName,
                        onValueChange = { appName = it },
                        label = { Text("App Name (e.g. WhatsApp, Freecash)", color = TextGray) },
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = cloneCount,
                        onValueChange = { cloneCount = it },
                        label = { Text("Clones Amount (up to 100)", color = TextGray) },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (appName.isNotBlank()) {
                        scope.launch {
                            val payload = JsonObject().apply {
                                addProperty("name", appName)
                                addProperty("count", cloneCount)
                                addProperty("status", "Ready")
                            }
                            Hash3Database.create(token, "cloned_apps", payload)
                            appName = ""
                            showDialog = false
                            loadApps()
                        }
                    }
                }) {
                    Text("Clone")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            },
            containerColor = DarkCard
        )
    }
}
