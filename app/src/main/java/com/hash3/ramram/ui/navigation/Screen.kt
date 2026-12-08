package com.hash3.ramram.ui.navigation

sealed class Screen(val route: String, val label: String) {
    object Gallery : Screen("gallery", "Photos")
    object Albums : Screen("albums", "Albums")
    object Favorites : Screen("favorites", "Favorites")
    object Cloud : Screen("cloud", "Cloud Sync")
    object Settings : Screen("settings", "Settings")
    object Detail : Screen("detail/{photoId}", "Photo Detail") {
        fun createRoute(photoId: String) = "detail/$photoId"
    }
}
