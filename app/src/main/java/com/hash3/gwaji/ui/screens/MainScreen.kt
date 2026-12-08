package com.hash3.gwaji.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.hash3.gwaji.data.repository.GwajiRepository
import com.hash3.gwaji.ui.theme.AccentPink
import com.hash3.gwaji.ui.theme.CardSurface

sealed class Screen(val route: String, val title: String) {
    object Feed : Screen("feed", "Home")
    object Explore : Screen("explore", "Explore")
    object Create : Screen("create", "Create")
    object Notifications : Screen("notifications", "Alerts")
    object Profile : Screen("profile", "Profile")
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainScreen(repository: GwajiRepository) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Feed) }
    val posts by repository.feedPosts.collectAsState()
    val user by repository.currentUser.collectAsState()

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = CardSurface, tonalElevation = 8.dp) {
                NavigationBarItem(
                    selected = currentScreen == Screen.Feed,
                    onClick = { currentScreen = Screen.Feed },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Home") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = AccentPink, unselectedIconColor = Color.Gray)
                )
                NavigationBarItem(
                    selected = currentScreen == Screen.Explore,
                    onClick = { currentScreen = Screen.Explore },
                    icon = { Icon(Icons.Default.Search, contentDescription = null) },
                    label = { Text("Explore") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = AccentPink, unselectedIconColor = Color.Gray)
                )
                NavigationBarItem(
                    selected = currentScreen == Screen.Create,
                    onClick = { currentScreen = Screen.Create },
                    icon = { Icon(Icons.Default.AddCircle, contentDescription = null, modifier = Modifier.size(32.dp)) },
                    label = { Text("Create") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = AccentPink, unselectedIconColor = Color.Gray)
                )
                NavigationBarItem(
                    selected = currentScreen == Screen.Notifications,
                    onClick = { currentScreen = Screen.Notifications },
                    icon = { Icon(Icons.Default.Notifications, contentDescription = null) },
                    label = { Text("Alerts") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = AccentPink, unselectedIconColor = Color.Gray)
                )
                NavigationBarItem(
                    selected = currentScreen == Screen.Profile,
                    onClick = { currentScreen = Screen.Profile },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("Profile") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = AccentPink, unselectedIconColor = Color.Gray)
                )
            }
        }
    ) { paddingValues ->
        Surface(modifier = Modifier.padding(paddingValues)) {
            when (currentScreen) {
                Screen.Feed -> FeedScreen(
                    posts = posts,
                    onLikeToggle = { repository.toggleLike(it) },
                    onFollowToggle = { repository.toggleFollow(it) }
                )
                Screen.Explore -> ExploreScreen()
                Screen.Create -> CreateContentScreen(
                    onPostCreated = { caption, url ->
                        repository.addPost(caption, url)
                        currentScreen = Screen.Feed
                    }
                )
                Screen.Notifications -> NotificationsScreen()
                Screen.Profile -> ProfileScreen(user = user)
            }
        }
    }
}
