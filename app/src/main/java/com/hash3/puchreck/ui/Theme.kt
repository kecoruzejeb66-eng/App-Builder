package com.hash3.puchreck.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BlueBackground = Color(0xFF070E1B) // Deep Midnight Blue Screen Background
val BlueSurface = Color(0xFF132035) // Rich Slate Blue Card Surface
val BlueInputBackground = Color(0xFF1A2E4C) // Distinctive Blue Input Background
val BlueInputFocused = Color(0xFF2563EB) // Bright Blue Focused Background
val BluePrimary = Color(0xFF3B82F6) // Electric Blue Accent
val BluePrimaryContainer = Color(0xFF1D4ED8) // Primary Container
val BlueTextPrimary = Color(0xFFF8FAFC) // Bright Clear Text
val BlueTextSecondary = Color(0xFF94A3B8) // Soft Muted Blue Text
val BlueOutline = Color(0xFF334155)

private val Colors = lightColorScheme(
    primary = BluePrimary,
    onPrimary = Color.White,
    primaryContainer = BluePrimaryContainer,
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF60A5FA),
    background = BlueBackground,
    surface = BlueSurface,
    surfaceVariant = BlueInputBackground,
    onSurface = BlueTextPrimary,
    onSurfaceVariant = BlueTextSecondary,
    outlineVariant = BlueOutline
)

@Composable  
fun blueTextFieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = BlueInputFocused,
    unfocusedContainerColor = BlueInputBackground,
    disabledContainerColor = BlueInputBackground.copy(alpha = 0.5f),
    focusedIndicatorColor = BluePrimary,
    unfocusedIndicatorColor = BlueOutline,
    focusedLabelColor = Color.White,
    unfocusedLabelColor = BlueTextSecondary,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedPlaceholderColor = BlueTextSecondary,
    unfocusedPlaceholderColor = BlueTextSecondary
)

@Composable
fun PuchReckTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, typography = Typography(), content = content)
}
