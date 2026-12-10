package com.hash3.decembermining2026.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = RoyalBlue,
    secondary = SkyBlue,
    background = White,
    surface = LightCardBg,
    onPrimary = White,
    onSecondary = White,
    onBackground = NavyText,
    onSurface = NavyText
)

@Composable
fun DecemberMining2026Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}