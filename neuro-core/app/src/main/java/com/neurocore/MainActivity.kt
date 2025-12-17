package com.neurocore

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.neurocore.services.NeuroBackgroundService
import com.neurocore.services.NeuroAccessibilityService
import com.neurocore.logic.CommandRouter

class MainActivity : ComponentActivity() {
    companion object {
        var accessibilityService: NeuroAccessibilityService? = null
        var decagonCore: com.neurocore.decagon.DecagonCore? = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Request critical permissions on first run
        requestAllPermissions()
        
        // Start "The Manager"
        val intent = Intent(this, NeuroBackgroundService::class.java)
        startForegroundService(intent)

        // Initialize the Neural Grid (100 Engines)
        val kernel = com.neurocore.logic.MultiAgentKernel()
        kernel.initializeGrid()
        
        // 🔟 INITIALIZE DECAGON HIVE MIND
        decagonCore = com.neurocore.decagon.DecagonCore(this)
        Log.d("MainActivity", "🔟 OMNI-PRIME Decagon initialized!")

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Dashboard()
                }
            }
        }
    }

    private fun requestAllPermissions() {
        // Request storage permissions
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            if (!android.os.Environment.isExternalStorageManager()) {
                try {
                    val intent = Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                    intent.data = android.net.Uri.parse("package:$packageName")
                    startActivity(intent)
                } catch (e: Exception) {
                    Log.e("NeuroCore", "Failed to request storage permission: ${e.message}")
                }
            }
        }

        // Request overlay permission
        if (!android.provider.Settings.canDrawOverlays(this)) {
            val intent = Intent(
                android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                android.net.Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }

        // Request usage stats permission
        try {
            val intent = Intent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS)
            startActivity(intent)
        } catch (e: Exception) {
            Log.e("NeuroCore", "Failed to request usage stats: ${e.message}")
        }
    }
    
    @Composable
    fun Dashboard() {
        var commandText by remember { mutableStateOf("") }
        var statusText by remember { mutableStateOf("Ready") }

        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "NeuroCore Control Panel", style = MaterialTheme.typography.headlineMedium)
            
            Spacer(modifier = Modifier.height(10.dp))
            
            // DECAGON STATUS
            decagonCore?.let { decagon ->
                val stats = decagon.getAllStats()
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("🔟 DECAGON HIVE MIND", style = MaterialTheme.typography.titleMedium)
                        Text("Active Engines: ${stats["active_engines"]}/${stats["total_engines"]}")
                        Text("Status: ONLINE", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Text(text = "Status: $statusText", style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(20.dp))
            
            Button(
                onClick = { 
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "1. Enable Accessibility Service")
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = commandText,
                onValueChange = { commandText = it },
                label = { Text("Enter Command") },
                placeholder = { Text("e.g., open whatsapp") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    if (accessibilityService != null) {
                        val router = CommandRouter(this@MainActivity, accessibilityService!!)
                        router.executeCommand(commandText)
                        statusText = "Executed: $commandText"
                    } else {
                        statusText = "ERROR: Enable Accessibility Service first!"
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Execute Command")
            }

            Spacer(modifier = Modifier.height(20.dp))
            
            // GENESIS CYCLE BUTTON
            Button(
                onClick = {
                    CoroutineScope(Dispatchers.Main).launch {
                        val genesis = com.neurocore.genesis.GenesisService(this@MainActivity)
                        statusText = "Genesis Cycle started - Learning your digital life..."
                        genesis.startGenesisCycle().collect { progress ->
                            statusText = "${progress.currentProgress}% - ${progress.message}"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
            ) {
                Text("🌱 Start Genesis Cycle (24h Learning)")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Example Commands:\n• open whatsapp\n• open youtube\n• go home\n• go back\n• click Send",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
