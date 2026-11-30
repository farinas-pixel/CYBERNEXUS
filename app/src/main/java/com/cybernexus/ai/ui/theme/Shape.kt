package com.cybernexus.ai.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ==========================================
// CYBERNEXUS AI — Corner Radius Design Tokens
// ==========================================

val CornerRadiusSmall: Dp = 6.dp        // Mini badges, compact indicators
val CornerRadiusPill: Dp = 8.dp         // Phase pills, preset threat chips
val CornerRadiusTelemetry: Dp = 10.dp   // Hardware telemetry mini-cards
val CornerRadiusMedium: Dp = 12.dp      // Input fields, status chips, feature icon pills
val CornerRadiusButton: Dp = 14.dp      // Primary & secondary buttons, spec cards
val CornerRadiusBadge: Dp = 16.dp       // Status badges, camera viewports
val CornerRadiusLarge: Dp = 18.dp       // Standard glass cards, modal sheets
val CornerRadiusHero: Dp = 20.dp        // Master Shield hero container

// 3D Glassmorphism Component Corner & Shape Tokens
val CornerRadiusChip: Dp = 10.dp
val CornerRadiusDialog: Dp = 22.dp
val CornerRadiusBottomSheet: Dp = 24.dp
val CornerRadiusNavBar: Dp = 26.dp

val GlassCardShape = RoundedCornerShape(CornerRadiusLarge)
val GlassPanelShape = RoundedCornerShape(CornerRadiusBadge)
val GlassButtonShape = RoundedCornerShape(CornerRadiusButton)
val GlassInputShape = RoundedCornerShape(CornerRadiusMedium)
val GlassChipShape = RoundedCornerShape(CornerRadiusChip)
val GlassDialogShape = RoundedCornerShape(CornerRadiusDialog)
val GlassBottomSheetShape = RoundedCornerShape(
    topStart = CornerRadiusBottomSheet,
    topEnd = CornerRadiusBottomSheet
)
val GlassNavBarShape = RoundedCornerShape(CornerRadiusNavBar)

/**
 * Standard Material 3 Shapes hierarchy wired to Cybernexus corner radius tokens.
 */
val Shapes: Shapes = Shapes(
    extraSmall = RoundedCornerShape(CornerRadiusSmall),
    small = RoundedCornerShape(CornerRadiusPill),
    medium = RoundedCornerShape(CornerRadiusMedium),
    large = RoundedCornerShape(CornerRadiusLarge),
    extraLarge = RoundedCornerShape(CornerRadiusHero)
)

val CyberShapes: Shapes = Shapes

@Preview(name = "Cybernexus Shapes Token Preview", showBackground = true, backgroundColor = 0xFF070B14)
@Composable
fun CyberShapesPreview() {
    CybernexusTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "CYBERNEXUS SHAPE TOKENS",
                color = CyberCyan,
                fontSize = 14.sp
            )

            listOf(
                "CornerRadiusSmall (6dp)" to CornerRadiusSmall,
                "CornerRadiusPill (8dp)" to CornerRadiusPill,
                "CornerRadiusTelemetry (10dp)" to CornerRadiusTelemetry,
                "CornerRadiusMedium (12dp)" to CornerRadiusMedium,
                "CornerRadiusButton (14dp)" to CornerRadiusButton,
                "CornerRadiusBadge (16dp)" to CornerRadiusBadge,
                "CornerRadiusLarge (18dp)" to CornerRadiusLarge,
                "CornerRadiusHero (20dp)" to CornerRadiusHero
            ).forEach { (label, radius) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(radius))
                        .background(CyberNavyCard)
                        .border(1.dp, GlassBorder, RoundedCornerShape(radius))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = label, color = TextPrimary, fontSize = 12.sp)
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(radius))
                            .background(CyberCyan.copy(alpha = 0.25f))
                            .border(1.dp, CyberCyan, RoundedCornerShape(radius))
                    )
                }
            }
        }
    }
}
