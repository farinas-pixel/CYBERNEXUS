package com.cybernexus.ai.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CyberDarkColorScheme = darkColorScheme(
    primary = CyberCyan,
    onPrimary = CyberNavyDeep,
    primaryContainer = CyberNavySurface,
    onPrimaryContainer = CyberCyan,
    secondary = CyberElectricBlue,
    onSecondary = Color.White,
    secondaryContainer = CyberNavyCard,
    onSecondaryContainer = TextPrimary,
    tertiary = CyberViolet,
    onTertiary = Color.White,
    tertiaryContainer = CyberNavyCard,
    onTertiaryContainer = CyberPurple,
    background = CyberNavyDeep,
    onBackground = TextPrimary,
    surface = CyberNavySurface,
    onSurface = TextPrimary,
    surfaceVariant = CyberNavyCard,
    onSurfaceVariant = TextSecondary,
    outline = CyberNavyBorder,
    outlineVariant = GlassBorder,
    error = CyberError,
    onError = Color.White
)

@Composable
fun CybernexusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // CYBERNEXUS AI is architected as an immersive cyber-intelligence dark theme
    MaterialTheme(
        colorScheme = CyberDarkColorScheme,
        typography = Typography,
        content = content
    )
}
