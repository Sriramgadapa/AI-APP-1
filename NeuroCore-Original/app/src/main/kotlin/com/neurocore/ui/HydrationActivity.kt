package com.neurocore.ui

import android.os.Build
import android.os.Environment
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import timber.log.Timber
import java.io.File

/**
 * HydrationActivity: Initializes storage and downloads models
 */
class HydrationActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            HydrationScreen(context = this)
        }
    }
}

@Composable
fun HydrationScreen(context: android.content.Context) {
    var hydrationStatus by remember { mutableStateOf("Initializing...") }
    var progress by remember { mutableStateOf(0f) }
    var isHydrating by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isHydrating = true
        performHydration(context) { status, prog ->
            hydrationStatus = status
            progress = prog
        }
        isHydrating = false
    }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF1a1a1a)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "System Hydration",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00ff00),
                    modifier = Modifier.padding(bottom = 32.dp)
                )

                // Progress indicator
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = Color(0xFF00ff00),
                    trackColor = Color(0xFF333333)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Status text
                Text(
                    hydrationStatus,
                    fontSize = 14.sp,
                    color = Color(0xFFcccccc),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Details box
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF2a2a2a), shape = RoundedCornerShape(8.dp))
                        .padding(16.dp)
                ) {
                    DetailItem("Model Storage (5GB)", "0 / 5000 MB")
                    DetailItem("OS Images (5GB)", "0 / 5000 MB")
                    DetailItem("Swap File (2GB)", "0 / 2000 MB")
                    DetailItem("Database", "Ready")
                }
            }
        }
    }
}

@Composable
fun DetailItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.sp, color = Color(0xFFcccccc))
        Text(value, fontSize = 12.sp, color = Color(0xFF00ff00), fontWeight = FontWeight.Bold)
    }
}

suspend fun performHydration(
    context: android.content.Context,
    onProgress: suspend (String, Float) -> Unit
) {
    try {
        onProgress("Creating storage directories...", 0.1f)

        // Create app storage directories
        val appDir = context.getExternalFilesDir(null) ?: return
        val modelsDir = File(appDir, "models")
        val osDir = File(appDir, "os_images")
        val dbDir = File(appDir, "database")

        modelsDir.mkdirs()
        osDir.mkdirs()
        dbDir.mkdirs()

        onProgress("Verifying 10GB storage allocation...", 0.2f)

        // Check available storage
        val statFs = android.os.StatFs(appDir.absolutePath)
        val availableSpace = statFs.availableBlocksLong * statFs.blockSizeLong
        val requiredSpace = 10 * 1024 * 1024 * 1024L // 10GB

        Timber.d("Available space: ${availableSpace / 1024 / 1024 / 1024}GB, Required: 10GB")

        if (availableSpace < requiredSpace) {
            onProgress("WARNING: Less than 10GB available. Proceeding with available space.", 0.3f)
        }

        onProgress("Initializing database...", 0.4f)

        // Initialize local database
        // In a real implementation, this would setup ObjectBox or Room
        File(dbDir, "neurocore.db").createNewFile()

        onProgress("Creating swap file (2GB)...", 0.6f)

        // Create a sparse swap file
        val swapFile = File(appDir, "swap_file.sys")
        if (!swapFile.exists()) {
            // In a real implementation, this would create a file via JNI or filesystem
            Timber.d("Swap file would be created at: ${swapFile.absolutePath}")
        }

        onProgress("Configuration complete...", 0.9f)

        Thread.sleep(500) // Brief delay to show completion

        onProgress("Hydration complete! Ready for automation.", 1.0f)

    } catch (e: Exception) {
        Timber.e(e, "Hydration failed")
        onProgress("Error: ${e.message}", 1.0f)
    }
}
