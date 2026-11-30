package com.cybernexus.ai.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ColorTokensTest {

    @Test
    fun test_real3DCrystalGlassmorphismTokens_matchStitchDesignContract() {
        // Base Void & Subsurface
        assertEquals(Color(0xFF050B16), BaseVoid)
        assertEquals(Color(0xFF0A1528), SubsurfaceCanvas)
        assertEquals(SubsurfaceCanvas, Subsurface)

        // Primary Core, Electric Cyan, AI Violet
        assertEquals(Color(0xFF147DCC), PrimaryCore)
        assertEquals(Color(0xFF21D4FD), ElectricCyan)
        assertEquals(Color(0xFF8B5CF6), AiViolet)

        // Glassmorphism Alphas & Specular Top-Edge Insets
        assertEquals(Color(0xA60A1528), CrystalGlassBackground) // rgba(10, 21, 40, 0.65)
        assertEquals(CrystalGlassBackground, GlassBackgroundCrystal)
        assertEquals(Color(0x33F1F7FF), BorderHighlight)        // rgba(241, 247, 255, 0.20)
        assertEquals(Color(0x4021D4FD), CrystalGlassBorder)     // rgba(33, 212, 253, 0.25)
        assertEquals(Color(0xFFF1F7FF), TextPrimaryIcy)
        assertEquals(Color(0x99F1F7FF), TextMutedTelemetry)     // rgba(241, 247, 255, 0.60)
        assertEquals(Color(0x0821D4FD), MicroGridLine)          // rgba(33, 212, 253, 0.03)
    }

    @Test
    fun test_gradientBrushes_areInitialized() {
        assertNotNull(CrystalGlassBorderBrush)
        assertNotNull(DualLayerBorderBrush)
        assertNotNull(CrystalSurfaceBrush)
        assertNotNull(CyberGradientPrimary)
        assertNotNull(CyberGradientViolet)
        assertNotNull(CyberGradientShield)
    }
}
