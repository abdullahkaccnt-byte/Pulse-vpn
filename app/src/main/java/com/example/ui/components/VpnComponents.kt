package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.StarBorder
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ConnectionStatus
import com.example.data.model.VpnServer
import com.example.ui.theme.AmberConnecting
import com.example.ui.theme.BrandBlueLight
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandNavyHeading
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardBorderLight
import com.example.ui.theme.EmeraldConnected
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.RedDisconnected
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextSlate600
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VpnPowerButton(
    status: ConnectionStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "power_pulse")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (status == ConnectionStatus.CONNECTED || status == ConnectionStatus.CONNECTING) 1.12f else 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val buttonPrimaryColor by animateColorAsState(
        targetValue = when (status) {
            ConnectionStatus.CONNECTED -> EmeraldConnected
            ConnectionStatus.CONNECTING -> AmberConnecting
            ConnectionStatus.DISCONNECTING -> AmberConnecting
            ConnectionStatus.DISCONNECTED -> BrandBluePrimary
        },
        label = "btn_primary_color"
    )

    val ringColor1 by animateColorAsState(
        targetValue = when (status) {
            ConnectionStatus.CONNECTED -> Color(0xFFD1FAE5)
            ConnectionStatus.CONNECTING -> Color(0xFFFEF3C7)
            ConnectionStatus.DISCONNECTING -> Color(0xFFFEF3C7)
            ConnectionStatus.DISCONNECTED -> Color(0xFFEFF6FF)
        },
        label = "ring_color_1"
    )

    val ringColor2 by animateColorAsState(
        targetValue = when (status) {
            ConnectionStatus.CONNECTED -> Color(0xFFA7F3D0)
            ConnectionStatus.CONNECTING -> Color(0xFFFDE68A)
            ConnectionStatus.DISCONNECTING -> Color(0xFFFDE68A)
            ConnectionStatus.DISCONNECTED -> Color(0xFFDBEAFE)
        },
        label = "ring_color_2"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(200.dp)
            .testTag("vpn_power_button_container")
    ) {
        // Outer concentric ambient layer 1
        Box(
            modifier = Modifier
                .size(196.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(ringColor1.copy(alpha = pulseAlpha))
        )

        // Outer concentric ambient layer 2
        Box(
            modifier = Modifier
                .size(168.dp)
                .clip(CircleShape)
                .background(ringColor2.copy(alpha = 0.5f))
        )

        // Spinner ring when connecting
        if (status == ConnectionStatus.CONNECTING) {
            Canvas(modifier = Modifier.size(164.dp)) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(
                            Color.Transparent,
                            AmberConnecting.copy(alpha = 0.2f),
                            AmberConnecting
                        )
                    ),
                    startAngle = rotationAngle,
                    sweepAngle = 280f,
                    useCenter = false,
                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        // Elevated white disc container with soft drop shadow
        Surface(
            shape = CircleShape,
            color = SurfaceWhite,
            shadowElevation = 8.dp,
            border = androidx.compose.foundation.BorderStroke(2.dp, ringColor1),
            modifier = Modifier.size(142.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                // Main Core Interactive Button
                Surface(
                    onClick = onClick,
                    shape = CircleShape,
                    color = buttonPrimaryColor,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(118.dp)
                        .testTag("vpn_power_button")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PowerSettingsNew,
                                contentDescription = "VPN Power Switch",
                                tint = Color.White,
                                modifier = Modifier.size(38.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = when (status) {
                                    ConnectionStatus.CONNECTED -> "STOP"
                                    ConnectionStatus.CONNECTING -> "LINKING"
                                    ConnectionStatus.DISCONNECTING -> "HALTING"
                                    ConnectionStatus.DISCONNECTED -> "CONNECT"
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(
    status: ConnectionStatus,
    modifier: Modifier = Modifier
) {
    val (text, textColor, bgColor, icon) = when (status) {
        ConnectionStatus.CONNECTED -> Quadruple("PROTECTED & ENCRYPTED", EmeraldGlow, Color(0xFFD1FAE5), Icons.Default.CheckCircle)
        ConnectionStatus.CONNECTING -> Quadruple("SECURING CONNECTION...", AmberConnecting, Color(0xFFFEF3C7), Icons.Default.Bolt)
        ConnectionStatus.DISCONNECTING -> Quadruple("DISCONNECTING...", AmberConnecting, Color(0xFFFEF3C7), Icons.Default.Bolt)
        ConnectionStatus.DISCONNECTED -> Quadruple("UNPROTECTED (VULNERABLE)", RedDisconnected, Color(0xFFFEE2E2), Icons.Default.Security)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        modifier = modifier.testTag("status_badge")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                color = textColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun RealtimeSpeedGraph(
    speedHistory: List<Float>,
    modifier: Modifier = Modifier
) {
    val maxSpeed = (speedHistory.maxOrNull() ?: 10f).coerceAtLeast(10f)

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        if (speedHistory.isEmpty()) return@Canvas

        val stepX = width / (speedHistory.size - 1).coerceAtLeast(1)
        val path = Path()
        val fillPath = Path()

        fillPath.moveTo(0f, height)

        speedHistory.forEachIndexed { index, speed ->
            val x = index * stepX
            val normalized = (speed / maxSpeed).coerceIn(0f, 1f)
            val y = height - (normalized * (height - 8.dp.toPx()))

            if (index == 0) {
                path.moveTo(x, y)
                fillPath.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }

        fillPath.lineTo(width, height)
        fillPath.close()

        // Draw gradient fill
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    BrandBluePrimary.copy(alpha = 0.18f),
                    Color.Transparent
                )
            )
        )

        // Draw stroke line
        drawPath(
            path = path,
            color = BrandBluePrimary,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun ServerItemCard(
    server: VpnServer,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onFavoriteToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pingColor = when {
        server.pingMs < 45 -> StatusOnline
        server.pingMs < 90 -> StatusWarning
        else -> TextMuted
    }

    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) SurfaceContainer else SurfaceCard,
        shadowElevation = if (isSelected) 2.dp else 1.dp,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isSelected) BrandBluePrimary.copy(alpha = 0.6f) else CardBorderLight
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("server_card_${server.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            // Flag Box
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF1F5F9))
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            ) {
                Text(
                    text = server.flagEmoji,
                    fontSize = 22.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Info Column
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${server.city}, ${server.country}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )
                    if (server.isCustom) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = BrandBluePrimary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "CUSTOM",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandBluePrimary,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Protocol badge
                    Text(
                        text = server.protocol,
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = " • ",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                    // Streaming services tags or IP
                    if (server.streamingServices.isNotEmpty()) {
                        Text(
                            text = server.streamingServices.take(2).joinToString(", "),
                            fontSize = 11.sp,
                            color = EmeraldGlow,
                            fontWeight = FontWeight.Medium
                        )
                    } else {
                        Text(
                            text = server.ipAddress,
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Load Progress bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    LinearProgressIndicator(
                        progress = { server.loadPercent / 100f },
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = if (server.loadPercent > 70) AmberConnecting else BrandBluePrimary,
                        trackColor = Color(0xFFE2E8F0)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${server.loadPercent}%",
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                }
            }

            // Ping Badge
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = pingColor.copy(alpha = 0.12f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Wifi,
                        contentDescription = null,
                        tint = pingColor,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${server.pingMs}ms",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = pingColor
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Favorite button
            IconButton(
                onClick = onFavoriteToggle,
                modifier = Modifier
                    .size(34.dp)
                    .testTag("fav_button_${server.id}")
            ) {
                Icon(
                    imageVector = if (server.isFavorite) Icons.Default.Star else Icons.Outlined.StarBorder,
                    contentDescription = "Favorite",
                    tint = if (server.isFavorite) AmberConnecting else TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun SpeedGaugeMeter(
    currentSpeedMbps: Double,
    maxSpeedMbps: Double = 200.0,
    modifier: Modifier = Modifier
) {
    val animatedSpeed by animateFloatAsState(
        targetValue = currentSpeedMbps.toFloat(),
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "gauge_needle"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(220.dp)
            .testTag("speed_gauge_meter")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2 + 15.dp.toPx())
            val radius = size.width / 2 - 24.dp.toPx()
            val startAngle = 140f
            val totalSweep = 260f

            // Background Track Arc
            drawArc(
                color = Color(0xFFE2E8F0),
                startAngle = startAngle,
                sweepAngle = totalSweep,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
            )

            // Active Colored Speed Arc
            val fraction = (animatedSpeed / maxSpeedMbps.toFloat()).coerceIn(0f, 1f)
            val activeSweep = totalSweep * fraction

            drawArc(
                brush = Brush.sweepGradient(
                    listOf(
                        BrandBluePrimary,
                        EmeraldConnected,
                        PurpleAccent,
                        BrandBluePrimary
                    )
                ),
                startAngle = startAngle,
                sweepAngle = activeSweep,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
            )

            // Needle
            val needleAngleRad = Math.toRadians((startAngle + activeSweep).toDouble())
            val needleEnd = Offset(
                x = (center.x + (radius - 10.dp.toPx()) * cos(needleAngleRad)).toFloat(),
                y = (center.y + (radius - 10.dp.toPx()) * sin(needleAngleRad)).toFloat()
            )

            drawLine(
                color = BrandNavyHeading,
                start = center,
                end = needleEnd,
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Center hub
            drawCircle(
                color = BrandBluePrimary,
                radius = 7.dp.toPx(),
                center = center
            )
            drawCircle(
                color = Color.White,
                radius = 3.dp.toPx(),
                center = center
            )
        }

        // Numeric Center Display
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 28.dp)
        ) {
            Text(
                text = String.format("%.1f", animatedSpeed),
                fontSize = 38.sp,
                fontWeight = FontWeight.Black,
                color = BrandNavyHeading
            )
            Text(
                text = "Mbps",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = BrandBluePrimary,
                letterSpacing = 1.sp
            )
        }
    }
}

