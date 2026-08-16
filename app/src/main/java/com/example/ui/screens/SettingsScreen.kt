package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.VpnLock
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DnsOption
import com.example.ui.MainViewModel
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandNavyHeading
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.CardBorderLight
import com.example.ui.theme.EmeraldConnected
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextSlate600

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onNavigateToSplitTunneling: () -> Unit,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()

    var showProtocolDialog by remember { mutableStateOf(false) }
    var showDnsDialog by remember { mutableStateOf(false) }

    val protocols = listOf(
        "WireGuard (Recommended, Fastest)",
        "OpenVPN (UDP - Low Latency)",
        "OpenVPN (TCP - Anti-Firewall)",
        "Stealth Shadow Tunnel"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag("settings_screen")
    ) {
        Text(
            text = "Settings & Security",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = BrandNavyHeading
        )
        Text(
            text = "Tunnel parameters, encryption ciphers & split routing",
            fontSize = 12.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(20.dp))

        // SECTION: CORE SECURITY
        SectionTitle(title = "CORE SECURITY SUITE")

        SettingsSwitchCard(
            title = "Kill Switch",
            subtitle = "Cut all internet traffic if VPN disconnects unexpectedly",
            icon = Icons.Default.VpnLock,
            iconTint = BrandBluePrimary,
            isChecked = settings.killSwitchEnabled,
            onCheckedChange = { viewModel.updateKillSwitch(it) },
            modifier = Modifier.testTag("kill_switch_toggle")
        )

        Spacer(modifier = Modifier.height(10.dp))

        SettingsSwitchCard(
            title = "Ad & Malware Blocker (CleanWeb)",
            subtitle = "Block ads, trackers, phishing domains, and crypto miners",
            icon = Icons.Default.Block,
            iconTint = EmeraldGlow,
            isChecked = settings.adBlockerEnabled,
            onCheckedChange = { viewModel.updateAdBlocker(it) },
            modifier = Modifier.testTag("ad_blocker_toggle")
        )

        Spacer(modifier = Modifier.height(10.dp))

        SettingsSwitchCard(
            title = "Auto-Protect on Wi-Fi",
            subtitle = "Automatically connect VPN when joining untrusted public networks",
            icon = Icons.Default.Wifi,
            iconTint = BrandBluePrimary,
            isChecked = settings.autoConnectOnWifi,
            onCheckedChange = { viewModel.updateAutoConnect(it) }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // SECTION: ROUTING & PROTOCOLS
        SectionTitle(title = "NETWORK & PROTOCOL")

        SettingsActionCard(
            title = "Split Tunneling",
            value = if (settings.splitTunnelingEnabled) "Active" else "Disabled",
            subtitle = "Select which apps bypass or route through VPN tunnel",
            icon = Icons.Default.CallSplit,
            iconTint = BrandBluePrimary,
            onClick = onNavigateToSplitTunneling,
            modifier = Modifier.testTag("split_tunneling_action")
        )

        Spacer(modifier = Modifier.height(10.dp))

        SettingsActionCard(
            title = "VPN Protocol",
            value = settings.preferredProtocol,
            subtitle = "ChaCha20-Poly1305 / AES-256 military encryption",
            icon = Icons.Default.VpnKey,
            iconTint = EmeraldGlow,
            onClick = { showProtocolDialog = true },
            modifier = Modifier.testTag("protocol_selector_action")
        )

        Spacer(modifier = Modifier.height(10.dp))

        val currentDnsTitle = DnsOption.values().find { it.name == settings.dnsOption }?.title ?: settings.dnsOption
        SettingsActionCard(
            title = "Custom DNS Server",
            value = currentDnsTitle,
            subtitle = "Prevent ISP domain snooping and DNS poisoning",
            icon = Icons.Default.Dns,
            iconTint = BrandBluePrimary,
            onClick = { showDnsDialog = true },
            modifier = Modifier.testTag("dns_selector_action")
        )

        Spacer(modifier = Modifier.height(20.dp))

        // SECTION: LOGS & HISTORY
        SectionTitle(title = "USAGE & ANALYTICS")

        SettingsActionCard(
            title = "Session Logs & History",
            value = "View records",
            subtitle = "Connection duration, bandwidth transferred, session logs",
            icon = Icons.Default.History,
            iconTint = BrandBluePrimary,
            onClick = onNavigateToHistory,
            modifier = Modifier.testTag("history_action")
        )

        Spacer(modifier = Modifier.height(20.dp))

        // SECTION: ABOUT & POLICY
        SectionTitle(title = "PRIVACY & ABOUT")

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceCard,
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderLight),
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = EmeraldGlow,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Strict Zero-Logs Commitment",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = BrandNavyHeading
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "NexusVPN never logs browsing history, traffic destinations, DNS queries, or IP addresses. All session routing is ephemeral in RAM.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 17.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "App Version 3.4.0 (Build 36) • WireGuard Core v1.0.20",
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }

    // Protocol Selector Dialog
    if (showProtocolDialog) {
        AlertDialog(
            onDismissRequest = { showProtocolDialog = false },
            containerColor = SurfaceWhite,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Select VPN Protocol",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = BrandNavyHeading
                )
            },
            text = {
                Column {
                    protocols.forEach { proto ->
                        val cleanName = proto.split(" ")[0]
                        val isSelected = settings.preferredProtocol.startsWith(cleanName)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.updatePreferredProtocol(cleanName)
                                    showProtocolDialog = false
                                }
                                .padding(vertical = 8.dp)
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    viewModel.updatePreferredProtocol(cleanName)
                                    showProtocolDialog = false
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = BrandBluePrimary,
                                    unselectedColor = TextSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = proto,
                                fontSize = 13.sp,
                                color = if (isSelected) BrandBluePrimary else BrandNavyHeading,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showProtocolDialog = false }) {
                    Text("Close", color = BrandBluePrimary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // DNS Selector Dialog
    if (showDnsDialog) {
        var customIp by remember { mutableStateOf(settings.customDnsAddress) }

        AlertDialog(
            onDismissRequest = { showDnsDialog = false },
            containerColor = SurfaceWhite,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Select Secure DNS Resolver",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = BrandNavyHeading
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DnsOption.values().forEach { option ->
                        val isSelected = settings.dnsOption == option.name
                        Surface(
                            onClick = {
                                viewModel.updateDnsOption(option.name, if (option == DnsOption.CUSTOM) customIp else option.address)
                                if (option != DnsOption.CUSTOM) {
                                    showDnsDialog = false
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) SurfaceContainer else SurfaceWhite,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) BrandBluePrimary else CardBorderLight
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = option.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (isSelected) BrandBluePrimary else BrandNavyHeading
                                    )
                                    if (option.address.isNotBlank()) {
                                        Text(
                                            text = option.address,
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = option.description,
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    if (settings.dnsOption == DnsOption.CUSTOM.name) {
                        OutlinedTextField(
                            value = customIp,
                            onValueChange = { customIp = it },
                            label = { Text("Custom DNS IP") },
                            placeholder = { Text("e.g. 1.0.0.1") },
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (settings.dnsOption == DnsOption.CUSTOM.name) {
                            viewModel.updateDnsOption(DnsOption.CUSTOM.name, customIp)
                        }
                        showDnsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBluePrimary)
                ) {
                    Text("Apply DNS", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDnsDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        color = TextSecondary,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun SettingsSwitchCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderLight),
        shadowElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconTint.copy(alpha = 0.12f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = BrandNavyHeading
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    lineHeight = 15.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Switch(
                checked = isChecked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = BrandBluePrimary,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color(0xFFCBD5E1)
                )
            )
        }
    }
}

@Composable
private fun SettingsActionCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderLight),
        shadowElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconTint.copy(alpha = 0.12f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = BrandNavyHeading
                    )
                    Text(
                        text = value,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = BrandBluePrimary
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    lineHeight = 15.sp
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
