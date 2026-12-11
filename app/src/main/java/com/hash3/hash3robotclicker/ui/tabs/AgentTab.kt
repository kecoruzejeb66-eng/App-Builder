package com.hash3.hash3robotclicker.ui.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.gson.JsonObject
import com.hash3.hash3robotclicker.data.Hash3Database
import com.hash3.hash3robotclicker.service.Hash3WorkerService
import com.hash3.hash3robotclicker.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun AgentTab(token: String) {
    var taskDescription by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf("Nigeria") }
    var tabAmount by remember { mutableStateOf("10") }
    var statusMessage by remember { mutableStateOf("AI Agent Ready") }
    val scope = rememberCoroutineScope()

    val countries = listOf("Nigeria", "United States", "United Kingdom", "Canada", "Germany")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(16.dp)
    ) {
        Text("AI Agent Clicker & Task Automator", style = MaterialTheme.typography.titleMedium, color = TextWhite)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = taskDescription,
            onValueChange = { taskDescription = it },
            label = { Text("Describe what the AI should do (e.g. Open Freecash, login, do surveys)", color = TextGray) },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            maxLines = 5
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = tabAmount,
            onValueChange = { tabAmount = it },
            label = { Text("Number of sites / cloned apps to run simultaneously", color = TextGray) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Select IP / Country Location:", color = TextGray, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            countries.take(3).forEach {
                FilterChip(
                    selected = selectedCountry == it,
                    onClick = { selectedCountry = it },
                    label = { Text(it) }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (taskDescription.isBlank()) {
                    statusMessage = "Please describe task for AI"
                    return@Button
                }
                Hash3WorkerService.currentTaskDescription = taskDescription
                Hash3WorkerService.selectedCountry = selectedCountry
                Hash3WorkerService.isWorkerActive = true
                statusMessage = "AI Agent active across $tabAmount instances!"

                scope.launch {
                    val payload = JsonObject().apply {
                        addProperty("description", taskDescription)
                        addProperty("amount", tabAmount)
                        addProperty("country", selectedCountry)
                        addProperty("status", "Active")
                    }
                    Hash3Database.create(token, "ai_tasks", payload)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
        ) {
            Text("Start AI Worker", color = TextWhite)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                Hash3WorkerService.isWorkerActive = false
                statusMessage = "AI Agent Paused/Stopped"
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
        ) {
            Text("Stop AI Worker", color = TextWhite)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = DarkCard),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Status: $statusMessage", color = SuccessGreen)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Security Rule: Auto-pauses for CAPTCHAs, OTPs & PINs.", color = TextGray, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
