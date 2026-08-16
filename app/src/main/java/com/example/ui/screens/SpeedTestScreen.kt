package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel
import com.example.ui.components.SpeedGaugeMeter
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandNavyHeading
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.CardBorderLight
import com.example.ui.theme.EmeraldConnected
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextSlate600
import com.example.vpn.SpeedTestPhase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SpeedTestScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val speedState by viewModel.speedTestState.collectAsStateWithLifecycle()
    val speedHistory by viewModel.speedTestHistory.collectAsStateWithLifecycle()
    val selectedServer by viewModel.selectedServer.collectAsStateWithLifecycle()

    val isRunning = speedState.phase != SpeedTestPhase.IDLE && speedState.phase != SpeedTestPhase.COMPLETED

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag("speed_test_screen")
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = "Speed & Diagnostic Suite",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandNavyHeading
                )
                Text(
                    text = "Testing node: ${selectedServer.city}, ${selectedServer.country} ${selectedServer.flagEmoji}",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            if (speedHistory.isNotEmpty()) {
                IconButton(onClick = { viewModel.clearSpeedTestHistory() }) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = "Clear History",
                        tint = TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Phase Status Label
        Text(
            text = when (speedState.phase) {
                SpeedTestPhase.IDLE -> "READY TO RUN DIAGNOSTIC"
                SpeedTestPhase.TESTING_PING -> "1/3 MEASURING LATENCY & JITTER..."
                SpeedTestPhase.TESTING_DOWNLOAD -> "2/3 MEASURING DOWNLOAD SPEED..."
                SpeedTestPhase.TESTING_UPLOAD -> "3/3 MEASURING UPLOAD BANDWIDTH..."
                SpeedTestPhase.COMPLETED -> "DIAGNOSTIC TEST COMPLETE"
            },
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = when (speedState.phase) {
                SpeedTestPhase.COMPLETED -> EmeraldGlow
                SpeedTestPhase.IDLE -> TextSecondary
                else -> BrandBluePrimary
            },
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Speed Gauge Meter on White Surface
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceCard,
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderLight),
            shadowElevation = 1.dp,
            modifier = Modifier.padding(vertical = 6.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(16.dp)
            ) {
                SpeedGaugeMeter(
                    currentSpeedMbps = speedState.currentSpeedMbps
                )
            }
        }

        // Linear Progress
        if (isRunning) {
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { speedState.progress },
                color = BrandBluePrimary,
                trackColor = Color(0xFFE2E8F0),
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Test Action Button
        Button(
            onClick = {
                if (isRunning) {
                    viewModel.resetSpeedTest()
                } else {
                    viewModel.runSpeedTest()
                }
            },
            enabled = !isRunning,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = BrandBluePrimary,
                disabledContainerColor = BrandBluePrimary.copy(alpha = 0.5f)
            ),
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(52.dp)
                .testTag("run_speed_test_button")
        ) {
            Icon(
                imageVector = if (speedState.phase == SpeedTestPhase.COMPLETED) Icons.Default.Refresh else Icons.Default.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (speedState.phase == SpeedTestPhase.COMPLETED) "Test Again" else if (isRunning) "Testing..." else "Start Speed Test",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 4 Metrics Grid (Ping, Jitter, Download, Upload) in clean white cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SpeedMetricCard(
                title = "PING",
                value = if (speedState.pingMs > 0) "${speedState.pingMs} ms" else "--",
                icon = Icons.Default.Wifi,
                color = StatusOnline,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            SpeedMetricCard(
                title = "JITTER",
                value = if (speedState.jitterMs > 0) "${speedState.jitterMs} ms" else "--",
                icon = Icons.Default.Speed,
                color = StatusWarning,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            SpeedMetricCard(
                title = "DOWNLOAD",
                value = if (speedState.downloadSpeedMbps > 0) String.format("%.1f", speedState.downloadSpeedMbps) else "--",
                unit = "Mbps",
                icon = Icons.Default.ArrowDownward,
                color = BrandBluePrimary,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            SpeedMetricCard(
                title = "UPLOAD",
                value = if (speedState.uploadSpeedMbps > 0) String.format("%.1f", speedState.uploadSpeedMbps) else "--",
                unit = "Mbps",
                icon = Icons.Default.ArrowUpward,
                color = EmeraldConnected,
                modifier = Modifier.weight(1f)
            )
        }

        // Quality Certification Banner when completed
        if (speedState.phase == SpeedTestPhase.COMPLETED && speedState.grade.isNotBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFD1FAE5),
                border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldConnected.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldGlow,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "NETWORK RATING",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGlow,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = speedState.grade,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandNavyHeading
                        )
                    }
                }
            }
        }

        // Recent Speed Tests Section
        if (speedHistory.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "RECENT TEST HISTORY",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = TextSecondary,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(10.dp))

            val dateFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }

            speedHistory.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCard,
                    border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderLight),
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Column {
                            Text(
                                text = item.serverLocation,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandNavyHeading
                            )
                            Text(
                                text = dateFormat.format(Date(item.timestamp)),
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "↓ ${String.format("%.1f", item.downloadSpeedMbps)} Mbps",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandBluePrimary
                                )
                                Text(
                                    text = "↑ ${String.format("%.1f", item.uploadSpeedMbps)} Mbps • ${item.pingMs}ms",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
private fun SpeedMetricCard(
    title: String,
    value: String,
    unit: String = "",
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderLight),
        shadowElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = BrandNavyHeading
            )
            if (unit.isNotBlank()) {
                Text(
                    text = unit,
                    fontSize = 9.sp,
                    color = TextMuted
                )
            }
        }
    }
}
