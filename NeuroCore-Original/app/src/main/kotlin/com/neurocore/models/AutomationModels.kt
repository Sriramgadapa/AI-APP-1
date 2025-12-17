package com.neurocore.models

/**
 * Represents a parsed automation task from user voice input
 */
data class AutomationTask(
    val taskId: String = "",
    val originalText: String = "",
    val correctedText: String = "",
    val taskType: TaskType = TaskType.UNKNOWN,
    val appTarget: String = "",
    val actionSequence: List<String> = emptyList(),
    val priority: Int = 0,
    val isBackground: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

enum class TaskType {
    LAUNCH_APP,
    SEND_MESSAGE,
    RESEARCH,
    PLAY_MEDIA,
    EXECUTE_GESTURE,
    UNKNOWN
}

/**
 * Represents an action to be executed by the Accessibility Service
 */
data class GestureAction(
    val actionId: String = "",
    val type: ActionType = ActionType.CLICK,
    val targetNodeId: String = "",
    val targetText: String = "",
    val x: Int = 0,
    val y: Int = 0,
    val duration: Long = 0L,
    val delayBeforeMs: Long = 100L,
    val delayAfterMs: Long = 100L
)

enum class ActionType {
    CLICK,
    LONG_CLICK,
    DOUBLE_CLICK,
    SWIPE,
    SCROLL,
    TYPE_TEXT,
    WAIT,
    SCREENSHOT
}

/**
 * Result of automation execution
 */
data class ExecutionResult(
    val taskId: String = "",
    val success: Boolean = false,
    val message: String = "",
    val executionTimeMs: Long = 0L,
    val outputData: Map<String, String> = emptyMap()
)
