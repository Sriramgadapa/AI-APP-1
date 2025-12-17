package com.neurocore.ui

import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.neurocore.automation.CentralOrchestrator
import timber.log.Timber
import android.app.Activity
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.content.Context
import com.neurocore.services.NeuroForegroundService

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)

        Timber.d("MainActivity created")

        // Check and request permissions on first launch
        checkAndRequestPermissions()

        setContent {
            NeuroCoreDashboard(context = this)
        }
    }

    private fun checkAndRequestPermissions() {
        // Start foreground service
        val serviceIntent = Intent(this, NeuroForegroundService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }

        // Check accessibility service
        if (!isAccessibilityServiceEnabled()) {
            // Prompt user to enable
            Timber.w("Accessibility Service not enabled")
        }

        // Check overlay permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                Timber.w("Overlay permission not granted")
            }
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val accessibilityManager = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        return accessibilityManager.isEnabled
    }
}

@Composable
fun NeuroCoreDashboard(context: Context) {
    val viewModel: DashboardViewModel = viewModel()

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF1a1a1a)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Text(
                    "NeuroCore",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00ff00),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    "Automation Suite v1.0",
                    fontSize = 12.sp,
                    color = Color(0xFF888888),
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                Divider(color = Color(0xFF333333))

                // Status Section
                StatusSection(viewModel = viewModel)

                Spacer(modifier = Modifier.height(24.dp))

                // Command Input
                CommandInputSection(context = context, viewModel = viewModel)

                Spacer(modifier = Modifier.height(24.dp))

                // Active Tasks
                ActiveTasksSection(viewModel = viewModel)

                Spacer(modifier = Modifier.height(24.dp))

                // Settings
                SettingsSection(context = context)
            }
        }
    }
}

@Composable
fun StatusSection(viewModel: DashboardViewModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF2a2a2a), shape = RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Text(
            "System Status",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        StatusItem("Accessibility Service", viewModel.isAccessibilityEnabled)
        StatusItem("Foreground Service", viewModel.isForegroundServiceRunning)
        StatusItem("Threading Manager", viewModel.isThreadManagerActive)
        StatusItem("Logic Parser", true)
    }
}

@Composable
fun StatusItem(label: String, isEnabled: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "●",
            fontSize = 12.sp,
            color = if (isEnabled) Color(0xFF00ff00) else Color(0xFFff0000),
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(
            label,
            fontSize = 12.sp,
            color = Color(0xFFcccccc)
        )
    }
}

@Composable
fun CommandInputSection(context: Context, viewModel: DashboardViewModel) {
    var commandText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF2a2a2a), shape = RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Text(
            "Voice Command Parser",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        TextField(
            value = commandText,
            onValueChange = { commandText = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            placeholder = { Text("Enter command: Open PUBG and play ranked...") },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF1a1a1a),
                unfocusedContainerColor = Color(0xFF1a1a1a),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                if (commandText.isNotEmpty()) {
                    viewModel.executeCommand(context, commandText)
                    commandText = ""
                }
            },
            modifier = Modifier
                .align(Alignment.End)
                .height(40.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00ff00),
                contentColor = Color(0xFF000000)
            )
        ) {
            Text("Execute", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ActiveTasksSection(viewModel: DashboardViewModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF2a2a2a), shape = RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Text(
            "Active Tasks (${viewModel.activeTasks.size})",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (viewModel.activeTasks.isEmpty()) {
            Text(
                "No active tasks",
                fontSize = 12.sp,
                color = Color(0xFF888888)
            )
        } else {
            viewModel.activeTasks.forEach { task ->
                Text(
                    "• $task",
                    fontSize = 11.sp,
                    color = Color(0xFF00ff00),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun SettingsSection(context: Context) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF2a2a2a), shape = RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Text(
            "Configuration",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        SettingButton("Enable Accessibility Service") {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            context.startActivity(intent)
        }

        SettingButton("Request Overlay Permission") {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
            context.startActivity(intent)
        }

        SettingButton("Storage Setup") {
            // Navigate to HydrationActivity
            val intent = Intent(context, HydrationActivity::class.java)
            context.startActivity(intent)
        }
    }
}

@Composable
fun SettingButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .padding(vertical = 4.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF333333),
            contentColor = Color.White
        )
    ) {
        Text(label, fontSize = 11.sp)
    }
}

class DashboardViewModel : ViewModel() {
    var isAccessibilityEnabled by mutableStateOf(false)
    var isForegroundServiceRunning by mutableStateOf(false)
    var isThreadManagerActive by mutableStateOf(false)
    var activeTasks by mutableStateOf<List<String>>(emptyList())

    private var orchestrator: CentralOrchestrator? = null

    fun executeCommand(context: Context, command: String) {
        if (orchestrator == null) {
            orchestrator = CentralOrchestrator(context)
        }

        orchestrator?.executeVoiceCommand(command) { result ->
            Timber.d("Command result: ${result.message}")
        }

        // Update active tasks
        activeTasks = orchestrator?.getActiveTasks() ?: emptyList()
    }

    override fun onCleared() {
        super.onCleared()
        orchestrator?.shutdown()
    }
}
