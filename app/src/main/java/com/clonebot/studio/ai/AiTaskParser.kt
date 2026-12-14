package com.clonebot.studio.ai
import com.clonebot.studio.data.TaskStep
import java.util.UUID

object AiTaskParser {
    fun parsePrompt(prompt: String, instanceName: String): List<TaskStep> {
        val steps = mutableListOf<TaskStep>()
        val lower = prompt.toLowerCase()

        steps.add(TaskStep(UUID.randomUUID().toString(), "OPEN_INSTANCE", instanceName, "Open $instanceName isolated container"))

        if (lower.contains("telegram") || lower.contains("tap swap") || lower.contains("bot") || lower.contains("mine")) {
            steps.add(TaskStep(UUID.randomUUID().toString(), "FIND_AND_TAP", "Tap swap bot / Telegram Bot", "Find and open target bot"))
            steps.add(TaskStep(UUID.randomUUID().toString(), "READ_SCREEN", "Balance & UI elements", "Read screen for mining status and reward buttons"))
            steps.add(TaskStep(UUID.randomUUID().toString(), "INPUT_TEXT", "/start or tap coin", "Send interaction command or simulated tap"))
            steps.add(TaskStep(UUID.randomUUID().toString(), "WAIT", "4000", "Wait for network response and server sync"))
        } else if (lower.contains("whatsapp") || lower.contains("chat")) {
            steps.add(TaskStep(UUID.randomUUID().toString(), "FIND_AND_TAP", "Chat list", "Open chat conversation"))
            steps.add(TaskStep(UUID.randomUUID().toString(), "READ_SCREEN", "New messages", "Check for unread chats and notifications"))
            steps.add(TaskStep(UUID.randomUUID().toString(), "INPUT_TEXT", "Auto reply / Hello", "Send automated check-in message"))
        } else {
            steps.add(TaskStep(UUID.randomUUID().toString(), "FIND_AND_TAP", "Main action button", "Locate primary interactive element on screen"))
            steps.add(TaskStep(UUID.randomUUID().toString(), "READ_SCREEN", "Screen content", "Analyze layout and text nodes"))
            steps.add(TaskStep(UUID.randomUUID().toString(), "INPUT_TEXT", "Task payload", "Execute input action"))
        }

        var interval = 60
        if (lower.contains("every 1 hour") || lower.contains("every hour")) interval = 60
        else if (lower.contains("every 30 minutes") || lower.contains("every 30m")) interval = 30
        else if (lower.contains("every 15 minutes")) interval = 15
        else if (lower.contains("every 2 hours")) interval = 120

        steps.add(TaskStep(UUID.randomUUID().toString(), "LOOP_INTERVAL", interval.toString(), "Repeat task execution every $interval minutes"))
        return steps
    }
}