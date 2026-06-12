package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = DeepCharcoal,
    secondary = GentleOlive,
    tertiary = AccentTeal,
    background = OatmealBackground,
    surface = SolidWhite,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = DeepCharcoal,
    onSurface = DeepCharcoal,
    surfaceVariant = MutedSand,
    onSurfaceVariant = DeepCharcoal
)

private val DarkColorScheme = darkColorScheme(
    primary = SolidWhite,
    secondary = MutedSand,
    tertiary = AccentTeal,
    background = DarkBackground,
    surface = DeepCharcoal,
    onPrimary = DeepCharcoal,
    onSecondary = SolidWhite,
    onBackground = SolidWhite,
    onSurface = SolidWhite,
    surfaceVariant = DeepCharcoal,
    onSurfaceVariant = SolidWhite
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
