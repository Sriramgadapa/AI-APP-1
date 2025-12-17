package com.neurocore.services

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.neurocore.automation.ClickDispatcher
import timber.log.Timber

/**
 * NeuroAccessibilityService: The primary interface for monitoring and controlling other apps
 * This is the "Eye" and "Hands" of the automation system
 */
class NeuroAccessibilityService : AccessibilityService() {

    private lateinit var clickDispatcher: ClickDispatcher
    private var isServiceReady = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        clickDispatcher = ClickDispatcher(this)
        isServiceReady = true
        Timber.d("NeuroAccessibilityService connected and ready")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        try {
            when (event.eventType) {
                AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                    Timber.d("Window changed: ${event.packageName} - ${event.className}")
                    onWindowStateChanged(event)
                }

                AccessibilityEvent.TYPE_VIEW_CLICKED -> {
                    Timber.d("View clicked: ${event.text}")
                    onViewClicked(event)
                }

                AccessibilityEvent.TYPE_VIEW_FOCUSED -> {
                    Timber.d("View focused: ${event.text}")
                    onViewFocused(event)
                }

                AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                    Timber.d("Content changed: ${event.packageName}")
                    onWindowContentChanged(event)
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Error handling accessibility event")
        }
    }

    override fun onInterrupt() {
        Timber.d("NeuroAccessibilityService interrupted")
    }

    private fun onWindowStateChanged(event: AccessibilityEvent) {
        // Called when window focus changes
        // Can be used to detect when target apps open
        val packageName = event.packageName.toString()
        Timber.d("Active window package: $packageName")
    }

    private fun onViewClicked(event: AccessibilityEvent) {
        // Monitor user interactions for context
        Timber.d("User clicked on view in ${event.packageName}")
    }

    private fun onViewFocused(event: AccessibilityEvent) {
        // Triggered when a view receives focus
        Timber.d("View focused in ${event.packageName}: ${event.text}")
    }

    private fun onWindowContentChanged(event: AccessibilityEvent) {
        // Called when window content updates (useful for detecting UI changes)
        Timber.d("Window content changed in ${event.packageName}")
    }

    /**
     * Expose ClickDispatcher for external use (from orchestrator)
     */
    fun getClickDispatcher(): ClickDispatcher {
        return clickDispatcher
    }

    /**
     * Check if service is ready
     */
    fun isReady(): Boolean {
        return isServiceReady
    }

    override fun onDestroy() {
        super.onDestroy()
        isServiceReady = false
        Timber.d("NeuroAccessibilityService destroyed")
    }
}
