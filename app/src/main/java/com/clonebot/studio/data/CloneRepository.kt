package com.clonebot.studio.data

import android.content.Context
import android.content.SharedPreferences
import android.database.sqlite.SQLiteDatabase
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

class IsolatedCloneStorage(private val context: Context) {
    fun getClonePrefs(instanceId: String): SharedPreferences {
        return context.getSharedPreferences("clone_prefs_", Context.MODE_PRIVATE)
    }

    fun getCloneDatabase(instanceId: String): SQLiteDatabase {
        val dbDir = File(context.filesDir, "clones/").apply { mkdirs() }
        val dbFile = File(dbDir, "instance_store.db")
        return SQLiteDatabase.openOrCreateDatabase(dbFile, null).apply {
            execSQL("""
                CREATE TABLE IF NOT EXISTS account_session (
                    key TEXT PRIMARY KEY,
                    value TEXT NOT NULL,
                    updated_at INTEGER NOT NULL
                )
            """.trimIndent())
            execSQL("""
                CREATE TABLE IF NOT EXISTS task_logs (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    message TEXT NOT NULL,
                    created_at INTEGER NOT NULL
                )
            """.trimIndent())
        }
    }

    fun saveAccountField(instanceId: String, key: String, value: String) {
        val db = getCloneDatabase(instanceId)
        db.execSQL(
            "INSERT OR REPLACE INTO account_session(key, value, updated_at) VALUES(?, ?, ?)",
            arrayOf(key, value, System.currentTimeMillis())
        )
        db.close()
    }

    fun deleteCloneStorage(instanceId: String) {
        context.deleteSharedPreferences("clone_prefs_")
        File(context.filesDir, "clones/").deleteRecursively()
    }
}

class CloneRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("clonebot_storage", Context.MODE_PRIVATE)
    private val isolatedStorage = IsolatedCloneStorage(context)
    private val gson = Gson()

    private val _clones = MutableStateFlow<List<CloneInstance>>(emptyList())
    val clones: StateFlow<List<CloneInstance>> = _clones.asStateFlow()

    private val _tasks = MutableStateFlow<List<CloneTask>>(emptyList())
    val tasks: StateFlow<List<CloneTask>> = _tasks.asStateFlow()

    private val _logs = MutableStateFlow<List<RunLog>>(emptyList())
    val logs: StateFlow<List<RunLog>> = _logs.asStateFlow()

    init {
        loadData()
        if (_clones.value.isEmpty()) {
            seedDefaultData()
        }
    }

    private fun loadData() {
        val clonesJson = prefs.getString("clones_list", null)
        if (clonesJson != null) {
            val type = object : TypeToken<List<CloneInstance>>() {}.type
            _clones.value = gson.fromJson(clonesJson, type) ?: emptyList()
        }
        val tasksJson = prefs.getString("tasks_list", null)
        if (tasksJson != null) {
            val type = object : TypeToken<List<CloneTask>>() {}.type
            _tasks.value = gson.fromJson(tasksJson, type) ?: emptyList()
        }
        val logsJson = prefs.getString("logs_list", null)
        if (logsJson != null) {
            val type = object : TypeToken<List<RunLog>>() {}.type
            _logs.value = gson.fromJson(logsJson, type) ?: emptyList()
        }
    }

    private fun saveData() {
        prefs.edit()
            .putString("clones_list", gson.toJson(_clones.value))
            .putString("tasks_list", gson.toJson(_tasks.value))
            .putString("logs_list", gson.toJson(_logs.value))
            .apply()
    }

    private fun seedDefaultData() {
        val sampleClone = CloneInstance(
            instanceId = "clone_tg_001",
            templateId = "telegram",
            displayName = "Telegram #1",
            badge = "TG",
            accountName = "Primary Acc (@user1)",
            dbPath = "instance_clone_tg_001.db",
            isActive = false,
            lastRunTime = System.currentTimeMillis() - 3600000
        )
        isolatedStorage.saveAccountField("clone_tg_001", "account", "Primary Acc (@user1)")

        val sampleSteps = listOf(
            TaskStep("s1", "OPEN_INSTANCE", "Telegram #1", "Open Telegram instance #1"),
            TaskStep("s2", "FIND_AND_TAP", "Tap swap bot", "Find and tap 'Tap swap bot'"),
            TaskStep("s3", "READ_SCREEN", "Mining balance", "Read screen and check balance"),
            TaskStep("s4", "INPUT_TEXT", "/mine", "Send /mine command or tap coin"),
            TaskStep("s5", "WAIT", "5000", "Wait for transaction/mining tick"),
            TaskStep("s6", "LOOP_INTERVAL", "60", "Repeat cycle every 1 hour")
        )
        val sampleTask = CloneTask(
            taskId = "task_tg_001",
            instanceId = "clone_tg_001",
            prompt = "open the telegram and enter Tap swap bot and open it and mine for me every 1 hour",
            intervalMinutes = 60,
            isRunning = true,
            steps = sampleSteps,
            nextRunTime = System.currentTimeMillis() + 3600000
        )
        val sampleLog = RunLog(
            logId = "log_1",
            instanceId = "clone_tg_001",
            timestamp = System.currentTimeMillis() - 10000,
            message = "Task executed successfully: Tap Swap mined 120 tokens.",
            status = "SUCCESS"
        )
        _clones.value = listOf(sampleClone)
        _tasks.value = listOf(sampleTask)
        _logs.value = listOf(sampleLog)
        saveData()
    }

    fun addClone(templateId: String, displayName: String, badge: String, accountName: String, quantity: Int) {
        val currentList = _clones.value.toMutableList()
        val count = currentList.size
        for (i in 1..quantity) {
            val idNum = count + i
            val instanceId = "clone_"; String.format("%03d", idNum)
            val newInstance = CloneInstance(
                instanceId = instanceId,
                templateId = templateId,
                displayName = " #",
                badge = badge,
                accountName = "Account  ()",
                dbPath = "instance_.db",
                isActive = false
            )
            isolatedStorage.saveAccountField(instanceId, "account_name", accountName)
            currentList.add(newInstance)
        }
        _clones.value = currentList
        saveData()
    }

    fun deleteClone(instanceId: String) {
        isolatedStorage.deleteCloneStorage(instanceId)
        _clones.value = _clones.value.filter { it.instanceId != instanceId }
        _tasks.value = _tasks.value.filter { it.instanceId != instanceId }
        _logs.value = _logs.value.filter { it.instanceId != instanceId }
        saveData()
    }

    fun setCloneActive(instanceId: String, active: Boolean) {
        _clones.value = _clones.value.map {
            if (it.instanceId == instanceId) it.copy(isActive = active, lastRunTime = System.currentTimeMillis()) else it
        }
        saveData()
    }

    fun saveTask(task: CloneTask) {
        val list = _tasks.value.toMutableList()
        val idx = list.indexOfFirst { it.taskId == task.taskId }
        if (idx >= 0) {
            list[idx] = task
        } else {
            list.add(task)
        }
        _tasks.value = list
        saveData()
    }

    fun toggleTaskRunning(taskId: String) {
        _tasks.value = _tasks.value.map {
            if (it.taskId == taskId) {
                val newState = !it.isRunning
                addLog(RunLog(
                    logId = "log_"; System.currentTimeMillis(),
                    instanceId = it.instanceId,
                    timestamp = System.currentTimeMillis(),
                    message = if (newState) "Task armed and scheduled" else "Task stopped by user",
                    status = if (newState) "INFO" else "SUCCESS"
                ))
                it.copy(isRunning = newState)
            } else it
        }
        saveData()
    }

    fun addLog(log: RunLog) {
        val list = mutableListOf(log)
        list.addAll(_logs.value)
        if (list.size > 100) list.removeAt(list.size - 1)
        _logs.value = list
        saveData()
    }

    fun getTaskForInstance(instanceId: String): CloneTask? {
        return _tasks.value.find { it.instanceId == instanceId }
    }
}
