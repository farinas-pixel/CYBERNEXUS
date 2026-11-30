package com.cybernexus.ai.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

private val CyberDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = BaseVoid,
    primaryContainer = SubsurfaceCanvas,
    onPrimaryContainer = ElectricCyan,
    secondary = PrimaryCore,
    onSecondary = TextPrimaryIcy,
    secondaryContainer = CyberNavyCard,
    onSecondaryContainer = TextPrimaryIcy,
    tertiary = AiViolet,
    onTertiary = TextPrimaryIcy,
    tertiaryContainer = CyberNavyCard,
    onTertiaryContainer = CyberPurple,
    background = BaseVoid,
    onBackground = TextPrimaryIcy,
    surface = SubsurfaceCanvas,
    onSurface = TextPrimaryIcy,
    surfaceVariant = CyberNavyCard,
    onSurfaceVariant = TextMutedTelemetry,
    outline = CyberNavyBorder,
    outlineVariant = CrystalGlassBorder,
    error = CyberError,
    onError = Color.White
)

@Composable
fun CybernexusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // CYBERNEXUS AI is architected as an immersive 3D Glassmorphism dark theme
    CompositionLocalProvider(LocalCyberGlassTokens provides CyberGlassTokens.Default) {
        MaterialTheme(
            colorScheme = CyberDarkColorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}

@Preview(name = "CybernexusTheme Showcase", showBackground = true, backgroundColor = 0xFF070B14)
@Composable
fun CybernexusThemePreview() {
    CybernexusTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberNavyDeep)
                .padding(16.dp)
        ) {
            Column {
                Text(
                    text = "CYBERNEXUS AI THEME",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "High-Assurance Cyber Threat Intelligence",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
