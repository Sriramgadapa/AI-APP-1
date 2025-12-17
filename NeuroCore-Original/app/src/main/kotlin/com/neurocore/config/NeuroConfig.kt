/**
 * NeuroCore Configuration
 * 
 * This file contains default configuration values for NeuroCore
 */

package com.neurocore.config

object NeuroConfig {
    // Threading Configuration
    const val MAX_CONCURRENT_TASKS = 10
    const val THREAD_POOL_SIZE = 10
    const val TASK_TIMEOUT_MS = 300000L // 5 minutes

    // Storage Configuration
    const val RESERVED_STORAGE_GB = 10
    const val MODELS_STORAGE_GB = 5
    const val OS_IMAGES_STORAGE_GB = 3
    const val SWAP_STORAGE_GB = 2

    // Accessibility Configuration
    const val ACCESSIBILITY_EVENT_TIMEOUT_MS = 5000L
    const val GESTURE_DELAY_MS = 100L

    // UI Configuration
    const val DASHBOARD_REFRESH_INTERVAL_MS = 500L

    // AI Configuration
    const val LLM_MAX_TOKENS = 256
    const val LLM_TEMPERATURE = 0.7f

    // Logging
    const val LOG_LEVEL = "DEBUG"
    const val LOG_FILE_MAX_SIZE = 10 * 1024 * 1024 // 10MB
}
