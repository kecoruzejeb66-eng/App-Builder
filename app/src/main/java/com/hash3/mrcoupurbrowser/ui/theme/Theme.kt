package com.hash3.mrcoupurbrowser.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = HighlightLavender,
    onPrimary = HighlightLavenderDarkText,
    background = BgPrimary,
    surface = SurfaceElevated,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary
)

@Composable
fun MrCoupurBrowserTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
