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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ConnectionStatus
import com.example.ui.MainViewModel
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandNavyHeading
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.CardBorderLight
import com.example.ui.theme.EmeraldConnected
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.RedDisconnected
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextSlate600

@Composable
fun SecurityLeakScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val leakItems by viewModel.leakTestItems.collectAsStateWithLifecycle()
    val isTesting by viewModel.isTestingLeaks.collectAsStateWithLifecycle()
    val connectionStatus by viewModel.connectionStatus.collectAsStateWithLifecycle()
    val selectedServer by viewModel.selectedServer.collectAsStateWithLifecycle()

    val isConnected = connectionStatus == ConnectionStatus.CONNECTED

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag("security_leak_screen")
    ) {
        // Title Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = "Privacy & Leak Audit",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandNavyHeading
                )
                Text(
                    text = "Real-time verification of DNS, IP & WebRTC leaks",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Shield Overview Banner
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = if (isConnected) Color(0xFFD1FAE5) else Color(0xFFFEE2E2),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (isConnected) EmeraldConnected.copy(alpha = 0.5f) else RedDisconnected.copy(alpha = 0.4f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(18.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(
                            if (isConnected) EmeraldConnected.copy(alpha = 0.2f) else RedDisconnected.copy(alpha = 0.2f)
                        )
                ) {
                    Icon(
                        imageVector = if (isConnected) Icons.Default.Shield else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (isConnected) EmeraldGlow else RedDisconnected,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = if (isConnected) "PRIVACY SHIELD ACTIVE" else "PRIVACY COMPROMISED",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isConnected) EmeraldGlow else RedDisconnected,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isConnected) "Zero Leaks Detected (100% Encrypted)" else "Your Real IP & DNS Are Exposed",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandNavyHeading
                    )
                    Text(
                        text = if (isConnected) "Connected to ${selectedServer.city} (${selectedServer.ipAddress})" else "Connect to Pulse VPN to cloak your identity",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Re-run Audit Button
        Button(
            onClick = { viewModel.runLeakAudit() },
            enabled = !isTesting,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SurfaceWhite),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderLight),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("run_leak_audit_button")
        ) {
            if (isTesting) {
                CircularProgressIndicator(
                    color = BrandBluePrimary,
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Analyzing Network Vectors...", color = TextPrimary, fontSize = 13.sp)
            } else {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    tint = BrandBluePrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Run Comprehensive Leak Audit", color = BrandBluePrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "SECURITY AUDIT BREAKDOWN",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = TextSecondary,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // List of leak test items in pristine white cards
        leakItems.forEach { item ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (item.isSecure) CardBorderLight else RedDisconnected.copy(alpha = 0.3f)
                ),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (item.isSecure) Icons.Default.CheckCircle else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (item.isSecure) EmeraldGlow else RedDisconnected,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = item.testName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandNavyHeading
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = (if (item.isSecure) Color(0xFFD1FAE5) else Color(0xFFFEE2E2))
                        ) {
                            Text(
                                text = if (item.isSecure) "SECURE" else "VULNERABLE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (item.isSecure) EmeraldGlow else RedDisconnected,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = item.result,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (item.isSecure) BrandBluePrimary else RedDisconnected
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = item.detail,
                        fontSize = 11.sp,
                        color = TextSecondary,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}
