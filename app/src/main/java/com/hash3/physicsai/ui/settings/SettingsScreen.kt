package com.hash3.physicsai.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.hash3.physicsai.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    currentApiKey: String,
    currentProxyUrl: String,
    currentModel: String,
    onSaveApiKey: (String) -> Unit,
    onSaveProxyUrl: (String) -> Unit,
    onSaveModel: (String) -> Unit,
    onClearHistory: () -> Unit,
    onBack: () -> Unit
) {
    var apiKeyInput by remember { mutableStateOf(currentApiKey) }
    var proxyUrlInput by remember { mutableStateOf(currentProxyUrl) }
    var selectedModel by remember { mutableStateOf(currentModel) }
    var showClearDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Physics AI Settings", fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Gemini API Key", fontWeight = FontWeight.Bold, color = TextCharcoal)
                OutlinedTextField(
                    value = apiKeyInput,
                    onValueChange = { apiKeyInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("AIzaSy...") },
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldGreen)
                )
                Button(
                    onClick = { onSaveApiKey(apiKeyInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Save API Key", color = PureWhite)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Backend Proxy URL", fontWeight = FontWeight.Bold, color = TextCharcoal)
                OutlinedTextField(
                    value = proxyUrlInput,
                    onValueChange = { proxyUrlInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldGreen)
                )
                Button(
                    onClick = { onSaveProxyUrl(proxyUrlInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Save Proxy URL", color = PureWhite)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("AI Reasoning Model", fontWeight = FontWeight.Bold, color = TextCharcoal)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedModel == "gemini-3.8-flash",
                        onClick = {
                            selectedModel = "gemini-3.8-flash"
                            onSaveModel("gemini-3.8-flash")
                        },
                        label = { Text("gemini-3.8-flash (Fast)") }
                    )
                    FilterChip(
                        selected = selectedModel == "gemini-4-neon",
                        onClick = {
                            selectedModel = "gemini-4-neon"
                            onSaveModel("gemini-4-neon")
                        },
                        label = { Text("gemini-4-neon (Deep)") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { showClearDialog = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
            ) {
                Icon(Icons.Default.DeleteForever, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Clear All Chat History")
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear All Chat History") },
            text = { Text("Are you sure you want to delete all saved chat sessions? This cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearHistory()
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("Delete", color = PureWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
