package com.hash3.gwaji.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryViolet,
    secondary = AccentPink,
    tertiary = AccentCoral,
    background = DarkBackground,
    surface = CardSurface,
    onPrimary = LightText,
    onBackground = LightText,
    onSurface = LightText
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryViolet,
    secondary = AccentPink,
    tertiary = AccentCoral,
    background = DarkBackground,
    surface = CardSurface,
    onPrimary = LightText,
    onBackground = LightText,
    onSurface = LightText
)

@Composable
fun GwajiTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
