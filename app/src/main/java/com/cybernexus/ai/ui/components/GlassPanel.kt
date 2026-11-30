package com.cybernexus.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CardPaddingInner
import com.cybernexus.ai.ui.theme.CornerRadiusMedium
import com.cybernexus.ai.ui.theme.CrystalGlassBackground
import com.cybernexus.ai.ui.theme.CrystalGlassBorderBrush
import com.cybernexus.ai.ui.theme.CyberGlassOpacity
import com.cybernexus.ai.ui.theme.CybernexusTheme
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.GlassBorder
import com.cybernexus.ai.ui.theme.GlassPanelElevatedBrush
import com.cybernexus.ai.ui.theme.GlassPanelRecessedBrush
import com.cybernexus.ai.ui.theme.TextMutedTelemetry
import com.cybernexus.ai.ui.theme.TextPrimaryIcy

enum class GlassPanelStyle {
    Recessed,
    Elevated
}

/**
 * Pure helper resolving surface opacity token for a [GlassPanelStyle].
 */
fun resolveGlassPanelSurfaceAlpha(style: GlassPanelStyle): Float = when (style) {
    GlassPanelStyle.Recessed -> CyberGlassOpacity.SURFACE_RECESSED
    GlassPanelStyle.Elevated -> CyberGlassOpacity.SURFACE_ELEVATED
}

/**
 * Recessed or elevated structural 3D glass panel container for grouping telemetry,
 * diagnostics, and settings sections without excessive card nesting weight.
 */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    style: GlassPanelStyle = GlassPanelStyle.Recessed,
    cornerRadius: Dp = CornerRadiusMedium,
    shape: Shape = RoundedCornerShape(cornerRadius),
    accentColor: Color = ElectricCyan,
    contentPadding: PaddingValues = PaddingValues(CardPaddingInner),
    content: @Composable ColumnScope.() -> Unit
) {
    val isRecessed = style == GlassPanelStyle.Recessed
    val baseModifier = if (isRecessed) {
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xCC060E1D))
            .background(GlassPanelRecessedBrush)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        GlassBorder.copy(alpha = 0.25f),
                        accentColor.copy(alpha = 0.22f),
                        BorderHighlight.copy(alpha = 0.14f)
                    )
                ),
                shape = shape
            )
            .glassInnerDepth(cornerRadius = cornerRadius, isRecessed = true)
    } else {
        modifier
            .fillMaxWidth()
            .glassAmbientShadow(
                elevation = GlassElevation.Elevated,
                cornerRadius = cornerRadius,
                glowColor = accentColor
            )
            .clip(shape)
            .background(CrystalGlassBackground)
            .background(GlassPanelElevatedBrush)
            .border(1.dp, CrystalGlassBorderBrush, shape)
            .glassInnerDepth(cornerRadius = cornerRadius, isRecessed = false)
            .cyberSpecularHighlight(
                highlightColor = BorderHighlight,
                cornerRadius = cornerRadius
            )
    }

    Column(
        modifier = baseModifier.padding(contentPadding),
        content = content
    )
}

@Preview(name = "GlassPanel Styles Preview", showBackground = true, backgroundColor = 0xFF050B16)
@Composable
fun GlassPanelPreview() {
    CybernexusTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            GlassPanel(style = GlassPanelStyle.Recessed) {
                Text("Recessed Telemetry Well", color = TextPrimaryIcy, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                Text("Inner shadow depth for structured data blocks.", color = TextMutedTelemetry, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(12.dp))
            GlassPanel(style = GlassPanelStyle.Elevated) {
                Text("Elevated Glass Panel", color = TextPrimaryIcy, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                Text("Ambient depth shadow + top specular highlight.", color = TextMutedTelemetry, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
