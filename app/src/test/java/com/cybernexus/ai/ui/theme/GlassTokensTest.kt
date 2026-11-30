package com.cybernexus.ai.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassTokensTest {

    private fun contrastRatio(foreground: Color, background: Color): Float {
        val l1 = foreground.luminance()
        val l2 = background.luminance()
        val lighter = maxOf(l1, l2)
        val darker = minOf(l1, l2)
        return (lighter + 0.05f) / (darker + 0.05f)
    }

    @Test
    fun test_cyberGlassOpacity_valuesWithinValidRange() {
        val opacities = listOf(
            CyberGlassOpacity.SURFACE_RECESSED,
            CyberGlassOpacity.SURFACE_BASE,
            CyberGlassOpacity.SURFACE_ELEVATED,
            CyberGlassOpacity.SURFACE_FLOATING,
            CyberGlassOpacity.SPECULAR_TOP,
            CyberGlassOpacity.SPECULAR_SIDE,
            CyberGlassOpacity.INNER_SHADOW,
            CyberGlassOpacity.AMBIENT_SHADOW,
            CyberGlassOpacity.REFRACTION_GLOW,
            CyberGlassOpacity.SWITCH_TRACK_OFF,
            CyberGlassOpacity.SWITCH_TRACK_ON,
            CyberGlassOpacity.DISABLED_CONTAINER,
            CyberGlassOpacity.DISABLED_CONTENT,
            CyberGlassOpacity.SCRIM
        )
        opacities.forEach { alpha ->
            assertTrue("Opacity $alpha must be in (0f, 1f]", alpha > 0f && alpha <= 1f)
        }
        assertTrue(CyberGlassOpacity.SURFACE_RECESSED < CyberGlassOpacity.SURFACE_BASE)
        assertTrue(CyberGlassOpacity.SURFACE_BASE < CyberGlassOpacity.SURFACE_ELEVATED)
        assertTrue(CyberGlassOpacity.SURFACE_ELEVATED < CyberGlassOpacity.SURFACE_FLOATING)
    }

    @Test
    fun test_cyberGlassElevation_isMonotonicallyOrdered() {
        assertEquals(0.dp, CyberGlassElevation.Level0Void)
        assertTrue(CyberGlassElevation.Level0Void < CyberGlassElevation.Level1Recessed)
        assertTrue(CyberGlassElevation.Level1Recessed < CyberGlassElevation.Level2Glass)
        assertTrue(CyberGlassElevation.Level2Glass < CyberGlassElevation.Level3Elevated)
        assertTrue(CyberGlassElevation.Level3Elevated < CyberGlassElevation.Level4Floating)
        assertTrue(CyberGlassElevation.Level4Floating < CyberGlassElevation.Level5Modal)
    }

    @Test
    fun test_cyberGlassMotion_durationsAndSpringsAreBounded() {
        assertTrue(CyberGlassMotion.FAST_DURATION_MS > 0)
        assertTrue(CyberGlassMotion.FAST_DURATION_MS < CyberGlassMotion.STANDARD_DURATION_MS)
        assertTrue(CyberGlassMotion.STANDARD_DURATION_MS < CyberGlassMotion.EMPHASIS_DURATION_MS)
        assertTrue(CyberGlassMotion.AMBIENT_PULSE_MS >= 1000)

        assertTrue(CyberGlassMotion.PRESSED_SCALE in 0.9f..0.999f)
        assertTrue(CyberGlassMotion.BUTTON_PRESSED_SCALE in 0.9f..0.999f)
        assertTrue(CyberGlassMotion.SWITCH_THUMB_PRESSED_SCALE in 0.85f..0.999f)

        assertTrue(CyberGlassMotion.SWITCH_SPRING_DAMPING in 0.1f..1.0f)
        assertTrue(CyberGlassMotion.SWITCH_SPRING_STIFFNESS > 0f)
        assertTrue(CyberGlassMotion.PANEL_SPRING_DAMPING in 0.1f..1.0f)
        assertTrue(CyberGlassMotion.PANEL_SPRING_STIFFNESS > 0f)
        assertNotNull(CyberGlassMotion.StandardEasing)
        assertNotNull(CyberGlassMotion.GlassRevealEasing)
    }

    @Test
    fun test_cyberGlassTokensDefault_andLocalProviderExist() {
        val defaults = CyberGlassTokens.Default
        assertEquals(BaseVoid, defaults.canvasBackdrop)
        assertEquals(SubsurfaceCanvas, defaults.subsurfaceWell)
        assertEquals(PrimaryCore, defaults.primaryAccent)
        assertEquals(ElectricCyan, defaults.cyanAccent)
        assertEquals(AiViolet, defaults.violetAccent)
        assertEquals(TextPrimaryIcy, defaults.textPrimary)
        assertEquals(TextMutedTelemetry, defaults.textMuted)
        assertEquals(CrystalGlassBackground, defaults.surfaceBaseColor)
        assertNotNull(defaults.borderBrush)
        assertNotNull(defaults.surfaceBrush)
        assertNotNull(LocalCyberGlassTokens)
    }

    @Test
    fun test_glassColorsAndBrushes_matchStitchPaletteAndWcagContrast() {
        assertEquals(0xFF050B16.toInt(), BaseVoid.toArgb())
        assertEquals(0xFF0A1528.toInt(), SubsurfaceCanvas.toArgb())
        assertEquals(0xFF147DCC.toInt(), PrimaryCore.toArgb())
        assertEquals(0xFF21D4FD.toInt(), ElectricCyan.toArgb())
        assertEquals(0xFF8B5CF6.toInt(), AiViolet.toArgb())
        assertEquals(0xFFF1F7FF.toInt(), TextPrimaryIcy.toArgb())

        assertNotNull(GlassBackdropGradient)
        assertNotNull(GlassPanelRecessedBrush)
        assertNotNull(GlassPanelElevatedBrush)
        assertNotNull(GlassFloatingNavBrush)
        assertNotNull(GlassSpecularRimBrush)
        assertNotNull(GlassVioletBorderBrush)
        assertNotNull(GlassThumbMetallicBrush)

        // WCAG AAA / AA contrast checks for primary icy text & electric cyan on dark canvases
        assertTrue(
            "TextPrimaryIcy on BaseVoid must exceed 10:1 contrast",
            contrastRatio(TextPrimaryIcy, BaseVoid) >= 10f
        )
        assertTrue(
            "TextPrimaryIcy on SubsurfaceCanvas must exceed 10:1 contrast",
            contrastRatio(TextPrimaryIcy, SubsurfaceCanvas) >= 10f
        )
        assertTrue(
            "ElectricCyan on BaseVoid must exceed 7:1 contrast",
            contrastRatio(ElectricCyan, BaseVoid) >= 7f
        )
    }

    @Test
    fun test_shapeAndSpacingTokens_satisfyAccessibilityAndGeometryInvariants() {
        assertTrue("WCAG touch target min >= 48dp", TouchTargetMin >= 48.dp)
        assertTrue(GlassNavBarHeight >= TouchTargetMin)
        assertTrue(GlassSwitchTrackWidth > GlassSwitchTrackHeight)
        assertTrue(GlassSwitchThumbSize + GlassSwitchThumbPadding * 2 <= GlassSwitchTrackHeight)

        assertNotNull(GlassCardShape)
        assertNotNull(GlassPanelShape)
        assertNotNull(GlassButtonShape)
        assertNotNull(GlassInputShape)
        assertNotNull(GlassChipShape)
        assertNotNull(GlassDialogShape)
        assertNotNull(GlassBottomSheetShape)
        assertNotNull(GlassNavBarShape)

        assertNotNull(MonospaceTelemetryStyle)
        assertNotNull(GlassSectionHeaderStyle)
        assertNotNull(GlassMetricValueStyle)
    }
}
