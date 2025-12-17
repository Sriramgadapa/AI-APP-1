package com.omniprime.ui

import android.graphics.Paint
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import timber.log.Timber

/**
 * OmniDashboard: Real-time system visualization
 * 
 * Shows:
 * - Fractal progress bar for GenesisService (24h cycle)
 * - 10 neural engine status cards with live metrics
 * - Active command display
 * - System health overview
 */
@Composable
fun OmniDashboard(
    genesisProgress: Float = 0.65f,
    genesisPhase: String = "SOCIAL GRAPH",
    engineStats: List<EngineStatus> = createMockEngines()
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0E27)) // Deep space blue-black
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header
            HeaderSection(genesisProgress, genesisPhase)

            // Fractal Progress Bar
            FractalProgressBar(progress = genesisProgress)

            // Active Command Display
            ActiveCommandCard()

            // Neural Engines Grid
            EnginesStatusGrid(engines = engineStats)

            // System Health Footer
            SystemHealthFooter()

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun HeaderSection(progress: Float, phase: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "OMNI-PRIME",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF00FF88),
            letterSpacing = 3.sp
        )

        Text(
            text = "Level 5 Autonomous Operating System",
            fontSize = 12.sp,
            color = Color(0xFF00FF88).copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Genesis Phase Display
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1A1F3A), shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "GENESIS CYCLE",
                    fontSize = 10.sp,
                    color = Color(0xFF888899),
                    letterSpacing = 1.sp
                )
                Text(
                    text = phase,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00FF88)
                )
            }

            Text(
                text = "${(progress * 100).toInt()}%",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00DDFF)
            )
        }
    }
}

@Composable
fun FractalProgressBar(progress: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .padding(16.dp)
            .background(Color(0xFF1A1F3A), shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
            .drawBehind {
                drawFractalProgressBar(progress)
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            // Layer 1: Outer progress bar
            ProgressLayer(progress = progress, label = "HOURS", color = Color(0xFF00FF88), scale = 1.0f)
            Spacer(modifier = Modifier.height(8.dp))

            // Layer 2: Middle detail
            ProgressLayer(progress = progress * 0.95f, label = "PHASES", color = Color(0xFF00DDFF), scale = 0.95f)
            Spacer(modifier = Modifier.height(8.dp))

            // Layer 3: Inner fractal detail
            ProgressLayer(progress = progress * 0.97f, label = "CYCLES", color = Color(0xFF00FFFF).copy(alpha = 0.7f), scale = 0.90f)
        }
    }
}

@Composable
fun ProgressLayer(progress: Float, label: String, color: Color, scale: Float) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            fontSize = 8.sp,
            color = color.copy(alpha = 0.6f),
            modifier = Modifier.width(50.dp)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .height((8 * scale).dp)
                .background(Color(0xFF0A0E27), shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
        ) {
            // Animated fill
            val animatedProgress by animateFloatAsState(
                targetValue = progress,
                animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
            )

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .background(color, shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
            )
        }
    }
}

fun DrawScope.drawFractalProgressBar(progress: Float) {
    val width = size.width
    val height = size.height
    val center = Offset(width / 2, height / 2)

    // Outer ring
    drawCircle(
        color = Color(0xFF00FF88).copy(alpha = 0.1f),
        radius = 50f,
        center = center
    )

    // Progress ring (animated)
    val progressAngle = progress * 360f
    val sweepAngle = progressAngle

    // Middle ring
    drawCircle(
        color = Color(0xFF00DDFF).copy(alpha = 0.05f),
        radius = 35f,
        center = center
    )

    // Inner ring
    drawCircle(
        color = Color(0xFF00FFFF).copy(alpha = 0.03f),
        radius = 20f,
        center = center
    )
}

@Composable
fun ActiveCommandCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1A1F3A), shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "ACTIVE COMMANDS",
                fontSize = 10.sp,
                color = Color(0xFF888899),
                letterSpacing = 1.sp
            )

            CommandLine(
                engine = "GAMER",
                action = "TACTICAL ENGAGEMENT",
                status = "EXECUTING",
                statusColor = Color(0xFF00FF88)
            )

            CommandLine(
                engine = "SOCIALITE",
                action = "MESSAGE TO STEVE",
                status = "QUEUED",
                statusColor = Color(0xFF00DDFF)
            )

            CommandLine(
                engine = "RESEARCHER",
                action = "WEB SEARCH",
                status = "THINKING",
                statusColor = Color(0xFFFFAA00)
            )
        }
    }
}

@Composable
fun CommandLine(engine: String, action: String, status: String, statusColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "[$engine]",
                fontSize = 9.sp,
                color = Color(0xFF00FF88),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = action,
                fontSize = 11.sp,
                color = Color.White
            )
        }

        Text(
            text = status,
            fontSize = 9.sp,
            color = statusColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun EnginesStatusGrid(engines: List<EngineStatus>) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "NEURAL ENGINES (10/10 ACTIVE)",
            fontSize = 10.sp,
            color = Color(0xFF888899),
            letterSpacing = 1.sp,
            modifier = Modifier.padding(start = 16.dp)
        )

        // 5x2 Grid
        for (i in engines.indices step 2) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EngineStatusCard(engines[i], modifier = Modifier.weight(1f))
                if (i + 1 < engines.size) {
                    EngineStatusCard(engines[i + 1], modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun EngineStatusCard(engine: EngineStatus, modifier: Modifier = Modifier) {
    val cpuColor = when {
        engine.cpuLoad > 0.7f -> Color(0xFFFF0088)
        engine.cpuLoad > 0.5f -> Color(0xFFFFAA00)
        else -> Color(0xFF00FF88)
    }

    Box(
        modifier = modifier
            .background(Color(0xFF1A1F3A), shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Engine name
            Text(
                text = engine.name.uppercase(),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00FF88)
            )

            // CPU meter
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "CPU",
                    fontSize = 7.sp,
                    color = Color(0xFF888899)
                )

                Box(
                    modifier = Modifier
                        .height(4.dp)
                        .weight(1f)
                        .background(Color(0xFF0A0E27), shape = androidx.compose.foundation.shape.RoundedCornerShape(2.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(engine.cpuLoad)
                            .background(cpuColor, shape = androidx.compose.foundation.shape.RoundedCornerShape(2.dp))
                    )
                }

                Text(
                    text = "${(engine.cpuLoad * 100).toInt()}%",
                    fontSize = 7.sp,
                    color = cpuColor
                )
            }

            // Memory info
            Text(
                text = "MEM ${engine.memoryMb}MB",
                fontSize = 7.sp,
                color = Color(0xFF888899)
            )

            // Status dot + timestamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .background(Color(0xFF00FF88), shape = androidx.compose.foundation.shape.CircleShape)
                )
                Text(
                    text = "${engine.lastHeartbeatMs}ms ago",
                    fontSize = 7.sp,
                    color = Color(0xFF888899)
                )
            }
        }
    }
}

@Composable
fun SystemHealthFooter() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1A1F3A), shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HealthStat(label = "UPTIME", value = "18h 42m", color = Color(0xFF00FF88))
            HealthStat(label = "MEMORY", value = "512MB / 2GB", color = Color(0xFF00DDFF))
            HealthStat(label = "HEALTH", value = "99.8%", color = Color(0xFF00FF88))
        }
    }
}

@Composable
fun HealthStat(label: String, value: String, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 8.sp,
            color = Color(0xFF888899),
            letterSpacing = 1.sp
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

// Data class for engine status
data class EngineStatus(
    val name: String,
    val cpuLoad: Float,    // 0.0 to 1.0
    val memoryMb: Int,
    val lastHeartbeatMs: Long
)

fun createMockEngines(): List<EngineStatus> {
    return listOf(
        EngineStatus("Overlord", 0.45f, 128, 12),
        EngineStatus("Gamer", 0.85f, 256, 8),
        EngineStatus("Socialite", 0.32f, 96, 45),
        EngineStatus("Researcher", 0.28f, 112, 23),
        EngineStatus("Coder", 0.15f, 64, 234),
        EngineStatus("DJ", 0.05f, 48, 1023),
        EngineStatus("Hawk", 0.72f, 192, 19),
        EngineStatus("Vault", 0.08f, 32, 5002),
        EngineStatus("Broker", 0.12f, 80, 3421),
        EngineStatus("Architect", 0.35f, 104, 156)
    )
}
