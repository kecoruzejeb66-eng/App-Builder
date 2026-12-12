package com.hash3.physicsai.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = EmeraldGreen,
    onPrimary = PureWhite,
    primaryContainer = EmeraldLight,
    onPrimaryContainer = EmeraldGreenDark,
    background = PureWhite,
    onBackground = TextCharcoal,
    surface = SurfaceGray,
    onSurface = TextCharcoal,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = TextMuted,
    error = ErrorRed,
    onError = PureWhite
)

@Composable
fun PhysicsAITheme(content: @Composable () -> Unit) {
    val colorScheme = LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = PureWhite.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}