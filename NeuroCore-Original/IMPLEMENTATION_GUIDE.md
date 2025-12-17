# NeuroCore Implementation Guide

## Quick Start for Developers

### 1. Environment Setup

**Requirements:**
- Android Studio Hedgehog (2023.1.1) or later
- Kotlin 1.9.21+
- Gradle 8.2+
- Android SDK 34 (target)
- Java JDK 11+

**Setup Steps:**
```bash
# Clone or download
git clone <repo> NeuroCore
cd NeuroCore

# Sync Gradle
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug
```

### 2. First Launch Configuration

**Step 1: Enable Accessibility Service**
```
Device Settings → Accessibility → Services
→ Find "NeuroCore" → Enable
```

**Step 2: Enable Display Over Other Apps**
```
Device Settings → Apps → Special app access → Display over other apps
→ NeuroCore → Allow
```

**Step 3: Run Hydration**
```kotlin
// Automatically triggered on first app open
// Allocates 10GB storage + initializes database
```

### 3. Testing Core Features

#### Test 1: Logic Parser
```kotlin
// Test file: tests/LogicParserTest.kt

@Test
fun testTimeCorrection() {
    val parser = LogicParser()
    
    val result1 = parser.correctTimeLogic("16:60")
    assertEquals("17:00", result1)
    
    val result2 = parser.validateAndCorrectDateTime("Meeting at 25 hours")
    assertTrue(result2.contains("1 day"))
}
```

#### Test 2: Click Dispatcher
```kotlin
// Test file: tests/ClickDispatcherTest.kt

@Test
fun testFindNodeByText() {
    // Mock AccessibilityNodeInfo
    val mockNode = mock<AccessibilityNodeInfo>()
    mockNode.text = "Play"
    
    val dispatcher = ClickDispatcher(mockAccessibilityService)
    val found = dispatcher.findNodeByText(mockNode, "Play")
    
    assertNotNull(found)
}
```

#### Test 3: Thread Manager
```kotlin
// Test file: tests/ThreadManagerTest.kt

@Test
fun testConcurrentTaskExecution() {
    val manager = ThreadManager()
    
    repeat(10) {
        manager.launchTask(AutomationTask(
            taskId = "task_$it",
            taskType = TaskType.LAUNCH_APP
        )) { result ->
            // Verify execution
        }
    }
    
    assertEquals(10, manager.getActiveTaskCount())
}
```

### 4. Integrating with IDEs (Cursor / Windsurf)

**Cursor Setup:**
```bash
# In Cursor's composer:
1. Open NeuroCore project
2. Create new message:
   "You are a Senior Android Architect. Review the CentralOrchestrator 
    and suggest improvements for handling edge cases like app not found, 
    network timeouts, etc."
3. Review suggestions
4. Apply changes to code
```

**Windsurf Setup:**
```bash
# In Windsurf cascade mode:
1. cmd+k (or ctrl+k) to open cascade
2. Ask: "Add logging throughout the execution flow"
3. Windsurf will traverse the codebase and implement
```

### 5. Manual Testing Scenarios

#### Scenario 1: Simple App Launch
```
Command: "Open Spotify"
Expected:
- PUBG app launches
- Foreground notification shows
- UI updates with active task
```

#### Scenario 2: Multi-App Automation
```
Command: "Open WhatsApp and message Steve that I'm late"
Expected:
- WhatsApp launches
- Accessibility service finds "Steve" in contacts
- Types "I'm late"
- Clicks Send
- Message sent successfully
```

#### Scenario 3: Complex Workflow with Error Correction
```
Command: "Remind me at 16:60 to call mom"
Expected:
- LogicParser detects invalid time
- Corrects to 17:00
- Creates reminder task
- Schedules for 17:00
```

#### Scenario 4: Concurrent Task Execution
```
Command: "Play music and open PUBG and search for recipe"
Expected:
- All 3 tasks launch simultaneously
- No blocking between tasks
- Dashboard shows 3 active tasks
- Results return independently
```

### 6. Debugging Tips

**Enable Verbose Logging:**
```kotlin
// In MainActivity.onCreate()
Timber.plant(Timber.DebugTree())
Timber.d("NeuroCore initialized")

// Watch logs in Logcat
// adb logcat | grep NeuroCore
```

**Dump UI Hierarchy:**
```kotlin
// When automation seems stuck, dump the current screen:
val hierarchy = clickDispatcher.dumpUIHierarchy()
Timber.d("UI Hierarchy:\n$hierarchy")

// This shows all clickable elements visible on screen
```

**Test Accessibility Service:**
```bash
# Check if service is enabled
adb shell settings get secure enabled_accessibility_services

# Should include: com.neurocore/.services.NeuroAccessibilityService
```

### 7. Performance Profiling

**Monitor Memory Usage:**
```kotlin
// Check memory pressure
val runtime = Runtime.getRuntime()
val usedMemory = runtime.totalMemory() - runtime.freeMemory()
Timber.d("Memory used: ${usedMemory / 1024 / 1024}MB")
```

**Monitor Task Completion Time:**
```kotlin
// Execution time is already tracked
val result = orchestrator.executeTask(task)
Timber.d("Task took ${result.executionTimeMs}ms")

// Aim for < 5 seconds per task
```

### 8. Common Issues & Solutions

**Issue: Accessibility Service Not Detecting Clicks**
```
Solution:
1. Ensure service is enabled in Settings
2. Check canPerformGestures = true in config
3. Verify target app doesn't have gesture blocking
4. Try ACTION_CLICK on node instead of gesture
```

**Issue: Tasks Keep Getting Cancelled**
```
Solution:
1. Check system memory is > 500MB free
2. Ensure Foreground Service is running
3. Increase MAX_CONCURRENT_TASKS if device supports
4. Profile with Android Profiler
```

**Issue: WhatsApp Message Not Sending**
```
Solution:
1. Verify recipient exists in contacts
2. Wait for keyboard to appear before typing
3. Add delay between click and type action
4. Check network connectivity
```

## Advanced: Custom Model Integration

To integrate a local LLM (Llama-3-8B quantized):

### Step 1: Download Model
```bash
# From HuggingFace
wget https://huggingface.co/TheBloke/Llama-2-7B-GGUF/resolve/main/llama-2-7b.Q4_K_M.gguf

# Size: ~4GB, download to device storage
adb push llama-2-7b.Q4_K_M.gguf /data/local/tmp/
```

### Step 2: Create Model Manager
```kotlin
// models/LLMManager.kt
class LLMManager {
    suspend fun parseCommand(input: String): TaskList {
        // Call ONNX Runtime inference
        val output = inferenceEngine.run(input)
        return parseOutput(output)
    }
}
```

### Step 3: Integrate with Parser
```kotlin
// ai/LogicParser.kt
val llmManager = LLMManager()
val structured = llmManager.parseCommand(rawInput)
// Use structured output for task splitting
```

## Testing Checklist

- [ ] Build succeeds without errors
- [ ] Accessibility service enabled
- [ ] Overlay permission granted
- [ ] Hydration completes successfully
- [ ] Dashboard displays all components
- [ ] Simple app launch works
- [ ] Message sending works with accessibility
- [ ] Logic parser corrects invalid times
- [ ] Multiple tasks run concurrently
- [ ] Tasks complete and report results
- [ ] Foreground service stays alive
- [ ] No crashes on app rotation
- [ ] Memory usage stays < 500MB
- [ ] Task timeout doesn't cause ANR

## Build & Release

### Debug Build
```bash
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

### Release Build
```bash
./gradlew assembleRelease
# Output: app/build/outputs/apk/release/app-release.apk
# Size: ~200MB (before model compression)
```

### Install on Device
```bash
# Debug
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Release  
adb install -r app/build/outputs/apk/release/app-release.apk
```

---

**Need help?** Review code comments in each file—they contain detailed implementation notes.
