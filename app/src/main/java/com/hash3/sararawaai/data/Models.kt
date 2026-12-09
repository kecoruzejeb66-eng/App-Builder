package com.hash3.sararawaai.data

enum class AppMode {
    CHAT,
    IMAGE_GEN,
    VIDEO_10S
}

enum class MessageSender {
    USER,
    AI
}

data class AttachmentFile(
    val id: String,
    val name: String,
    val mimeType: String,
    val sizeFormatted: String,
    val uriString: String,
    val contentPreview: String? = null
)

data class ChatMessage(
    val id: String,
    val chatId: String,
    val sender: MessageSender,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val attachments: List<AttachmentFile> = emptyList(),
    val isGenerating: Boolean = false,
    val generatedImageUrl: String? = null,
    val generatedVideoUrl: String? = null,
    val videoRenderProgress: Int? = null,
    val mode: AppMode = AppMode.CHAT
)

data class ChatSession(
    val id: String,
    val title: String,
    val createdAt: Long = System.currentTimeMillis(),
    val lastUpdated: Long = System.currentTimeMillis(),
    val mode: AppMode = AppMode.CHAT
)

data class UserQuota(
    val dailyLimit: Int = 100,
    val remainingCredits: Int = 85,
    val tier: String = "Pro Member"
)
