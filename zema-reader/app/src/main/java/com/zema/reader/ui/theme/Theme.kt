package com.zema.reader.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFF1565C0),
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = androidx.compose.ui.graphics.Color(0xFF0277BD),
    tertiary = androidx.compose.ui.graphics.Color(0xFF00838F)
)

private val DarkColors = darkColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFF90CAF9),
    onPrimary = androidx.compose.ui.graphics.Color(0xFF0D47A1),
    secondary = androidx.compose.ui.graphics.Color(0xFF81D4FA),
    tertiary = androidx.compose.ui.graphics.Color(0xFF80DEEA)
)

@Composable
fun ZemaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors, // Default to dark for accessibility
        content = content
    )
}
