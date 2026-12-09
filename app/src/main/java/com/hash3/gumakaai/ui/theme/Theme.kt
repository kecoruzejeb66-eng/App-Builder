package com.hash3.gumakaai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BluePrimary = Color(0xFF1A73E8)
val BlueSecondary = Color(0xFF4285F4)
val BlueContainer = Color(0xFFE8F0FE)
val SurfaceLight = Color(0xFFF8F9FA)
val OnSurfaceLight = Color(0xFF202124)
val TertiaryBlue = Color(0xFF8AB4F8)

private val GumakaColorScheme = lightColorScheme(
    primary = BluePrimary,
    onPrimary = Color.White,
    primaryContainer = BlueContainer,
    onPrimaryContainer = Color(0xFF001D35),
    secondary = BlueSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD3E3FD),
    background = Color.White,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = Color(0xFFEFEFF1),
    onSurfaceVariant = Color(0xFF444746)
)

@Composable
fun GumakaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GumakaColorScheme,
        content = content
    )
}