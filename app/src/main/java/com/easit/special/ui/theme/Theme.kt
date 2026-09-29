package com.easit.special.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Special is dark-first: motion and light read best against a deep backdrop.
private val SpecialColors = darkColorScheme(
    primary = Color(0xFF7DD3FC),
    secondary = Color(0xFFC4B5FD),
    tertiary = Color(0xFFF9A8D4),
    background = Color(0xFF070B1A),
    surface = Color(0xFF070B1A),
    onBackground = Color.White,
    onSurface = Color.White,
)

@Composable
fun SpecialTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SpecialColors,
        typography = Typography,
        content = content,
    )
}
