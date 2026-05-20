package com.antigravity.control.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.antigravity.control.network.AntigravityClient
import com.antigravity.control.ui.screens.ConnectScreen
import com.antigravity.control.ui.screens.DashboardScreen
import com.antigravity.control.ui.screens.FileExplorerScreen
import com.antigravity.control.ui.screens.TerminalScreen
import com.antigravity.control.ui.screens.AntigravityScreen
import androidx.compose.material.icons.filled.Psychology
import com.antigravity.control.ui.theme.AntigravityTheme
import com.antigravity.control.ui.theme.CarbonGray
import com.antigravity.control.ui.theme.DeepVoidJetBlack
import com.antigravity.control.ui.theme.ElectricCyan

class MainActivity : ComponentActivity() {
    private val client = AntigravityClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AntigravityTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DeepVoidJetBlack
                ) {
                    val rootNavController = rememberNavController()

                    NavHost(
                        navController = rootNavController,
                        startDestination = "connect"
                    ) {
                        composable("connect") {
                            ConnectScreen(client = client, onConnected = {
                                rootNavController.navigate("main") {
                                    popUpTo("connect") { inclusive = true }
                                }
                            })
                        }
                        composable("main") {
                            MainContainer(client = client, onDisconnect = {
                                rootNavController.navigate("connect") {
                                    popUpTo("main") { inclusive = true }
                                }
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MainContainer(client: AntigravityClient, onDisconnect: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Dashboard", "AI Agent", "Terminal", "Explorer")
    val icons = listOf(Icons.Default.Speed, Icons.Default.Psychology, Icons.Default.Terminal, Icons.Default.Folder)

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = CarbonGray,
                contentColor = Color.White
            ) {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        label = { Text(title, fontSize = 11.sp) },
                        icon = { Icon(icons[index], contentDescription = title) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ElectricCyan,
                            selectedTextColor = ElectricCyan,
                            indicatorColor = CarbonGray.copy(alpha = 0.5f),
                            unselectedIconColor = Color.White.copy(alpha = 0.6f),
                            unselectedTextColor = Color.White.copy(alpha = 0.6f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DeepVoidJetBlack)
        ) {
            when (selectedTab) {
                0 -> DashboardScreen(client = client, onDisconnect = onDisconnect)
                1 -> AntigravityScreen(client = client)
                2 -> TerminalScreen(client = client)
                3 -> FileExplorerScreen(client = client)
            }
        }
    }
}
