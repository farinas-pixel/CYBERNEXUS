package com.cybernexus.ai.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ==========================================
// CYBERNEXUS AI — Centralized 3D Glassmorphism Tokens
// ==========================================

object CyberGlassOpacity {
    const val SURFACE_RECESSED: Float = 0.52f      // Recessed wells & secondary panels
    const val SURFACE_BASE: Float = 0.65f          // Standard glass cards (matches CrystalGlassBackground 0xA6)
    const val SURFACE_ELEVATED: Float = 0.78f      // Elevated panels, top bars, active chips
    const val SURFACE_FLOATING: Float = 0.86f      // Floating nav bar, dialogs, bottom sheets
    const val SPECULAR_TOP: Float = 0.24f          // Upper bevel specular edge highlight
    const val SPECULAR_SIDE: Float = 0.12f         // Lateral refraction sheen
    const val INNER_SHADOW: Float = 0.42f          // Recessed top/bottom inner shadow depth
    const val AMBIENT_SHADOW: Float = 0.50f        // Soft drop shadow beneath floating glass
    const val REFRACTION_GLOW: Float = 0.18f       // Subtle cyan/violet rim glow
    const val SWITCH_TRACK_OFF: Float = 0.45f      // Unchecked translucent glass track
    const val SWITCH_TRACK_ON: Float = 0.28f       // Checked illuminated glass track tint
    const val DISABLED_CONTAINER: Float = 0.38f    // Disabled glass plate alpha
    const val DISABLED_CONTENT: Float = 0.45f      // Disabled text/thumb/icon alpha
    const val SCRIM: Float = 0.72f                 // Modal dialog / bottom sheet backdrop scrim
}

object CyberGlassElevation {
    val Level0Void: Dp = 0.dp          // BaseVoid canvas
    val Level1Recessed: Dp = 1.dp      // Recessed telemetry wells (inner shadow)
    val Level2Glass: Dp = 4.dp         // Standard GlassCard / GlassInputField
    val Level3Elevated: Dp = 8.dp      // Elevated GlassPanel / GlassTopBar / active chip
    val Level4Floating: Dp = 14.dp     // Floating GlassNavigationBar / 3D Switch Thumb
    val Level5Modal: Dp = 24.dp        // GlassDialog / GlassBottomSheet

    // Soft ambient shadow offsets & spreads for native drawBehind rendering
    val AmbientShadowOffsetY: Dp = 6.dp
    val AmbientShadowSpread: Dp = 4.dp
    val FloatingShadowOffsetY: Dp = 10.dp
    val ThumbShadowOffsetY: Dp = 2.dp
}

object CyberGlassBorderTokens {
    val HairlineWidth: Dp = 0.75.dp
    val StandardWidth: Dp = 1.dp
    val AccentWidth: Dp = 1.25.dp
    val FocusedWidth: Dp = 1.5.dp
    val InnerShadowStrokeWidth: Dp = 1.5.dp
    val SpecularHighlightWidth: Dp = 1.dp

    val DefaultRimColor: Color = CrystalGlassBorder
    val SpecularTopColor: Color = BorderHighlight
    val FocusedRimColor: Color = ElectricCyan
    val VioletRimColor: Color = AiViolet
    val DisabledRimColor: Color = Color(0x33334155)
}

object CyberGlassMotion {
    const val FAST_DURATION_MS: Int = 150
    const val STANDARD_DURATION_MS: Int = 240
    const val EMPHASIS_DURATION_MS: Int = 360
    const val AMBIENT_PULSE_MS: Int = 2800

    const val PRESSED_SCALE: Float = 0.985f
    const val BUTTON_PRESSED_SCALE: Float = 0.975f
    const val SWITCH_THUMB_PRESSED_SCALE: Float = 0.94f
    const val HOVER_ELEVATION_BOOST_DP: Float = 2f

    // Spring tuning for 3D GlassSwitch thumb & floating nav indicator
    const val SWITCH_SPRING_DAMPING: Float = 0.72f
    const val SWITCH_SPRING_STIFFNESS: Float = 520f
    const val PANEL_SPRING_DAMPING: Float = 0.80f
    const val PANEL_SPRING_STIFFNESS: Float = 380f

    val StandardEasing: Easing = FastOutSlowInEasing
    val GlassRevealEasing: Easing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
}

@Immutable
data class CyberGlassTokens(
    val canvasBackdrop: Color = BaseVoid,
    val subsurfaceWell: Color = SubsurfaceCanvas,
    val primaryAccent: Color = PrimaryCore,
    val cyanAccent: Color = ElectricCyan,
    val violetAccent: Color = AiViolet,
    val textPrimary: Color = TextPrimaryIcy,
    val textMuted: Color = TextMutedTelemetry,
    val surfaceRecessedColor: Color = GlassSurfaceRecessed,
    val surfaceBaseColor: Color = CrystalGlassBackground,
    val surfaceElevatedColor: Color = GlassSurfaceElevated,
    val surfaceFloatingColor: Color = GlassSurfaceFloating,
    val innerShadowColor: Color = GlassInnerShadow,
    val ambientShadowColor: Color = GlassAmbientShadow,
    val specularHighlightColor: Color = BorderHighlight,
    val borderBrush: Brush = DualLayerBorderBrush,
    val surfaceBrush: Brush = CrystalSurfaceBrush,
    val defaultCornerRadius: Dp = CornerRadiusLarge,
    val borderWidth: Dp = CyberGlassBorderTokens.StandardWidth,
    val defaultElevation: Dp = CyberGlassElevation.Level2Glass
) {
    companion object {
        val Default: CyberGlassTokens = CyberGlassTokens()
    }
}

val LocalCyberGlassTokens = staticCompositionLocalOf { CyberGlassTokens.Default }

val CyberGlass: CyberGlassTokens
    @Composable
    @ReadOnlyComposable
    get() = LocalCyberGlassTokens.current
