package com.youssef.naghma.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE9BE5A),
    onPrimary = Color(0xFF2A1D05),
    primaryContainer = Color(0xFFC9962E),
    onPrimaryContainer = Color(0xFF2A1D05),
    secondary = Color(0xFFC9962E),
    onSecondary = Color(0xFF2A1D05),
    tertiary = Color(0xFFE9BE5A),
    onTertiary = Color(0xFF2A1D05),
    background = Color(0xFF0D1117),
    onBackground = Color(0xFFE6E6E6),
    surface = Color(0xFF161B22),
    onSurface = Color(0xFFE6E6E6),
    surfaceVariant = Color(0xFF1F2630),
    onSurfaceVariant = Color(0xFFB0B8C4),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF0D1117)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFFC9962E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE9BE5A),
    onPrimaryContainer = Color(0xFF2A1D05),
    background = Color(0xFFF5F5F5),
    onBackground = Color(0xFF1A1A1A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1A1A)
)

@Composable
fun NaghmaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = MaterialTheme.typography,
        content = content
    )
}
