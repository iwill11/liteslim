package com.example.liteslim.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// 品牌主色：Teal 健康清爽
val Teal80 = Color(0xFF0FA98A)
val Teal40 = Color(0xFF6FD8BE)
val Amber80 = Color(0xFFE8A33D)
val Coral80 = Color(0xFFE57373)

private val LightColors = lightColorScheme(
    primary = Teal80,
    secondary = Teal40,
    tertiary = Amber80,
    error = Coral80,
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF)
)

private val DarkColors = darkColorScheme(
    primary = Teal40,
    secondary = Teal80,
    tertiary = Amber80,
    error = Coral80,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E)
)

@Composable
fun LiteSlimTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
