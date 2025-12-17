package com.neurocore.logic

import android.content.Context
import android.util.Log
import com.neurocore.services.NeuroAccessibilityService
import com.neurocore.hypervisor.ShadowRealmManager

/**
 * Command Router - Translates voice/text commands into system actions
 * NOW WITH SHADOW REALM SUPPORT - Run multiple apps simultaneously!
 */
class CommandRouter(
    private val context: Context,
    private val accessibilityService: NeuroAccessibilityService
) {
    private val logicEngine = LogicEngine()
    private val shadowRealmManager = ShadowRealmManager(context)

    fun executeCommand(command: String) {
        // First, sanitize the input (fixes time formats like 16:60 -> 17:00)
        val sanitized = logicEngine.sanitizeInput(command)
        val lower = sanitized.lowercase().trim()
        Log.d("NeuroCore", "Executing command: $sanitized")

        when {
            // SHADOW REALM COMMANDS (NEW!)
            lower.startsWith("shadow ") || lower.contains("background") -> {
                val appName = lower.replace("shadow ", "").replace("background ", "").replace("open ", "").replace("launch ", "")
                shadowRealmManager.launchInShadowRealm(resolvePackageName(appName))
                Log.d("NeuroCore", "🌑 Launched $appName in Shadow Realm")
            }
            
            lower.contains("show realms") || lower.contains("list shadows") -> {
                val stats = shadowRealmManager.getStats()
                Log.d("NeuroCore", "Shadow Realms: $stats")
            }
            
            // App Launching (Normal - on main screen)
            lower.startsWith("open ") || lower.startsWith("launch ") || lower.startsWith("start ") -> {
                val appName = lower.replace("open ", "").replace("launch ", "").replace("start ", "")
                accessibilityService.launchApp(appName)
            }

            // Navigation
            lower.contains("go home") || lower == "home" -> {
                accessibilityService.goHome()
            }
            lower.contains("go back") || lower == "back" -> {
                accessibilityService.goBack()
            }
            lower.contains("recent") || lower.contains("task") -> {
                accessibilityService.openRecents()
            }
            lower.contains("notification") -> {
                accessibilityService.openNotifications()
            }

            // Scrolling
            lower.contains("scroll down") -> {
                accessibilityService.scrollDown()
            }
            lower.contains("scroll up") -> {
                accessibilityService.scrollUp()
            }

            // Clicking
            lower.startsWith("click ") -> {
                val buttonText = lower.replace("click ", "")
                accessibilityService.findAndClickButton(buttonText)
            }

            else -> {
                Log.w("NeuroCore", "Unknown command: $command")
            }
        }
    }
    
    // Resolve app names to package names
    private fun resolvePackageName(appName: String): String {
        val lower = appName.lowercase()
        return when {
            lower.contains("whatsapp") -> "com.whatsapp"
            lower.contains("youtube") -> "com.google.android.youtube"
            lower.contains("chrome") -> "com.android.chrome"
            lower.contains("gmail") -> "com.google.android.gm"
            lower.contains("maps") -> "com.google.android.apps.maps"
            lower.contains("spotify") -> "com.spotify.music"
            lower.contains("instagram") -> "com.instagram.android"
            lower.contains("facebook") -> "com.facebook.katana"
            lower.contains("pubg") -> "com.tencent.ig"
            else -> appName
        }
    }
}
