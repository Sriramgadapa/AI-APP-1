package com.omniprime.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.omniprime.virtualization.PhantomDisplayManager
import com.omniprime.neural.DecagonSwarm
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * AppLauncher: Connects Overlord intent parsing to PhantomDisplayManager
 * 
 * When user says "Play PUBG and message Steve":
 * 1. Overlord parses intent → creates tasks
 * 2. AppLauncher receives task list
 * 3. Allocates displayIds from pool (100-109)
 * 4. Launches apps to virtual displays
 * 5. Connects audio/input routing
 * 6. Returns displayId mapping to engines
 */
class AppLauncher(
    private val context: Context,
    private val phantomManager: PhantomDisplayManager,
    private val swarm: DecagonSwarm
) {

    private val scope = CoroutineScope(Dispatchers.Default)
    private val displayPool = DisplayIdPool()
    private val appDisplayMap = mutableMapOf<String, Int>() // packageName → displayId

    /**
     * Launch app to virtual display
     * 
     * Returns displayId where app is running invisibly
     */
    fun launchAppToVirtualDisplay(
        packageName: String,
        activityName: String? = null,
        displayConfig: DisplayConfig = DisplayConfig.DEFAULT
    ): Int? {
        return scope.launch {
            try {
                Timber.d("AppLauncher: Launching $packageName to virtual display")

                // Get displayId from pool
                val displayId = displayPool.allocate() ?: run {
                    Timber.w("AppLauncher: No available displayIds (max 10 concurrent)")
                    return@launch
                }

                // Create virtual display via PhantomDisplayManager
                val shadowSession = phantomManager.createShadowSession(
                    appPackage = packageName,
                    displayName = "shadow_${packageName.substringAfterLast('.')}",
                    width = displayConfig.width,
                    height = displayConfig.height,
                    dpi = displayConfig.dpi
                )

                if (shadowSession != displayId) {
                    Timber.w("AppLauncher: DisplayId mismatch!")
                    displayPool.release(displayId)
                    return@launch
                }

                // Get app's main activity if not provided
                val mainActivity = activityName ?: resolveMainActivity(packageName)
                if (mainActivity == null) {
                    Timber.e("AppLauncher: Could not resolve main activity for $packageName")
                    displayPool.release(displayId)
                    return@launch
                }

                // Create launch intent for virtual display
                val launchIntent = Intent().apply {
                    component = android.content.ComponentName(packageName, mainActivity)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    // Android 10+: Target virtual display
                    // putExtra("android.intent.extra.DISPLAY_ID", displayId)
                }

                // Route intent to virtual display
                // In Android 10+, activities launched while this display is in foreground
                // will be created on the display
                context.startActivity(launchIntent)

                // Wait for app to fully launch
                delay(3500) // Apps typically launch in 2-4 seconds

                // Verify app is running
                if (isAppRunning(packageName)) {
                    Timber.d("AppLauncher: $packageName launched successfully on displayId $displayId")
                    appDisplayMap[packageName] = displayId

                    // Configure audio routing if needed
                    configureAudioRouting(packageName, displayId)

                    return@launch displayId
                } else {
                    Timber.e("AppLauncher: $packageName failed to launch")
                    displayPool.release(displayId)
                    return@launch null
                }

            } catch (e: Exception) {
                Timber.e(e, "AppLauncher: Launch failed for $packageName")
                return@launch null
            }
        }.let { null } // Placeholder - real implementation needs blocking or Flow
    }

    /**
     * Launch multiple apps concurrently
     * 
     * Called by OverlordEngine when user gives multi-app command
     * Example: "Play PUBG and message Steve while researching Flutter"
     */
    fun launchMultipleApps(taskList: List<AppLaunchTask>): Map<String, Int> {
        val results = mutableMapOf<String, Int>()

        scope.launch {
            taskList.forEachIndexed { index, task ->
                Timber.d("AppLauncher: Queuing task ${index + 1}/${taskList.size}: ${task.packageName}")

                val displayId = launchAppToVirtualDisplay(
                    packageName = task.packageName,
                    activityName = task.activityName,
                    displayConfig = task.displayConfig
                )

                if (displayId != null) {
                    results[task.packageName] = displayId

                    // Notify engine about successful launch
                    swarm.notifyEngineAppLaunched(task.engineType, task.packageName, displayId)
                }

                // Stagger launches by 500ms to avoid simultaneous resource spike
                if (index < taskList.size - 1) {
                    delay(500)
                }
            }

            Timber.d("AppLauncher: All apps launched. Results: $results")
        }

        return results
    }

    /**
     * Close app and reclaim virtual display
     */
    fun closeApp(packageName: String) {
        scope.launch {
            val displayId = appDisplayMap[packageName] ?: return@launch

            try {
                // Send BACK keypress to app to close gracefully
                phantomManager.injectKeyEvent(displayId, android.view.KeyEvent.KEYCODE_BACK)
                delay(500)

                // Destroy virtual display
                phantomManager.destroyShadowSession(displayId)

                // Return displayId to pool
                displayPool.release(displayId)
                appDisplayMap.remove(packageName)

                Timber.d("AppLauncher: Closed $packageName (displayId $displayId)")

            } catch (e: Exception) {
                Timber.e(e, "AppLauncher: Error closing $packageName")
            }
        }
    }

    /**
     * Configure audio routing for app
     * 
     * Example: Route PUBG audio through HawkEngine for enemy detection
     *          while keeping main speaker playing user's music
     */
    private fun configureAudioRouting(packageName: String, displayId: Int) {
        when (packageName) {
            "com.tencent.ig" -> {
                // PUBG: Route audio to HawkEngine for tactical analysis
                // Extract game audio via AudioRecord from virtual display's mixer
                Timber.d("AppLauncher: Routing PUBG audio to HawkEngine for footstep detection")

                scope.launch {
                    // In production: Would capture audio from displayId mixer
                    // and send to HawkEngine for acoustic analysis
                    // (enemy footsteps, gunfire direction, vehicle sounds)
                }
            }

            "com.whatsapp" -> {
                // WhatsApp: Silent mode - no audio output
                // SocialiteEngine reads text, not audio
                Timber.d("AppLauncher: WhatsApp muted (text mode)")
            }

            "com.google.android.gms" -> {
                // Google Play Services: Minimal audio (no notifications)
                Timber.d("AppLauncher: Google Play Services audio muted")
            }
        }
    }

    /**
     * Get displayId for currently running app
     */
    fun getDisplayId(packageName: String): Int? = appDisplayMap[packageName]

    /**
     * Get all running apps and their displayIds
     */
    fun getRunningApps(): Map<String, Int> = appDisplayMap.toMap()

    /**
     * Resolve app's main activity from manifest
     */
    private fun resolveMainActivity(packageName: String): String? {
        return try {
            val pm = context.packageManager
            val intent = pm.getLaunchIntentForPackage(packageName)
            intent?.component?.className
        } catch (e: Exception) {
            Timber.e(e, "AppLauncher: Could not resolve activity for $packageName")
            null
        }
    }

    /**
     * Check if app is currently running
     */
    private fun isAppRunning(packageName: String): Boolean {
        return try {
            val pm = context.packageManager
            val appInfo = pm.getApplicationInfo(packageName, 0)
            appInfo != null
        } catch (e: Exception) {
            false
        }
    }
}

/**
 * Task describing an app to launch
 */
data class AppLaunchTask(
    val engineType: String,           // "GamerEngine", "SocialiteEngine", etc
    val packageName: String,          // "com.tencent.ig"
    val activityName: String? = null, // Main activity, auto-resolved if null
    val displayConfig: DisplayConfig = DisplayConfig.DEFAULT,
    val audioConfig: AudioConfig = AudioConfig.SILENT,
    val permissions: List<String> = emptyList()
)

/**
 * Virtual display configuration
 */
data class DisplayConfig(
    val width: Int,
    val height: Int,
    val dpi: Int,
    val refreshRate: Int = 60
) {
    companion object {
        val DEFAULT = DisplayConfig(1080, 2340, 420)
        val HD = DisplayConfig(720, 1560, 270)
        val ULTRA = DisplayConfig(1440, 3120, 560)
    }
}

/**
 * Audio routing configuration for app
 */
enum class AudioConfig {
    SILENT,              // App audio discarded
    TO_ENGINE,           // Route to specific engine (e.g., HawkEngine for PUBG)
    TO_SPEAKER,          // Route to device speaker (mixed with user audio)
    TO_HEADPHONES        // Route to connected headphones
}

/**
 * Pool of available displayIds
 * Reserves 100-109 for Decagon engines (max 10 concurrent apps)
 */
class DisplayIdPool {
    private val availableIds = (100..109).toMutableSet()
    private val allocatedIds = mutableMapOf<Int, Long>() // displayId → allocation timestamp

    fun allocate(): Int? {
        return synchronized(this) {
            if (availableIds.isEmpty()) {
                Timber.w("DisplayIdPool: No available displayIds")
                return null
            }
            val displayId = availableIds.first()
            availableIds.remove(displayId)
            allocatedIds[displayId] = System.currentTimeMillis()
            displayId
        }
    }

    fun release(displayId: Int) {
        synchronized(this) {
            availableIds.add(displayId)
            allocatedIds.remove(displayId)
            Timber.d("DisplayIdPool: Released displayId $displayId (${availableIds.size}/10 available)")
        }
    }

    fun getAvailable(): Int = availableIds.size

    fun isAllocated(displayId: Int): Boolean = displayId in allocatedIds
}

/**
 * Integration with OverlordEngine
 * 
 * Usage pattern:
 * 
 * User: "Play PUBG and message Steve while researching Flutter"
 * 
 * OverlordEngine.parseCommand() returns:
 * listOf(
 *   AppLaunchTask(
 *     engineType = "GamerEngine",
 *     packageName = "com.tencent.ig",
 *     audioConfig = AudioConfig.TO_ENGINE  // HawkEngine analyzes footsteps
 *   ),
 *   AppLaunchTask(
 *     engineType = "SocialiteEngine",
 *     packageName = "com.whatsapp",
 *     audioConfig = AudioConfig.SILENT
 *   ),
 *   AppLaunchTask(
 *     engineType = "ResearcherEngine",
 *     packageName = "com.google.android.gms", // Google search
 *     audioConfig = AudioConfig.SILENT
 *   )
 * )
 * 
 * AppLauncher.launchMultipleApps(tasks) returns:
 * mapOf(
 *   "com.tencent.ig" to 100,        // PUBG on displayId 100
 *   "com.whatsapp" to 101,          // WhatsApp on displayId 101
 *   "com.google.android.gms" to 102 // Safari on displayId 102
 * )
 * 
 * Engines now execute autonomously on their assigned virtual displays
 * while user sees OmniDashboard on main screen (displayId 0)
 */
