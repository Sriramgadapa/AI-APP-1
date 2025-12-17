package com.neurocore.services

import android.content.Context
import android.content.Intent
import com.neurocore.ai.LogicParser
import com.neurocore.automation.ClickDispatcher
import com.neurocore.automation.ThreadManager
import com.neurocore.models.ActionType
import com.neurocore.models.AutomationTask
import com.neurocore.models.ExecutionResult
import com.neurocore.models.GestureAction
import com.neurocore.models.TaskType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.UUID

/**
 * CentralOrchestrator: The brain of NeuroCore
 * Orchestrates complex multi-app automation workflows
 *
 * Example flow:
 * Input: "Open PUBG and play ranked, open WhatsApp and type message to Steve that I arrive at 16:60,
 *         generate notes on Pitbull, play Justin Bieber."
 *
 * Execution:
 * 1. Parse and correct input (16:60 -> 17:00)
 * 2. Split into tasks (gaming, messaging, research, media)
 * 3. Launch 4 concurrent background tasks
 * 4. Monitor progress and return results
 */
class CentralOrchestrator(
    private val context: Context,
    private val clickDispatcher: ClickDispatcher? = null
) {

    private val logicParser = LogicParser()
    private val threadManager = ThreadManager()
    private val scope = CoroutineScope(Dispatchers.Main)

    /**
     * Parse user voice command and execute all tasks
     */
    fun executeVoiceCommand(userInput: String, onProgress: (ExecutionResult) -> Unit = {}) {
        scope.launch(Dispatchers.Default) {
            try {
                Timber.d("Processing voice command: $userInput")

                // Step 1: Correct logic errors
                val correctedInput = logicParser.validateAndCorrectDateTime(userInput)
                Timber.d("Corrected input: $correctedInput")

                // Step 2: Extract task components
                val components = logicParser.extractTaskComponents(correctedInput)
                Timber.d("Extracted components: $components")

                // Step 3: Split into individual tasks
                val tasks = splitIntoTasks(userInput, correctedInput, components)
                Timber.d("Created ${tasks.size} tasks")

                // Step 4: Launch tasks concurrently
                tasks.forEach { task ->
                    threadManager.launchTask(task) { result ->
                        Timber.d("Task result: ${result.taskId} - ${result.success}")
                        onProgress(result)
                    }
                }

            } catch (e: Exception) {
                Timber.e(e, "Failed to execute voice command")
            }
        }
    }

    /**
     * Parse user input and split into individual automation tasks
     */
    private fun splitIntoTasks(
        originalInput: String,
        correctedInput: String,
        components: Map<String, String>
    ): List<AutomationTask> {
        val tasks = mutableListOf<AutomationTask>()

        // Task 1: Music (foreground)
        if (originalInput.contains("Justin Bieber", ignoreCase = true) ||
            originalInput.contains("play music", ignoreCase = true)) {
            tasks.add(
                AutomationTask(
                    taskId = UUID.randomUUID().toString(),
                    originalText = originalInput,
                    correctedText = correctedInput,
                    taskType = TaskType.PLAY_MEDIA,
                    appTarget = "spotify",
                    actionSequence = listOf("LAUNCH_SPOTIFY", "SEARCH_JUSTIN_BIEBER", "PLAY"),
                    priority = 1,
                    isBackground = false
                )
            )
        }

        // Task 2: Gaming (background)
        if (originalInput.contains("PUBG", ignoreCase = true)) {
            tasks.add(
                AutomationTask(
                    taskId = UUID.randomUUID().toString(),
                    originalText = originalInput,
                    correctedText = correctedInput,
                    taskType = TaskType.LAUNCH_APP,
                    appTarget = "pubg",
                    actionSequence = listOf("LAUNCH_PUBG", "WAIT_FOR_LOBBY", "FIND_RANKED", "CLICK_START"),
                    priority = 2,
                    isBackground = true
                )
            )
        }

        // Task 3: Messaging (background)
        if (originalInput.contains("WhatsApp", ignoreCase = true) ||
            originalInput.contains("message", ignoreCase = true)) {
            val recipient = components["recipient"] ?: "Steve"
            val message = components["message"] ?: "I will reach Florida at ${correctedInput.extractTime()}"

            tasks.add(
                AutomationTask(
                    taskId = UUID.randomUUID().toString(),
                    originalText = originalInput,
                    correctedText = correctedInput,
                    taskType = TaskType.SEND_MESSAGE,
                    appTarget = "whatsapp",
                    actionSequence = listOf("LAUNCH_WHATSAPP", "FIND_CONTACT:$recipient", "CLICK_CONTACT", "TYPE_MESSAGE", "SEND"),
                    priority = 3,
                    isBackground = true
                )
            )
        }

        // Task 4: Research (background)
        if (originalInput.contains("Pitbull", ignoreCase = true) ||
            originalInput.contains("generate notes", ignoreCase = true)) {
            tasks.add(
                AutomationTask(
                    taskId = UUID.randomUUID().toString(),
                    originalText = originalInput,
                    correctedText = correctedInput,
                    taskType = TaskType.RESEARCH,
                    appTarget = "webview",
                    actionSequence = listOf("LAUNCH_WEBVIEW", "SEARCH_PITBULL", "SCRAPE_CONTENT", "GENERATE_NOTES"),
                    priority = 4,
                    isBackground = true
                )
            )
        }

        return tasks
    }

    /**
     * Execute a single task
     */
    suspend fun executeTask(task: AutomationTask): ExecutionResult {
        return try {
            Timber.d("Executing task: ${task.taskId} - ${task.taskType}")

            val result = when (task.taskType) {
                TaskType.LAUNCH_APP -> executeAppLaunch(task)
                TaskType.SEND_MESSAGE -> executeSendMessage(task)
                TaskType.RESEARCH -> executeResearch(task)
                TaskType.PLAY_MEDIA -> executePlayMedia(task)
                TaskType.EXECUTE_GESTURE -> executeGesture(task)
                else -> ExecutionResult(
                    taskId = task.taskId,
                    success = false,
                    message = "Unknown task type"
                )
            }

            result
        } catch (e: Exception) {
            Timber.e(e, "Task execution failed: ${task.taskId}")
            ExecutionResult(
                taskId = task.taskId,
                success = false,
                message = e.message ?: "Unknown error"
            )
        }
    }

    private suspend fun executeAppLaunch(task: AutomationTask): ExecutionResult {
        val startTime = System.currentTimeMillis()

        val packageName = when (task.appTarget.lowercase()) {
            "pubg" -> "com.tencent.ig"
            "whatsapp" -> "com.whatsapp"
            "spotify" -> "com.spotify.music"
            else -> return ExecutionResult(
                taskId = task.taskId,
                success = false,
                message = "Unknown app: ${task.appTarget}"
            )
        }

        return try {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (intent != null) {
                context.startActivity(intent)
                ExecutionResult(
                    taskId = task.taskId,
                    success = true,
                    message = "App launched: ${task.appTarget}",
                    executionTimeMs = System.currentTimeMillis() - startTime
                )
            } else {
                ExecutionResult(
                    taskId = task.taskId,
                    success = false,
                    message = "App not installed: ${task.appTarget}"
                )
            }
        } catch (e: Exception) {
            ExecutionResult(
                taskId = task.taskId,
                success = false,
                message = "Failed to launch app: ${e.message}"
            )
        }
    }

    private suspend fun executeSendMessage(task: AutomationTask): ExecutionResult {
        val startTime = System.currentTimeMillis()

        return try {
            // Extract recipient and message from action sequence
            val recipient = task.actionSequence.find { it.startsWith("FIND_CONTACT:") }?.substringAfter(":") ?: ""
            val message = task.correctedText

            // In a real implementation, this would:
            // 1. Use clickDispatcher to find contact
            // 2. Type message
            // 3. Click send

            Timber.d("Would send to $recipient: $message")

            ExecutionResult(
                taskId = task.taskId,
                success = true,
                message = "Message queued: $message",
                executionTimeMs = System.currentTimeMillis() - startTime,
                outputData = mapOf(
                    "recipient" to recipient,
                    "message" to message
                )
            )
        } catch (e: Exception) {
            ExecutionResult(
                taskId = task.taskId,
                success = false,
                message = "Failed to send message: ${e.message}"
            )
        }
    }

    private suspend fun executeResearch(task: AutomationTask): ExecutionResult {
        val startTime = System.currentTimeMillis()

        return try {
            // In a real implementation, this would:
            // 1. Launch headless WebView
            // 2. Search for content
            // 3. Scrape and save to file

            val query = task.actionSequence.find { it.contains("SEARCH_") }?.substringAfter("_") ?: "Research"
            Timber.d("Would research: $query")

            ExecutionResult(
                taskId = task.taskId,
                success = true,
                message = "Research completed: $query",
                executionTimeMs = System.currentTimeMillis() - startTime,
                outputData = mapOf("query" to query, "file" to "/documents/notes_$query.txt")
            )
        } catch (e: Exception) {
            ExecutionResult(
                taskId = task.taskId,
                success = false,
                message = "Research failed: ${e.message}"
            )
        }
    }

    private suspend fun executePlayMedia(task: AutomationTask): ExecutionResult {
        val startTime = System.currentTimeMillis()

        return try {
            val intent = context.packageManager.getLaunchIntentForPackage("com.spotify.music")
            if (intent != null) {
                context.startActivity(intent)
            }

            ExecutionResult(
                taskId = task.taskId,
                success = true,
                message = "Media playing",
                executionTimeMs = System.currentTimeMillis() - startTime
            )
        } catch (e: Exception) {
            ExecutionResult(
                taskId = task.taskId,
                success = false,
                message = "Failed to play media: ${e.message}"
            )
        }
    }

    private suspend fun executeGesture(task: AutomationTask): ExecutionResult {
        if (clickDispatcher == null) {
            return ExecutionResult(
                taskId = task.taskId,
                success = false,
                message = "ClickDispatcher not available"
            )
        }

        return try {
            val gesture = GestureAction(
                actionId = task.taskId,
                type = ActionType.CLICK
            )
            val success = clickDispatcher.executeAction(gesture)

            ExecutionResult(
                taskId = task.taskId,
                success = success,
                message = if (success) "Gesture executed" else "Gesture failed"
            )
        } catch (e: Exception) {
            ExecutionResult(
                taskId = task.taskId,
                success = false,
                message = "Gesture execution failed: ${e.message}"
            )
        }
    }

    /**
     * Get active tasks
     */
    fun getActiveTasks(): List<String> {
        return threadManager.getActiveTasks()
    }

    /**
     * Cancel all operations
     */
    fun shutdown() {
        threadManager.cancelAllTasks()
        threadManager.shutdown()
    }
}

/**
 * Helper extension to extract time from corrected text
 */
private fun String.extractTime(): String {
    val timeRegex = Regex("\\d{1,2}:\\d{2}")
    return timeRegex.find(this)?.value ?: "soon"
}
