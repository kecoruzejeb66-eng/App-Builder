package com.hash3.hash2ai.model

data class ChatSession(
    val id: String,
    val title: String,
    val createdAt: Long
)

data class ChatMessage(
    val id: String,
    val sessionId: String,
    val role: String, // "user" or "model"
    val content: String,
    val timestamp: Long
)

data class AiModel(
    val id: String,
    val name: String,
    val description: String,
    val iconRes: String
)