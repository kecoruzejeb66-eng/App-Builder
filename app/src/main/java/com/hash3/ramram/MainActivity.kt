package com.hash3.ramram

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hash3.ramram.ui.navigation.Screen
import com.hash3.ramram.ui.screens.*
import com.hash3.ramram.ui.theme.RamRamTheme
import com.hash3.ramram.ui.viewmodel.PhotoViewModel

class MainActivity : ComponentActivity() {
    private val photoViewModel: PhotoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RamRamTheme {
                MainApp(viewModel = photoViewModel)
            }
        }
    }
}

@Composable
fun MainApp(viewModel: PhotoViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(
        Screen.Gallery.route,
        Screen.Albums.route,
        Screen.Cloud.route,
        Screen.Settings.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Collections, contentDescription = null) },
                        label = { Text("Photos") },
                        selected = currentRoute == Screen.Gallery.route,
                        onClick = { navigateTab(navController, Screen.Gallery.route) }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Folder, contentDescription = null) },
                        label = { Text("Albums") },
                        selected = currentRoute == Screen.Albums.route,
                        onClick = { navigateTab(navController, Screen.Albums.route) }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Cloud, contentDescription = null) },
                        label = { Text("Cloud") },
                        selected = currentRoute == Screen.Cloud.route,
                        onClick = { navigateTab(navController, Screen.Cloud.route) }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = { Text("Settings") },
                        selected = currentRoute == Screen.Settings.route,
                        onClick = { navigateTab(navController, Screen.Settings.route) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Gallery.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Gallery.route) {
                GalleryScreen(
                    viewModel = viewModel,
                    onPhotoClick = { id -> navController.navigate(Screen.Detail.createRoute(id)) }
                )
            }
            composable(Screen.Albums.route) {
                AlbumsScreen(
                    viewModel = viewModel,
                    onAlbumClick = { albumName ->
                        viewModel.setSearchQuery(albumName)
                        navController.navigate(Screen.Gallery.route)
                    }
                )
            }
            composable(Screen.Cloud.route) {
                CloudSyncScreen(viewModel = viewModel)
            }
            composable(Screen.Settings.route) {
                SettingsScreen()
            }
            composable(
                route = Screen.Detail.route,
                arguments = listOf(navArgument("photoId") { type = NavType.StringType })
            ) { backStackEntry ->
                val photoId = backStackEntry.arguments?.getString("photoId") ?: return@composable
                PhotoDetailScreen(
                    photoId = photoId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

private fun navigateTab(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
