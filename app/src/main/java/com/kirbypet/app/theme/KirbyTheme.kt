package com.kirbypet.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DreamLandColorScheme = lightColorScheme(
    primary = Color(0xFFFF6EA8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD8E8),
    onPrimaryContainer = Color(0xFF4A102A),
    secondary = Color(0xFF4FB3FF),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD7F0FF),
    onSecondaryContainer = Color(0xFF0A3252),
    tertiary = Color(0xFFFFC93C),
    onTertiary = Color(0xFF3E2900),
    tertiaryContainer = Color(0xFFFFF1C1),
    onTertiaryContainer = Color(0xFF4A3200),
    background = Color(0xFFFFF7FB),
    onBackground = Color(0xFF2D1E2F),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF2D1E2F),
    surfaceVariant = Color(0xFFFCE9F2),
    onSurfaceVariant = Color(0xFF5D4657),
    outline = Color(0xFFE6B8CE),
)

@Composable
fun KirbyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DreamLandColorScheme,
        content = content,
    )
}
