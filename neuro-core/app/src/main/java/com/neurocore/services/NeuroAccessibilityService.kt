package com.neurocore.services

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.util.Log

class NeuroAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d("NeuroCore", "Hands: Accessibility Service Connected")
        
        // Register this service instance with MainActivity
        com.neurocore.MainActivity.accessibilityService = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event?.let {
            if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
                Log.d("NeuroCore", "Active App: " + event.packageName)
            }
        }
    }

    override fun onInterrupt() {
        Log.w("NeuroCore", "Hands: Service Interrupted")
    }

    // "The Octopus" Arm: Click at X, Y
    fun clickAt(x: Float, y: Float) {
        val path = Path()
        path.moveTo(x, y)
        val builder = GestureDescription.Builder()
        val gesture = builder
            .addStroke(GestureDescription.StrokeDescription(path, 0, 50))
            .build()
        dispatchGesture(gesture, null, null)
    }

    // "The Octopus" Arm: Find button by text and click
    fun findAndClickButton(text: String) {
        val rootNode = rootInActiveWindow ?: return
        val nodes = rootNode.findAccessibilityNodeInfosByText(text)
        for (node in nodes) {
            if (node.isClickable) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                Log.d("NeuroCore", "Clicked button: $text")
                return
            }
        }
        Log.d("NeuroCore", "Button not found: $text")
    }

    // CRITICAL: Launch any app by package name or app name
    fun launchApp(appIdentifier: String) {
        try {
            val packageName = resolvePackageName(appIdentifier)
            val intent = packageManager.getLaunchIntentForPackage(packageName)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                Log.d("NeuroCore", "Launched app: $packageName")
            } else {
                Log.e("NeuroCore", "No launch intent for: $packageName")
            }
        } catch (e: Exception) {
            Log.e("NeuroCore", "Failed to launch app: ${e.message}")
        }
    }

    // Resolve common app names to package names
    private fun resolvePackageName(appIdentifier: String): String {
        val lower = appIdentifier.lowercase()
        return when {
            lower.contains("whatsapp") -> "com.whatsapp"
            lower.contains("youtube") -> "com.google.android.youtube"
            lower.contains("chrome") -> "com.android.chrome"
            lower.contains("gmail") -> "com.google.android.gm"
            lower.contains("maps") -> "com.google.android.apps.maps"
            lower.contains("spotify") -> "com.spotify.music"
            lower.contains("instagram") -> "com.instagram.android"
            lower.contains("facebook") -> "com.facebook.katana"
            lower.contains("twitter") || lower.contains("x") -> "com.twitter.android"
            else -> appIdentifier // Assume it's already a package name
        }
    }

    // Press Home button (return to launcher)
    fun goHome() {
        performGlobalAction(GLOBAL_ACTION_HOME)
        Log.d("NeuroCore", "Performed: Go Home")
    }

    // Press Back button
    fun goBack() {
        performGlobalAction(GLOBAL_ACTION_BACK)
        Log.d("NeuroCore", "Performed: Go Back")
    }

    // Open Recent Apps
    fun openRecents() {
        performGlobalAction(GLOBAL_ACTION_RECENTS)
        Log.d("NeuroCore", "Performed: Open Recents")
    }

    // Open Notifications
    fun openNotifications() {
        performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)
        Log.d("NeuroCore", "Performed: Open Notifications")
    }

    // Scroll in any direction
    fun scrollDown() {
        rootInActiveWindow?.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
    }

    fun scrollUp() {
        rootInActiveWindow?.performAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)
    }
}
