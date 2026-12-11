package com.hash3.hash3robotclicker.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.hash3.hash3robotclicker.Hash3App
import com.hash3.hash3robotclicker.ui.tabs.*
import com.hash3.hash3robotclicker.ui.theme.*

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Apps", Icons.Default.PhoneAndroid)
    object Browser : Screen("browser", "Browser", Icons.Default.Public)
    object Agent : Screen("agent", "AI Clicker", Icons.Default.SmartToy)
    object Chat : Screen("chat", "AI Inbox", Icons.Default.Chat)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf<Screen>(Screen.Dashboard) }
    var authToken by remember { mutableStateOf(Hash3App.prefs.getString("auth_token", null)) }
    var isAuthFlow by remember { mutableStateOf(authToken == null) }

    if (isAuthFlow) {
        AuthScreen(onLoggedIn = { token ->
            Hash3App.prefs.edit().putString("auth_token", token).apply()
            authToken = token
            isAuthFlow = false
        })
    } else {
        val items = listOf(
            Screen.Dashboard,
            Screen.Browser,
            Screen.Agent,
            Screen.Chat,
            Screen.Settings
        )

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SmartToy, contentDescription = null, tint = CyanHighlight)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Hash3 Robot Clicker", color = TextWhite)
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                            context.startActivity(intent)
                        }) {
                            Icon(Icons.Default.Accessibility, contentDescription = "Accessibility", tint = CyanHighlight)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkCard)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = DarkCard) {
                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentTab == screen,
                            onClick = { currentTab = screen },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CyanHighlight,
                                unselectedIconColor = TextGray,
                                selectedTextColor = TextWhite,
                                unselectedTextColor = TextGray,
                                indicatorColor = BluePrimary.copy(alpha = 0.3f)
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                val tokenNonNull = authToken ?: ""
                when (currentTab) {
                    is Screen.Dashboard -> DashboardTab(tokenNonNull)
                    is Screen.Browser -> BrowserTab(tokenNonNull)
                    is Screen.Agent -> AgentTab(tokenNonNull)
                    is Screen.Chat -> ChatTab(tokenNonNull)
                    is Screen.Settings -> SettingsTab(onLogout = {
                        Hash3App.prefs.edit().remove("auth_token").apply()
                        authToken = null
                        isAuthFlow = true
                    })
                }
            }
        }
    }
}
