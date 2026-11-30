package com.cybernexus.ai.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ==========================================
// CYBERNEXUS AI — Spacing & Layout Tokens
// ==========================================

val Spacing2Xs: Dp = 2.dp
val SpacingXs: Dp = 4.dp
val SpacingSm: Dp = 8.dp
val Spacing10: Dp = 10.dp
val Spacing12: Dp = 12.dp
val SpacingMd: Dp = 14.dp
val Spacing16: Dp = 16.dp
val SpacingLg: Dp = 18.dp
val SpacingHero: Dp = 20.dp
val SpacingXl: Dp = 24.dp
val Spacing2Xl: Dp = 32.dp
val Spacing3Xl: Dp = 48.dp

// Screen Layout Spacing Tokens
val ScreenPaddingHorizontal: Dp = SpacingLg      // 18.dp standard screen margin
val ScreenPaddingVertical: Dp = SpacingMd        // 14.dp standard screen vertical padding
val CardPaddingInner: Dp = Spacing16            // 16.dp standard card inner padding
val SectionSpacing: Dp = SpacingHero             // 20.dp category section spacing
val ItemSpacing: Dp = Spacing12                 // 12.dp list item separation
val TouchTargetMin: Dp = 48.dp                  // WCAG 2.2 SC 2.5.8 Minimum Touch Target Size

// 3D Glassmorphism Component Spacing & Dimension Tokens
val PanelPaddingInner: Dp = Spacing16
val DialogPaddingInner: Dp = SpacingXl
val BottomSheetPaddingInner: Dp = SpacingHero
val GlassNavBarHeight: Dp = 64.dp
val GlassNavBarHorizontalMargin: Dp = Spacing16
val GlassNavBarBottomMargin: Dp = Spacing12
val GlassSwitchTrackWidth: Dp = 52.dp
val GlassSwitchTrackHeight: Dp = 30.dp
val GlassSwitchThumbSize: Dp = 24.dp
val GlassSwitchThumbPadding: Dp = 3.dp

@Preview(name = "Cybernexus Spacing Token Preview", showBackground = true, backgroundColor = 0xFF070B14)
@Composable
fun CyberSpacingPreview() {
    CybernexusTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "CYBERNEXUS SPACING TOKENS",
                color = CyberCyan,
                fontSize = 14.sp
            )

            listOf(
                "SpacingXs" to SpacingXs,
                "SpacingSm" to SpacingSm,
                "SpacingMd" to SpacingMd,
                "SpacingLg" to SpacingLg,
                "SpacingXl" to SpacingXl,
                "Spacing2Xl" to Spacing2Xl,
                "TouchTargetMin" to TouchTargetMin
            ).forEach { (label, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$label (${value.value.toInt()}dp)",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        modifier = Modifier.width(160.dp)
                    )
                    Box(
                        modifier = Modifier
                            .height(14.dp)
                            .width(value * 2)
                            .background(CyberElectricBlue)
                    )
                }
            }
        }
    }
}
