package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.ParsipayTheme
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.ConfirmGreen
import com.example.ui.theme.SoftWhite
import com.example.ui.viewmodel.WalletStep
import com.example.ui.viewmodel.WalletViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: WalletViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ParsipayTheme {
                // Main Container
                Box(modifier = Modifier.fillMaxSize()) {
                    val step by viewModel.step.collectAsState()

                    // Route Setup Content
                    Crossfade(targetState = step, label = "ScreenTransition") { currentStep ->
                        when (currentStep) {
                            is WalletStep.Onboarding -> OnboardingScreen(viewModel = viewModel)
                            is WalletStep.GenerateSeed -> SeedGenerationScreen(viewModel = viewModel)
                            is WalletStep.VerifySeed -> SeedVerificationScreen(viewModel = viewModel)
                            is WalletStep.CreatePin -> PinSetupScreen(viewModel = viewModel)
                            is WalletStep.Locked -> PinUnlockScreen(viewModel = viewModel)
                            is WalletStep.Main -> ApplicationHub(viewModel = viewModel)
                        }
                    }

                    // Floating App Alerts / Notifications Drawer
                    AlertNotificationSystem(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun ApplicationHub(viewModel: WalletViewModel) {
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = SoftWhite,
                tonalElevation = 1.dp
            ) {
                // Navigation items
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "خانه") },
                    label = { Text("خانه", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DeepBlue,
                        indicatorColor = Color(0xFFDBEAFE)
                    )
                )

                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Send, contentDescription = "ارسال") },
                    label = { Text("ارسال", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DeepBlue,
                        indicatorColor = Color(0xFFDBEAFE)
                    )
                )

                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.CallReceived, contentDescription = "دریافت") },
                    label = { Text("دریافت", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DeepBlue,
                        indicatorColor = Color(0xFFDBEAFE)
                    )
                )

                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.History, contentDescription = "تاریخچه") },
                    label = { Text("تاریخچه", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DeepBlue,
                        indicatorColor = Color(0xFFDBEAFE)
                    )
                )

                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.Contacts, contentDescription = "مخاطبین") },
                    label = { Text("دفترچه", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DeepBlue,
                        indicatorColor = Color(0xFFDBEAFE)
                    )
                )

                NavigationBarItem(
                    selected = selectedTab == 5,
                    onClick = { selectedTab = 5 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "تنظیمات") },
                    label = { Text("تنظیمات", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DeepBlue,
                        indicatorColor = Color(0xFFDBEAFE)
                    )
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToSend = { selectedTab = 1 },
                    onNavigateToReceive = { selectedTab = 2 },
                    onNavigateToHistory = { selectedTab = 3 }
                )
                1 -> SendScreen(viewModel = viewModel)
                2 -> ReceiveScreen(viewModel = viewModel)
                3 -> TransactionsScreen(viewModel = viewModel)
                4 -> ContactsScreen(viewModel = viewModel)
                5 -> SettingsScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun BoxScope.AlertNotificationSystem(viewModel: WalletViewModel) {
    val alerts by viewModel.alerts.collectAsState()

    AnimatedVisibility(
        visible = alerts.isNotEmpty(),
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = Modifier
            .align(Alignment.TopCenter)
            .statusBarsPadding()
            .padding(top = 12.dp)
            .padding(horizontal = 16.dp)
            .zIndex(100f) // Keep above everything
    ) {
        if (alerts.isNotEmpty()) {
            val topAlert = alerts.first()
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.clearAlerts() }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ConfirmGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = SoftWhite, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = topAlert,
                        color = Color.White,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
