package com.hash3.physicsai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = EmeraldGreen,
    onPrimary = OnPrimary,
    primaryContainer = EmeraldLight,
    secondary = EmeraldDark,
    background = BackgroundWhite,
    surface = SurfaceGray,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceGray
)

@Composable
fun PhysicsAITheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}