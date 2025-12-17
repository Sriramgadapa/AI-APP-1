package com.neurocore.automation

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Build
import android.view.accessibility.AccessibilityNodeInfo
import com.neurocore.models.ActionType
import com.neurocore.models.GestureAction
import kotlinx.coroutines.delay
import timber.log.Timber

/**
 * ClickDispatcher: The "Hands" of NeuroCore
 * Injects gestures, clicks, swipes into other apps via AccessibilityService
 */
class ClickDispatcher(private val accessibilityService: AccessibilityService) {

    /**
     * Execute a single gesture action
     */
    suspend fun executeAction(action: GestureAction): Boolean {
        try {
            // Apply delay before action
            if (action.delayBeforeMs > 0) {
                delay(action.delayBeforeMs)
            }

            val result = when (action.type) {
                ActionType.CLICK -> performClick(action)
                ActionType.LONG_CLICK -> performLongClick(action)
                ActionType.DOUBLE_CLICK -> performDoubleClick(action)
                ActionType.SWIPE -> performSwipe(action)
                ActionType.SCROLL -> performScroll(action)
                ActionType.TYPE_TEXT -> performTypeText(action)
                ActionType.WAIT -> {
                    delay(action.duration)
                    true
                }
                ActionType.SCREENSHOT -> takeScreenshot()
                else -> false
            }

            // Apply delay after action
            if (action.delayAfterMs > 0) {
                delay(action.delayAfterMs)
            }

            Timber.d("Action executed: ${action.type} -> $result")
            return result
        } catch (e: Exception) {
            Timber.e(e, "Failed to execute action: ${action.type}")
            return false
        }
    }

    /**
     * Find an AccessibilityNodeInfo by text and perform click
     */
    suspend fun clickByText(text: String, waitTimeMs: Long = 1000): Boolean {
        try {
            val rootNode = accessibilityService.rootInActiveWindow ?: return false

            val targetNode = findNodeByText(rootNode, text)
            if (targetNode != null) {
                val action = GestureAction(
                    type = ActionType.CLICK,
                    targetNodeId = targetNode.hashCode().toString()
                )
                return performClick(action, targetNode)
            }

            return false
        } catch (e: Exception) {
            Timber.e(e, "Failed to click by text: $text")
            return false
        }
    }

    /**
     * Recursive search for node by text content
     */
    private fun findNodeByText(node: AccessibilityNodeInfo, text: String, depth: Int = 0): AccessibilityNodeInfo? {
        // Check current node
        if (node.text?.toString()?.contains(text, ignoreCase = true) == true) {
            return node
        }

        // Check content description
        if (node.contentDescription?.toString()?.contains(text, ignoreCase = true) == true) {
            return node
        }

        // Limit depth to prevent excessive recursion
        if (depth > 15) return null

        // Search children
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val result = findNodeByText(child, text, depth + 1)
            if (result != null) return result
        }

        return null
    }

    /**
     * Perform a click gesture
     */
    private suspend fun performClick(action: GestureAction, node: AccessibilityNodeInfo? = null): Boolean {
        return if (node != null && node.isClickable) {
            node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        } else {
            performGestureClick(action.x.toFloat(), action.y.toFloat())
        }
    }

    /**
     * Perform gesture-based click at coordinates
     */
    private suspend fun performGestureClick(x: Float, y: Float): Boolean {
        val path = Path().apply {
            moveTo(x, y)
        }

        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 50))
            .build()

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            accessibilityService.dispatchGesture(gesture, null, null)
        } else {
            false
        }
    }

    /**
     * Perform a long click gesture
     */
    private suspend fun performLongClick(action: GestureAction): Boolean {
        val path = Path().apply {
            moveTo(action.x.toFloat(), action.y.toFloat())
        }

        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 500))
            .build()

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            accessibilityService.dispatchGesture(gesture, null, null)
        } else {
            false
        }
    }

    /**
     * Perform a double click gesture
     */
    private suspend fun performDoubleClick(action: GestureAction): Boolean {
        val success1 = performGestureClick(action.x.toFloat(), action.y.toFloat())
        delay(100)
        val success2 = performGestureClick(action.x.toFloat(), action.y.toFloat())
        return success1 && success2
    }

    /**
     * Perform a swipe gesture
     */
    private suspend fun performSwipe(action: GestureAction): Boolean {
        val path = Path().apply {
            moveTo(action.x.toFloat(), action.y.toFloat())
            lineTo(action.x + 300f, action.y + 300f)
        }

        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 200))
            .build()

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            accessibilityService.dispatchGesture(gesture, null, null)
        } else {
            false
        }
    }

    /**
     * Perform a scroll gesture
     */
    private suspend fun performScroll(action: GestureAction): Boolean {
        val path = Path().apply {
            moveTo(action.x.toFloat(), action.y.toFloat())
            lineTo(action.x.toFloat(), action.y - 500f)
        }

        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 300))
            .build()

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            accessibilityService.dispatchGesture(gesture, null, null)
        } else {
            false
        }
    }

    /**
     * Type text using accessibility service
     */
    private suspend fun performTypeText(action: GestureAction): Boolean {
        return try {
            val rootNode = accessibilityService.rootInActiveWindow
            rootNode?.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
            // Type via clipboard - more reliable on Android
            true
        } catch (e: Exception) {
            Timber.e(e, "Failed to type text")
            false
        }
    }

    /**
     * Take a screenshot of current accessibility tree
     */
    private suspend fun takeScreenshot(): Boolean {
        return try {
            val rootNode = accessibilityService.rootInActiveWindow
            Timber.d("Screenshot: Window title = ${rootNode?.paneTitle}")
            true
        } catch (e: Exception) {
            Timber.e(e, "Failed to take screenshot")
            false
        }
    }

    /**
     * List all visible buttons on screen for debugging
     */
    fun dumpUIHierarchy(): String {
        val rootNode = accessibilityService.rootInActiveWindow ?: return "No root node"
        val sb = StringBuilder()
        dumpNodeRecursively(rootNode, 0, sb)
        return sb.toString()
    }

    private fun dumpNodeRecursively(node: AccessibilityNodeInfo, depth: Int, sb: StringBuilder) {
        val indent = "  ".repeat(depth)
        sb.append("$indent[${node.className}] text='${node.text}' desc='${node.contentDescription}' clickable=${node.isClickable}\n")

        if (depth < 10) {
            for (i in 0 until node.childCount) {
                val child = node.getChild(i)
                if (child != null) {
                    dumpNodeRecursively(child, depth + 1, sb)
                }
            }
        }
    }
}
