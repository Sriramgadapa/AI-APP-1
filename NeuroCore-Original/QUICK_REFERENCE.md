// NEUROCORE QUICK REFERENCE GUIDE
// Copy-paste examples for quick integration

// ============================================================================
// 1. BASIC COMMAND EXECUTION
// ============================================================================

// Initialize orchestrator in Activity
val orchestrator = CentralOrchestrator(context)

// Execute a voice command
orchestrator.executeVoiceCommand(
    userInput = "Open PUBG and play ranked",
    onProgress = { result ->
        Timber.d("${result.taskId}: ${result.message}")
    }
)

// ============================================================================
// 2. TIME CORRECTION (16:60 → 17:00)
// ============================================================================

val parser = LogicParser()

// Single method call
val corrected = parser.validateAndCorrectDateTime("Meeting at 16:60")
// Result: "Meeting at 17:00"

// Or step-by-step
val invalidTime = "16:60"
val validTime = parser.correctTimeLogic(invalidTime) // "17:00"

// ============================================================================
// 3. EXTRACTING TASK COMPONENTS
// ============================================================================

val components = parser.extractTaskComponents(
    "Open WhatsApp and message Steve that I arrive at 17:00"
)

// Returns:
// {
//   "apps": "whatsapp",
//   "recipient": "Steve",
//   "message": "I arrive at 17:00",
//   "hasTime": "true"
// }

// ============================================================================
// 4. MANUAL TASK CREATION
// ============================================================================

val task = AutomationTask(
    taskId = UUID.randomUUID().toString(),
    taskType = TaskType.SEND_MESSAGE,
    appTarget = "whatsapp",
    actionSequence = listOf("LAUNCH", "FIND_CONTACT:Steve", "TYPE", "SEND"),
    priority = 2,
    isBackground = true
)

// ============================================================================
// 5. GESTURE INJECTION VIA ACCESSIBILITY
// ============================================================================

// In AccessibilityService or when clickDispatcher is available:

// Click by text content
clickDispatcher.clickByText("Send")

// Execute arbitrary gesture
clickDispatcher.executeAction(GestureAction(
    type = ActionType.CLICK,
    x = 500,
    y = 800,
    delayBeforeMs = 100,
    delayAfterMs = 200
))

// Swipe gesture
clickDispatcher.executeAction(GestureAction(
    type = ActionType.SWIPE,
    x = 100,
    y = 400
))

// Long click
clickDispatcher.executeAction(GestureAction(
    type = ActionType.LONG_CLICK,
    x = 500,
    y = 500,
    duration = 500
))

// ============================================================================
// 6. CONCURRENT TASK EXECUTION
// ============================================================================

val threadManager = ThreadManager()

// Launch 4 tasks in parallel
val tasks = listOf(
    AutomationTask(taskId = "1", taskType = TaskType.PLAY_MEDIA),
    AutomationTask(taskId = "2", taskType = TaskType.LAUNCH_APP),
    AutomationTask(taskId = "3", taskType = TaskType.SEND_MESSAGE),
    AutomationTask(taskId = "4", taskType = TaskType.RESEARCH)
)

tasks.forEach { task ->
    threadManager.launchTask(task) { result ->
        if (result.success) {
            Timber.d("✓ ${result.taskId}: ${result.message}")
        } else {
            Timber.e("✗ ${result.taskId}: ${result.message}")
        }
    }
}

// Check active tasks
val activeTasks = threadManager.getActiveTasks()
Timber.d("Running: ${activeTasks.size} tasks")

// Cancel specific task
threadManager.cancelTask("2")

// ============================================================================
// 7. FOREGROUND SERVICE LIFECYCLE
// ============================================================================

// Start foreground service (in MainActivity.onCreate)
val serviceIntent = Intent(this, NeuroForegroundService::class.java)
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
    startForegroundService(serviceIntent)
} else {
    startService(serviceIntent)
}

// Stop
stopService(Intent(this, NeuroForegroundService::class.java))

// ============================================================================
// 8. PERMISSION CHECKING
// ============================================================================

// Check Accessibility Service
val accessibilityManager = getSystemService(Context.ACCESSIBILITY_SERVICE) 
    as AccessibilityManager
val isEnabled = accessibilityManager.isEnabled

// Prompt user
if (!isEnabled) {
    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
}

// Check Overlay Permission (API 23+)
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
    if (!Settings.canDrawOverlays(this)) {
        startActivity(Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        ))
    }
}

// ============================================================================
// 9. LOGGING & DEBUGGING
// ============================================================================

// Enable timber logging
if (BuildConfig.DEBUG) {
    Timber.plant(Timber.DebugTree())
}

// Log various levels
Timber.v("Verbose message")
Timber.d("Debug info")
Timber.i("Info message")
Timber.w("Warning message")
Timber.e("Error message")

// View logs
// adb logcat | grep NeuroCore

// Dump UI hierarchy
val hierarchy = clickDispatcher.dumpUIHierarchy()
Timber.d(hierarchy)

// ============================================================================
// 10. EXCEPTION HANDLING
// ============================================================================

try {
    orchestrator.executeVoiceCommand(input) { result ->
        when {
            result.success -> Timber.d("Success: ${result.message}")
            result.message.contains("not installed") -> 
                Timber.w("App not found: ${result.message}")
            else -> Timber.e("Task failed: ${result.message}")
        }
    }
} catch (e: Exception) {
    Timber.e(e, "Orchestrator crashed")
}

// ============================================================================
// EXAMPLE: FULL WORKFLOW
// ============================================================================

fun executeComplexCommand(context: Context, command: String) {
    val orchestrator = CentralOrchestrator(context)
    val parser = LogicParser()
    
    // 1. Validate and correct
    val corrected = parser.validateAndCorrectDateTime(command)
    Timber.d("Input: $command\nCorrected: $corrected")
    
    // 2. Extract components
    val components = parser.extractTaskComponents(corrected)
    Timber.d("Components: $components")
    
    // 3. Execute
    orchestrator.executeVoiceCommand(corrected) { result ->
        if (result.success) {
            Timber.d("✓ ${result.taskId}")
            Timber.d("  Message: ${result.message}")
            Timber.d("  Time: ${result.executionTimeMs}ms")
        } else {
            Timber.e("✗ ${result.taskId}: ${result.message}")
        }
    }
}

// Usage:
executeComplexCommand(
    this,
    "Open PUBG, message Steve at 16:60, play Bieber"
)

// ============================================================================
// CONFIGURATION USAGE
// ============================================================================

import com.neurocore.config.NeuroConfig

val maxTasks = NeuroConfig.MAX_CONCURRENT_TASKS           // 10
val storageGB = NeuroConfig.RESERVED_STORAGE_GB           // 10
val timeout = NeuroConfig.TASK_TIMEOUT_MS                 // 300000ms (5 min)
val llmTokens = NeuroConfig.LLM_MAX_TOKENS               // 256

// ============================================================================
// COMPOSABLE UI SNIPPETS
// ============================================================================

// Status indicator
@Composable
fun StatusIndicator(isActive: Boolean) {
    Text(
        "●",
        color = if (isActive) Color.Green else Color.Red
    )
}

// Command input field
var command by remember { mutableStateOf("") }
TextField(
    value = command,
    onValueChange = { command = it },
    label = { Text("Enter command...") }
)

Button(onClick = {
    viewModel.executeCommand(context, command)
    command = ""
}) {
    Text("Execute")
}

// ============================================================================
// MODEL INTEGRATION (FUTURE)
// ============================================================================

// When adding LLM/Vision models:

// 1. Download model
// wget https://huggingface.co/.../model.gguf

// 2. Create manager
class LLMManager {
    private val engine = OnnxInferenceEngine()
    
    suspend fun parseCommand(text: String): StructuredTask {
        val result = engine.infer(text)
        return parseResult(result)
    }
}

// 3. Integrate
val llm = LLMManager()
val structured = llm.parseCommand(userInput)

// ============================================================================
// TESTING HELPERS
// ============================================================================

// Mock accessibility node
fun createMockNode(text: String): AccessibilityNodeInfo {
    return mock<AccessibilityNodeInfo> {
        on { getText() } doReturn text
        on { isClickable } doReturn true
    }
}

// Test time correction
@Test
fun testTimeCorrection() {
    val parser = LogicParser()
    assertEquals("17:00", parser.correctTimeLogic("16:60"))
}

// Test concurrent execution
@Test
fun testConcurrentTasks() {
    val manager = ThreadManager()
    repeat(10) { i ->
        manager.launchTask(createTask(i)) { }
    }
    assertEquals(10, manager.getActiveTaskCount())
}

// ============================================================================
