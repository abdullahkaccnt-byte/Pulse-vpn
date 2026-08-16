package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainViewModel
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SecurityLeakScreen
import com.example.ui.screens.ServersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SpeedTestScreen
import com.example.ui.screens.SplitTunnelingScreen
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandNavyHeading
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.CardBorderLight
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextSlate600

enum class VpnTab(val label: String, val icon: ImageVector, val tag: String) {
    HOME("Home", Icons.Default.Home, "tab_home"),
    SERVERS("Servers", Icons.Default.Public, "tab_servers"),
    SPEED("Speed", Icons.Default.Speed, "tab_speed"),
    SECURITY("Audit", Icons.Default.Security, "tab_security"),
    SETTINGS("Settings", Icons.Default.Settings, "tab_settings")
}

enum class SubScreen {
    NONE,
    SPLIT_TUNNELING,
    HISTORY
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                VpnAppRoot()
            }
        }
    }
}

@Composable
fun VpnAppRoot(
    viewModel: MainViewModel = viewModel()
) {
    var currentTab by rememberSaveable { mutableStateOf(VpnTab.HOME) }
    var currentSubScreen by rememberSaveable { mutableStateOf(SubScreen.NONE) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .statusBarsPadding(),
        bottomBar = {
            if (currentSubScreen == SubScreen.NONE) {
                VpnBottomNavigationBar(
                    selectedTab = currentTab,
                    onTabSelected = { currentTab = it }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(CanvasBackground)
        ) {
            AnimatedContent(
                targetState = Pair(currentTab, currentSubScreen),
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "ScreenTransition"
            ) { (tab, subScreen) ->
                when (subScreen) {
                    SubScreen.SPLIT_TUNNELING -> {
                        SplitTunnelingScreen(
                            viewModel = viewModel,
                            onBack = { currentSubScreen = SubScreen.NONE }
                        )
                    }
                    SubScreen.HISTORY -> {
                        HistoryScreen(
                            viewModel = viewModel,
                            onBack = { currentSubScreen = SubScreen.NONE }
                        )
                    }
                    SubScreen.NONE -> {
                        when (tab) {
                            VpnTab.HOME -> HomeScreen(
                                viewModel = viewModel,
                                onNavigateToServers = { currentTab = VpnTab.SERVERS },
                                onNavigateToSpeedTest = { currentTab = VpnTab.SPEED }
                            )
                            VpnTab.SERVERS -> ServersScreen(
                                viewModel = viewModel,
                                onServerSelected = { currentTab = VpnTab.HOME }
                            )
                            VpnTab.SPEED -> SpeedTestScreen(
                                viewModel = viewModel
                            )
                            VpnTab.SECURITY -> SecurityLeakScreen(
                                viewModel = viewModel
                            )
                            VpnTab.SETTINGS -> SettingsScreen(
                                viewModel = viewModel,
                                onNavigateToSplitTunneling = { currentSubScreen = SubScreen.SPLIT_TUNNELING },
                                onNavigateToHistory = { currentSubScreen = SubScreen.HISTORY }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VpnBottomNavigationBar(
    selectedTab: VpnTab,
    onTabSelected: (VpnTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SurfaceWhite,
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderLight),
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .testTag("bottom_nav_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            VpnTab.values().forEach { tab ->
                val isSelected = selectedTab == tab
                val interactionSource = remember { MutableInteractionSource() }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) { onTabSelected(tab) }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag(tab.tag)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) BrandBluePrimary.copy(alpha = 0.12f) else Color.Transparent
                            )
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (isSelected) BrandBluePrimary else TextMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = tab.label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) BrandBluePrimary else TextSecondary
                    )
                }
            }
        }
    }
}
