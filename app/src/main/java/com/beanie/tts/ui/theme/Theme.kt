package com.beanie.tts.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF818CF8),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF4F46E5),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFF9CA3AF),
    onSecondary = Color(0xFF000000),
    surface = Color(0xFF0B0B0D),
    onSurface = Color(0xFFF3F4F6),
    surfaceVariant = Color(0xFF1F1F23),
    onSurfaceVariant = Color(0xFF9CA3AF),
    background = Color(0xFF0B0B0D),
    onBackground = Color(0xFFF3F4F6),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6366F1),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF4F46E5),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFF4B5563),
    onSecondary = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFF3F4F6),
    onSurfaceVariant = Color(0xFF4B5563),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF111827),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF)
)

@Composable
fun BeanieTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
