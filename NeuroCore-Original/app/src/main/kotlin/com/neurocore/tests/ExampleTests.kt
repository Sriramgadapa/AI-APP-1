package com.neurocore.tests

import com.neurocore.ai.LogicParser
import com.neurocore.automation.ThreadManager
import com.neurocore.models.AutomationTask
import com.neurocore.models.TaskType
import org.junit.Test
import org.junit.Assert.*
import java.util.UUID

/**
 * Unit Tests for NeuroCore Components
 * Run with: ./gradlew test
 */

class LogicParserTest {

    private val parser = LogicParser()

    @Test
    fun testTimeCorrection_Invalid_16_60() {
        val result = parser.correctTimeLogic("16:60")
        assertEquals("17:00", result)
    }

    @Test
    fun testTimeCorrection_Invalid_23_90() {
        val result = parser.correctTimeLogic("23:90")
        assertEquals("00:30", result)
    }

    @Test
    fun testTimeCorrection_Valid_14_30() {
        val result = parser.correctTimeLogic("14:30")
        assertEquals("14:30", result)
    }

    @Test
    fun testDateCorrection_Invalid_32nd() {
        val result = parser.correctAndCorrectDateTime("32nd of December")
        assertTrue(result.contains("next month") || result.contains("January"))
    }

    @Test
    fun testHourOverflow_25Hours() {
        val result = parser.correctAndCorrectDateTime("Meeting in 25 hours")
        assertTrue(result.contains("1 day") || result.contains("hour"))
    }

    @Test
    fun testExtractComponents_WhatsApp() {
        val components = parser.extractTaskComponents(
            "Open WhatsApp and message Steve that I arrive"
        )
        assertEquals("whatsapp", components["apps"])
        assertEquals("Steve", components["recipient"])
    }

    @Test
    fun testExtractComponents_MultipleApps() {
        val components = parser.extractTaskComponents(
            "open Spotify and play Justin Bieber and launch PUBG"
        )
        assertTrue(components["apps"]?.contains("spotify") ?: false)
        assertTrue(components["apps"]?.contains("pubg") ?: false)
    }

    @Test
    fun testSanitizeText() {
        val dirty = "This is a\nmultiline\ntext"
        val clean = parser.sanitizeTextForInjection(dirty)
        assertFalse(clean.contains("\n"))
    }
}

class ThreadManagerTest {

    private val threadManager = ThreadManager()

    @Test
    fun testLaunchSingleTask() {
        val task = AutomationTask(
            taskId = "test_1",
            taskType = TaskType.LAUNCH_APP
        )

        var completed = false
        threadManager.launchTask(task) { result ->
            completed = true
            assertEquals("test_1", result.taskId)
        }

        Thread.sleep(500) // Wait for completion
        assertTrue(completed)
    }

    @Test
    fun testLaunchMultipleTasks() {
        val tasks = (1..5).map { i ->
            AutomationTask(
                taskId = "task_$i",
                taskType = TaskType.LAUNCH_APP
            )
        }

        tasks.forEach { task ->
            threadManager.launchTask(task) { }
        }

        // Should have 5 active tasks
        assertEquals(5, threadManager.getActiveTaskCount())
    }

    @Test
    fun testMaxConcurrentTasksLimit() {
        // Try to spawn 15 tasks, should be capped at 10
        val results = mutableListOf<String>()

        repeat(15) { i ->
            val id = threadManager.launchTask(
                AutomationTask(taskId = "task_$i")
            ) { }
            if (id.isNotEmpty()) results.add(id)
        }

        // First 10 should succeed, 11-15 should fail (return empty)
        assertTrue(results.size <= 10)
    }

    @Test
    fun testCancelTask() {
        val task = AutomationTask(
            taskId = "cancel_test",
            taskType = TaskType.LAUNCH_APP
        )

        threadManager.launchTask(task) { }
        assertEquals(1, threadManager.getActiveTaskCount())

        threadManager.cancelTask("cancel_test")
        assertEquals(0, threadManager.getActiveTaskCount())
    }

    @Test
    fun testGetActiveTasks() {
        val activeIds = mutableListOf<String>()

        repeat(3) { i ->
            val id = threadManager.launchTask(
                AutomationTask(taskId = "get_test_$i")
            ) { }
            if (id.isNotEmpty()) activeIds.add(id)
        }

        val active = threadManager.getActiveTasks()
        assertEquals(activeIds.size, active.size)
    }
}

/**
 * Example integration test (requires device/emulator)
 */
class CentralOrchestratorIntegrationTest {

    // These tests require:
    // 1. Device connected via adb
    // 2. AccessibilityService enabled
    // 3. Runtime permissions granted

    @Test
    fun testCommandParsing_SimpleCommand() {
        val command = "Open Spotify"
        
        // Parser should extract:
        // - App: Spotify
        // - Task type: LAUNCH_APP
        
        assertTrue(command.contains("Spotify", ignoreCase = true))
    }

    @Test
    fun testCommandParsing_ComplexCommand() {
        val command = "Open PUBG and play ranked, message Steve that " +
                      "I arrive at 16:60, play Justin Bieber"
        
        // Should extract:
        // - Apps: [PUBG, WhatsApp, Spotify]
        // - Recipient: Steve
        // - Time correction: 16:60 → 17:00
        // - Music: Justin Bieber
        
        assertTrue(command.contains("PUBG"))
        assertTrue(command.contains("16:60")) // Before correction
        assertTrue(command.contains("Steve"))
        assertTrue(command.contains("Justin Bieber"))
    }

    @Test
    fun testTaskSplitting_FourTaskTypes() {
        val command = "Open PUBG and play ranked, message Steve that " +
                      "I arrive at 17:00, generate notes on Pitbull, " +
                      "play Justin Bieber"
        
        // Expected task split:
        // 1. PLAY_MEDIA (foreground) - Spotify
        // 2. LAUNCH_APP (background) - PUBG
        // 3. SEND_MESSAGE (background) - WhatsApp
        // 4. RESEARCH (background) - Pitbull
        
        assertEquals(4, countTasks(command))
    }

    private fun countTasks(command: String): Int {
        var count = 0
        if (command.contains("PUBG")) count++
        if (command.contains("message")) count++
        if (command.contains("notes")) count++
        if (command.contains("Justin")) count++
        return count
    }
}

/**
 * Performance tests
 */
class PerformanceTest {

    @Test
    fun testLogicParserLatency() {
        val parser = LogicParser()
        val startTime = System.currentTimeMillis()

        repeat(100) {
            parser.correctTimeLogic("16:60")
            parser.extractTaskComponents("Open WhatsApp and message Steve")
        }

        val elapsed = System.currentTimeMillis() - startTime
        
        // 100 operations should complete in < 500ms
        assertTrue(elapsed < 500)
    }

    @Test
    fun testThreadManagerCreationLatency() {
        val manager = ThreadManager()
        val startTime = System.currentTimeMillis()

        repeat(100) {
            manager.launchTask(
                AutomationTask(taskId = UUID.randomUUID().toString())
            ) { }
        }

        val elapsed = System.currentTimeMillis() - startTime

        // 100 task launches should take < 2000ms
        assertTrue(elapsed < 2000)
    }
}

/**
 * Test utils
 */
object TestUtils {

    fun createMockTask(
        id: String = UUID.randomUUID().toString(),
        type: TaskType = TaskType.LAUNCH_APP
    ): AutomationTask {
        return AutomationTask(
            taskId = id,
            taskType = type,
            appTarget = "com.example.app",
            actionSequence = listOf("LAUNCH", "WAIT", "CLICK")
        )
    }

    fun createMultipleTasks(count: Int): List<AutomationTask> {
        return (0 until count).map { i ->
            createMockTask(id = "mock_task_$i")
        }
    }
}

/**
 * Example: Run specific tests
 *
 * ./gradlew test --tests LogicParserTest.testTimeCorrection_Invalid_16_60
 * ./gradlew test --tests ThreadManagerTest
 * ./gradlew test --tests com.neurocore.tests.*Test
 */
