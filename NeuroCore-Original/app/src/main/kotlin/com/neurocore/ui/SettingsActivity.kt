package com.neurocore.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import timber.log.Timber

/**
 * SettingsActivity: Configure permissions and system settings
 */
class SettingsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SettingsScreen(context = this)
        }
    }
}

@Composable
fun SettingsScreen(context: android.content.Context) {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF1a1a1a)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Header
                Text(
                    "Settings",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00ff00),
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                Divider(color = Color(0xFF333333))

                // Permissions Section
                SettingCategory("Required Permissions")

                PermissionItem(
                    title = "Accessibility Service",
                    description = "Required for automating interactions with other apps",
                    icon = "●"
                ) {
                    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    context.startActivity(intent)
                }

                PermissionItem(
                    title = "Display Over Other Apps",
                    description = "Allows floating overlay for status display",
                    icon = "●"
                ) {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    }
                }

                PermissionItem(
                    title = "Device Admin",
                    description = "Optional for advanced device control",
                    icon = "○"
                ) {
                    // Device admin setup code
                    Timber.d("Device admin activation requested")
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Storage Section
                SettingCategory("Storage Configuration")

                SettingItem(
                    title = "Model Storage",
                    value = "5GB reserved",
                    icon = "⚙"
                )

                SettingItem(
                    title = "OS Images",
                    value = "5GB reserved",
                    icon = "⚙"
                )

                SettingItem(
                    title = "Database",
                    value = "Ready",
                    icon = "✓"
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Threading Section
                SettingCategory("Threading Configuration")

                SettingItem(
                    title = "Max Concurrent Tasks",
                    value = "10",
                    icon = "◆"
                )

                SettingItem(
                    title = "Thread Pool Size",
                    value = "Adaptive",
                    icon = "◆"
                )

                Spacer(modifier = Modifier.height(24.dp))

                // About Section
                SettingCategory("About")

                SettingItem(
                    title = "NeuroCore Version",
                    value = "1.0.0",
                    icon = "ℹ"
                )

                SettingItem(
                    title = "Build Date",
                    value = "2025-12-05",
                    icon = "ℹ"
                )
            }
        }
    }
}

@Composable
fun SettingCategory(title: String) {
    Text(
        title,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF00ff00),
        modifier = Modifier.padding(vertical = 12.dp)
    )
}

@Composable
fun PermissionItem(
    title: String,
    description: String,
    icon: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF2a2a2a), shape = RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            icon,
            fontSize = 16.sp,
            color = Color(0xFF00ff00),
            modifier = Modifier.padding(end = 12.dp)
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                description,
                fontSize = 11.sp,
                color = Color(0xFF888888)
            )
        }

        Text(
            "→",
            fontSize = 14.sp,
            color = Color(0xFF666666)
        )
    }

    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
fun SettingItem(
    title: String,
    value: String,
    icon: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF2a2a2a), shape = RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Text(
                icon,
                fontSize = 16.sp,
                color = Color(0xFF00ff00),
                modifier = Modifier.padding(end = 12.dp)
            )

            Text(
                title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Text(
            value,
            fontSize = 12.sp,
            color = Color(0xFF00ff00)
        )
    }

    Spacer(modifier = Modifier.height(8.dp))
}
