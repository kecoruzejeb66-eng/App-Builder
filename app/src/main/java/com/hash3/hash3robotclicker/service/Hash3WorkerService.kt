package com.hash3.hash3robotclicker.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.util.Log
import com.hash3.hash3robotclicker.Hash3App
import kotlinx.coroutines.*

class Hash3WorkerService : AccessibilityService() {
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    companion object {
        var instance: Hash3WorkerService? = null
            private set
        var isWorkerActive: Boolean = false
        var currentTaskDescription: String = "No active task"
        var selectedCountry: String = "Nigeria"
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Log.d("Hash3WorkerService", "Accessibility Service Connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isWorkerActive) return
        val rootNode = rootInActiveWindow ?: return
        checkSecurityAndPerformTask(rootNode)
    }

    private fun checkSecurityAndPerformTask(node: AccessibilityNodeInfo) {
        val textList = mutableListOf<String>()
        traverseNodes(node, textList)

        // Security check for CAPTCHA, OTP, PIN, password
        val securityKeywords = listOf("captcha", "otp", "pin", "password", "verification code", "fingerprint", "2fa")
        val foundSecurity = textList.any { text -> securityKeywords.any { text.contains(it, ignoreCase = true) } }

        if (foundSecurity) {
            isWorkerActive = false
            currentTaskDescription = "PAUSED: Security verification requested (Captcha/OTP/PIN)"
            // Post AI question to local/remote sync
            Hash3App.prefs.edit().putString("latest_ai_question", "Security verification required on target app. Please enter code/PIN to continue.").apply()
            return
        }

        // Execute task instructions simulation
        if (currentTaskDescription.contains("FaucetPay", ignoreCase = true)) {
            // Perform simulated click or search action on screen
            simulateClickOnText(node, "Search")
        } else if (currentTaskDescription.contains("survey", ignoreCase = true)) {
            simulateClickOnText(node, "Start Survey")
            simulateClickOnText(node, "Submit")
        }
    }

    private fun traverseNodes(node: AccessibilityNodeInfo?, list: MutableList<String>) {
        if (node == null) return
        node.text?.let { list.add(it.toString()) }
        for (i in 0 until node.childCount) {
            traverseNodes(node.getChild(i), list)
        }
    }

    private fun simulateClickOnText(node: AccessibilityNodeInfo, target: String) {
        if (node.text != null && node.text.toString().contains(target, ignoreCase = true)) {
            node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            return
        }
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { simulateClickOnText(it, target) }
        }
    }

    override fun onInterrupt() {
        instance = null
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        serviceScope.cancel()
    }
}