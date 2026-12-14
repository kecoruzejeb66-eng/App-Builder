package com.clonebot.studio.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class CloneAutomationAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile var instance: CloneAutomationAccessibilityService? = null
        @Volatile var isPausedForManualUser: Boolean = false
        @Volatile var isEmergencyStopped: Boolean = false

        fun pauseForManualUse() { isPausedForManualUser = true }
        fun resumeAutomation() { isPausedForManualUser = false; isEmergencyStopped = false }
        fun emergencyStop() { isEmergencyStopped = true; isPausedForManualUser = false }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Screen state updates observed automatically via rootInActiveWindow
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    fun findAndTapText(targetText: String): Boolean {
        if (isEmergencyStopped || isPausedForManualUser) return false
        val root = rootInActiveWindow ?: return false
        val matches = root.findAccessibilityNodeInfosByText(targetText)
        for (node in matches) {
            if (node.isClickable && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                return true
            }
            val bounds = Rect()
            node.getBoundsInScreen(bounds)
            if (!bounds.isEmpty) {
                return tapCoordinates(bounds.exactCenterX(), bounds.exactCenterY())
            }
        }
        return false
    }

    fun tapCoordinates(x: Float, y: Float): Boolean {
        if (isEmergencyStopped || isPausedForManualUser) return false
        val path = Path().apply { moveTo(x, y) }
        val stroke = GestureDescription.StrokeDescription(path, 0L, 60L)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        return dispatchGesture(gesture, null, null)
    }
}
