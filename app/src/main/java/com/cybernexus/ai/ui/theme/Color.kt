package com.cybernexus.ai.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ==========================================
// CYBERNEXUS AI — Premium Cyber Design Palette
// ==========================================

// 1. Core Brand Tones
val CyberNavyDeep = Color(0xFF070B14)         // Root Background Dark Navy
val CyberNavySurface = Color(0xFF0F172A)      // Elevated Slate Navy
val CyberNavyCard = Color(0xFF131D31)         // Glass Card Base Navy
val CyberNavyBorder = Color(0xFF1E293B)       // Subtle Border Navy
val VoidDarkNavy = Color(0xFF050811)          // Deepest Void Navy Start Stop
val MidnightNavy = Color(0xFF0B1222)          // Midnight Slate Navy Terminal Stop
val DisabledSlate700 = Color(0xFF334155)      // Neutral Inactive Tone

// Real 3D Crystal Glassmorphism Palette (Stitch Authority)
val BaseVoid = Color(0xFF050B16)              // Canvas Backdrop Void
val SubsurfaceCanvas = Color(0xFF0A1528)      // Recessed Telemetry Wells & Groupings
val Subsurface = SubsurfaceCanvas             // Subsurface Alias for Design Contract
val PrimaryCore = Color(0xFF147DCC)           // Structural Defensive Anchor
val ElectricCyan = Color(0xFF21D4FD)          // Luminous High-Frequency Signals
val AiViolet = Color(0xFF8B5CF6)              // Autonomous Neural Heuristics
val CrystalGlassBackground = Color(0xA60A1528)// rgba(10, 21, 40, 0.65)
val GlassBackgroundCrystal = CrystalGlassBackground // Glass Background Alias
val BorderHighlight = Color(0x33F1F7FF)       // rgba(241, 247, 255, 0.20) Specular Top Edge
val CrystalGlassBorder = Color(0x4021D4FD)    // rgba(33, 212, 253, 0.25) Structural Border
val TextPrimaryIcy = Color(0xFFF1F7FF)        // Zero-Chroma White with Icy Tint
val TextMutedTelemetry = Color(0x99F1F7FF)    // rgba(241, 247, 255, 0.60)
val MicroGridLine = Color(0x0821D4FD)         // rgba(33, 212, 253, 0.03)

// 2. Vibrant Neon Accents
val CyberElectricBlue = Color(0xFF2563EB)     // Electric Blue Primary
val CyberCyan = Color(0xFF00E5FF)             // Vibrant Cyan Accent
val CyberViolet = Color(0xFF7C3AED)           // Deep AI Violet
val CyberPurple = Color(0xFFA855F7)           // Radiant Lilac Accent

// 3. Glassmorphism Surface Alphas
val GlassBackground = Color(0xCC0B1220)       // 80% Dark Navy Frost
val GlassCard = Color(0xB3131D31)             // 70% Card Frost
val GlassCardElevated = Color(0xD9162238)     // 85% Elevated Card
val GlassBorder = Color(0x3338BDF8)           // 20% Cyan Border Rim
val GlassHighlight = Color(0x1AFFFFFF)        // 10% Top-edge light reflection

// 4. Functional & Semantic Colors
val CyberSuccess = Color(0xFF10B981)          // Emerald Verified
val CyberWarning = Color(0xFFF59E0B)          // Amber Alert
val CyberError = Color(0xFFEF4444)            // Crimson Threat
val CyberInfo = Color(0xFF38BDF8)             // Info Sky Blue
val RiskHighOrange = Color(0xFFF97316)        // Safety Orange Intermediate Danger

// 5. Text & Content Hierarchy
val TextPrimary = Color(0xFFF8FAFC)           // 98% Light White
val TextSecondary = Color(0xFF94A3B8)         // Slate 400 Muted
val TextTertiary = Color(0xFF64748B)          // Slate 500 Low Emphasis
val TextCyan = Color(0xFF38BDF8)              // Highlight Accent Text
val White = Color(0xFFFFFFFF)                 // Pure High-Contrast White

// 6. Pre-Compiled Gradient Brushes
val CyberGradientPrimary = Brush.linearGradient(
    colors = listOf(CyberElectricBlue, CyberCyan)
)

val CyberGradientViolet = Brush.linearGradient(
    colors = listOf(CyberViolet, CyberPurple)
)

val CyberGradientShield = Brush.linearGradient(
    colors = listOf(CyberElectricBlue, CyberViolet, CyberCyan)
)

val CyberGradientCardBorder = Brush.linearGradient(
    colors = listOf(
        Color(0x6600E5FF),
        Color(0x222563EB),
        Color(0x447C3AED)
    )
)

val CyberGradientBackground = Brush.verticalGradient(
    colors = listOf(
        VoidDarkNavy,
        CyberNavyDeep,
        MidnightNavy
    )
)

val CrystalGlassBorderBrush = Brush.verticalGradient(
    colors = listOf(
        BorderHighlight,
        CrystalGlassBorder,
        Color(0x1021D4FD)
    )
)

val DualLayerBorderBrush = Brush.linearGradient(
    colors = listOf(
        Color(0x8021D4FD),
        Color(0x33147DCC),
        Color(0x4D8B5CF6)
    )
)

val CrystalSurfaceBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xB80A1528),
        Color(0x8C050B16)
    )
)

// 7. 3D Glassmorphism Depth, Refraction & Switch Tokens
val GlassSurfaceRecessed = Color(0x85050B16)     // ~52% BaseVoid recessed well
val GlassSurfaceElevated = Color(0xC70E1C34)     // ~78% elevated navy glass
val GlassSurfaceFloating = Color(0xDB0B1528)     // ~86% floating nav / modal glass
val GlassScrim = Color(0xB8030710)               // ~72% dark translucent modal scrim

val GlassInnerShadow = Color(0x6B02060E)         // 42% deep-void inner bevel shadow
val GlassAmbientShadow = Color(0x8002050B)       // 50% soft ambient drop shadow
val GlassSpecularTop = Color(0x3DF1F7FF)         // 24% icy-white top specular reflection
val GlassSpecularCyan = Color(0x4D21D4FD)        // 30% electric-cyan rim highlight
val GlassSpecularViolet = Color(0x4D8B5CF6)      // 30% AI-violet rim highlight
val GlassRefractionGlow = Color(0x2E21D4FD)      // 18% subtle cyan halo

val GlassSwitchTrackOff = Color(0x730A1528)      // 45% SubsurfaceCanvas translucent track
val GlassSwitchTrackCyan = Color(0x4721D4FD)     // 28% ElectricCyan active track
val GlassSwitchTrackViolet = Color(0x478B5CF6)   // 28% AiViolet active track
val GlassSwitchThumbLight = Color(0xFFF1F7FF)    // Icy metallic specular cap
val GlassSwitchThumbMid = Color(0xFFB8D4F2)      // Cool ice-blue midtone
val GlassSwitchThumbDark = Color(0xFF5A7CA6)     // Recessed underside metallic shade

val GlassBackdropGradient = Brush.verticalGradient(
    colors = listOf(
        BaseVoid,
        SubsurfaceCanvas,
        MidnightNavy
    )
)

val GlassPanelRecessedBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0x99050B16),
        Color(0x7A0A1528)
    )
)

val GlassPanelElevatedBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xD111203B),
        Color(0xB30A1528)
    )
)

val GlassFloatingNavBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xE6101E38),
        Color(0xD9071020)
    )
)

val GlassSpecularRimBrush = Brush.verticalGradient(
    colors = listOf(
        GlassSpecularTop,
        Color(0x3321D4FD),
        Color(0x148B5CF6)
    )
)

val GlassVioletBorderBrush = Brush.linearGradient(
    colors = listOf(
        Color(0x668B5CF6),
        Color(0x33147DCC),
        Color(0x5521D4FD)
    )
)

val GlassThumbMetallicBrush = Brush.linearGradient(
    colors = listOf(
        GlassSwitchThumbLight,
        GlassSwitchThumbMid,
        GlassSwitchThumbDark
    )
)

@Preview(name = "Cybernexus Color Tokens Preview", showBackground = true, backgroundColor = 0xFF070B14)
@Composable
fun CyberColorsPreview() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "CYBERNEXUS COLOR PALETTE",
            color = CyberCyan,
            fontSize = 14.sp
        )

        listOf(
            "CyberCyan" to CyberCyan,
            "CyberElectricBlue" to CyberElectricBlue,
            "CyberViolet" to CyberViolet,
            "CyberSuccess" to CyberSuccess,
            "CyberWarning" to CyberWarning,
            "CyberError" to CyberError,
            "CyberNavyDeep" to CyberNavyDeep,
            "CyberNavySurface" to CyberNavySurface,
            "CyberNavyCard" to CyberNavyCard
        ).forEach { (name, color) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(CyberNavyCard)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = name, color = TextPrimary, fontSize = 12.sp)
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(1.dp, GlassBorder, CircleShape)
                )
            }
        }
    }
}
