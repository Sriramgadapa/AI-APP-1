package com.neurocore.automation

import com.neurocore.models.AutomationTask
import com.neurocore.models.ExecutionResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.concurrent.ConcurrentHashMap
import java.util.UUID

/**
 * ThreadManager: Manages concurrent background threads for multitasking
 * Allows spawning up to 10 concurrent tasks simultaneously
 */
class ThreadManager {

    private val maxConcurrentTasks = 10
    private val supervisorJob = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.Default + supervisorJob)
    
    private val activeTasks = ConcurrentHashMap<String, Job>()
    private val results = ConcurrentHashMap<String, ExecutionResult>()

    /**
     * Launch a new task in the background
     */
    fun launchTask(
        task: AutomationTask,
        onComplete: suspend (ExecutionResult) -> Unit
    ): String {
        if (activeTasks.size >= maxConcurrentTasks) {
            Timber.w("Max concurrent tasks reached (${maxConcurrentTasks})")
            return ""
        }

        val taskId = task.taskId.ifEmpty { UUID.randomUUID().toString() }

        val job = scope.launch {
            try {
                val startTime = System.currentTimeMillis()
                
                // Execute task (to be implemented by subclasses/handlers)
                val result = ExecutionResult(
                    taskId = taskId,
                    success = true,
                    message = "Task executed",
                    executionTimeMs = System.currentTimeMillis() - startTime
                )

                results[taskId] = result
                onComplete(result)

                Timber.d("Task completed: $taskId")
            } catch (e: Exception) {
                Timber.e(e, "Task failed: $taskId")
                val result = ExecutionResult(
                    taskId = taskId,
                    success = false,
                    message = e.message ?: "Unknown error"
                )
                results[taskId] = result
                onComplete(result)
            } finally {
                activeTasks.remove(taskId)
            }
        }

        activeTasks[taskId] = job
        Timber.d("Task launched: $taskId (${activeTasks.size}/${maxConcurrentTasks} active)")
        return taskId
    }

    /**
     * Launch multiple tasks in parallel
     */
    suspend fun launchMultipleTasks(
        tasks: List<AutomationTask>,
        onEachComplete: suspend (ExecutionResult) -> Unit
    ): List<String> {
        val taskIds = mutableListOf<String>()

        val jobs = tasks.map { task ->
            scope.async {
                launchTask(task) { result ->
                    onEachComplete(result)
                }
            }
        }

        taskIds.addAll(jobs.map { it.await() })
        return taskIds
    }

    /**
     * Get result of a specific task
     */
    fun getResult(taskId: String): ExecutionResult? {
        return results[taskId]
    }

    /**
     * Get all active task IDs
     */
    fun getActiveTasks(): List<String> {
        return activeTasks.keys.toList()
    }

    /**
     * Cancel a specific task
     */
    fun cancelTask(taskId: String) {
        activeTasks[taskId]?.cancel()
        activeTasks.remove(taskId)
        Timber.d("Task cancelled: $taskId")
    }

    /**
     * Cancel all tasks
     */
    fun cancelAllTasks() {
        activeTasks.values.forEach { it.cancel() }
        activeTasks.clear()
        Timber.d("All tasks cancelled")
    }

    /**
     * Wait for all tasks to complete
     */
    suspend fun waitForAll() {
        supervisorJob.children.forEach { it.join() }
    }

    /**
     * Shutdown the thread manager
     */
    fun shutdown() {
        supervisorJob.cancel()
        Timber.d("ThreadManager shutdown")
    }

    /**
     * Get number of active tasks
     */
    fun getActiveTaskCount(): Int {
        return activeTasks.size
    }
}
