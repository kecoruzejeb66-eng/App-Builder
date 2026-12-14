package com.clonebot.studio.data

data class CloneInstance(
    val instanceId: String,
    val templateId: String,
    val displayName: String,
    val badge: String,
    val accountName: String,
    val dbPath: String,
    val isActive: Boolean = false,
    val lastRunTime: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

data class TaskStep(
    val stepId: String,
    val action: String, // OPEN_INSTANCE, READ_SCREEN, FIND_AND_TAP, INPUT_TEXT, SCROLL, WAIT, LOOP_INTERVAL
    val parameter: String,
    val description: String
)

data class CloneTask(
    val taskId: String,
    val instanceId: String,
    val prompt: String,
    val intervalMinutes: Int,
    val isRunning: Boolean = false,
    val steps: List<TaskStep> = emptyList(),
    val nextRunTime: Long = 0L
)

data class RunLog(
    val logId: String,
    val instanceId: String,
    val timestamp: Long,
    val message: String,
    val status: String // SUCCESS, ERROR, INFO, RUNNING
)