package com.example.ca4.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EmeraldLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldPaleGreen,
    onPrimaryContainer = EmeraldDeepForest,
    secondary = EmeraldDeepForest,
    onSecondary = Color.White,
    secondaryContainer = EmeraldPaleGreen,
    onSecondaryContainer = EmeraldDeepForest,
    tertiary = EmeraldMint,
    onTertiary = EmeraldDeepForest,
    background = EmeraldSoftWhite,
    onBackground = Color(0xFF0F172A),
    surface = EmeraldPureWhite,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF334155),
    error = StatusLostText,
    onError = Color.White
)

private val EmeraldDarkColorScheme = darkColorScheme(
    primary = EmeraldMint,
    onPrimary = EmeraldDeepForest,
    primaryContainer = EmeraldDeepForest,
    onPrimaryContainer = EmeraldPaleGreen,
    secondary = EmeraldPrimary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF1E5245),
    onSecondaryContainer = EmeraldPaleGreen,
    tertiary = EmeraldMint,
    onTertiary = EmeraldDeepForest,
    background = EmeraldDarkSurface,
    onBackground = EmeraldSoftWhite,
    surface = EmeraldDarkCard,
    onSurface = EmeraldSoftWhite,
    surfaceVariant = Color(0xFF1B4036),
    onSurfaceVariant = EmeraldPaleGreen,
    error = StatusLostBg,
    onError = StatusLostText
)

@Composable
fun CA4Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) EmeraldDarkColorScheme else EmeraldLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
