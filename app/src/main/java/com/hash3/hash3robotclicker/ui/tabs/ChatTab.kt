package com.hash3.hash3robotclicker.ui.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.gson.JsonObject
import com.hash3.hash3robotclicker.Hash3App
import com.hash3.hash3robotclicker.data.Hash3Database
import com.hash3.hash3robotclicker.data.RecordItem
import com.hash3.hash3robotclicker.data.parseRecords
import com.hash3.hash3robotclicker.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ChatTab(token: String) {
    var questionsList by remember { mutableStateOf<List<RecordItem>>(emptyList()) }
    var replyText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    fun loadQuestions() {
        scope.launch {
            try {
                val res = Hash3Database.list(token, "ai_questions")
                questionsList = parseRecords(res)
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(Unit) {
        loadQuestions()
        val localQ = Hash3App.prefs.getString("latest_ai_question", null)
        if (localQ != null) {
            scope.launch {
                val payload = JsonObject().apply {
                    addProperty("question", localQ)
                    addProperty("reply", "Pending user response")
                }
                Hash3Database.create(token, "ai_questions", payload)
                Hash3App.prefs.edit().remove("latest_ai_question").apply()
                loadQuestions()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(16.dp)
    ) {
        Text("AI Agent Questions & Inbox", style = MaterialTheme.typography.titleMedium, color = TextWhite)
        Spacer(modifier = Modifier.height(12.dp))

        if (questionsList.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text("No pending AI questions. When AI encounters verification/OTP, it will ask here.", color = TextGray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(questionsList) { record ->
                    val q = if (record.data.has("question") && !record.data.get("question").isJsonNull) record.data.get("question").asString else "Question"
                    val rep = if (record.data.has("reply") && !record.data.get("reply").isJsonNull) record.data.get("reply").asString else ""

                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkCard),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("🤖 AI Agent:", color = CyanHighlight, style = MaterialTheme.typography.bodySmall)
                            Text(q, color = TextWhite)
                            if (rep.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("👤 You: $rep", color = SuccessGreen)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = replyText,
                onValueChange = { replyText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Reply to AI (e.g. OTP code 4829)", color = TextGray) },
                singleLine = true
            )
            IconButton(onClick = {
                if (replyText.isNotBlank()) {
                    scope.launch {
                        val payload = JsonObject().apply {
                            addProperty("question", "User manual input reply")
                            addProperty("reply", replyText)
                        }
                        Hash3Database.create(token, "ai_questions", payload)
                        replyText = ""
                        loadQuestions()
                    }
                }
            }) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = CyanHighlight)
            }
        }
    }
}
