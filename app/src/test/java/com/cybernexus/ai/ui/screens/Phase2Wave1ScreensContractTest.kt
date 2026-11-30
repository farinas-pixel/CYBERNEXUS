package com.cybernexus.ai.ui.screens

import androidx.compose.ui.graphics.toArgb
import com.cybernexus.ai.R
import com.cybernexus.ai.navigation.NavDestination
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.ui.theme.AiViolet
import com.cybernexus.ai.ui.theme.BaseVoid
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CrystalGlassBackground
import com.cybernexus.ai.ui.theme.DualLayerBorderBrush
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.PrimaryCore
import com.cybernexus.ai.ui.theme.SubsurfaceCanvas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Phase 2 Wave 1 Unit Test Suite — Validating tactical screen contracts,
 * navigation routing integrity, resource bindings, and Real 3D Crystal Glassmorphism tokens.
 */
class Phase2Wave1ScreensContractTest {

    @Test
    fun test_wave1Destinations_areRegisteredAndResolvable() {
        val activeProt = NavDestination.fromRoute("active_protection_screen")
        assertEquals(NavDestination.ActiveProtection, activeProt)
        assertEquals("Active Protection", activeProt?.title)

        val threatIntel = NavDestination.fromRoute("global_threat_intel_screen")
        assertEquals(NavDestination.GlobalThreatIntel, threatIntel)
        assertEquals("Global Threat Intel", threatIntel?.title)

        val socHud = NavDestination.fromRoute("soc_command_center_hud_screen")
        assertEquals(NavDestination.SocCommandCenterHud, socHud)
        assertEquals("SOC Command Center HUD", socHud?.title)

        val keyVault = NavDestination.fromRoute("quantum_key_vault_screen")
        assertEquals(NavDestination.QuantumKeyVault, keyVault)
        assertEquals("Quantum Key Vault", keyVault?.title)
    }

    @Test
    fun test_wave1Navigation_backstackFlow() {
        val navigator = NexusNavigator(NavDestination.Dashboard)
        assertFalse(navigator.canGoBack)

        // Navigate to ActiveProtection
        navigator.navigate(NavDestination.ActiveProtection)
        assertEquals(NavDestination.ActiveProtection, navigator.currentDestination)
        assertTrue(navigator.canGoBack)

        // Navigate to GlobalThreatIntel
        navigator.navigate(NavDestination.GlobalThreatIntel)
        assertEquals(NavDestination.GlobalThreatIntel, navigator.currentDestination)

        // Navigate to SocCommandCenterHud
        navigator.navigate(NavDestination.SocCommandCenterHud)
        assertEquals(NavDestination.SocCommandCenterHud, navigator.currentDestination)

        // Navigate to QuantumKeyVault
        navigator.navigate(NavDestination.QuantumKeyVault)
        assertEquals(NavDestination.QuantumKeyVault, navigator.currentDestination)

        // Pop back
        assertTrue(navigator.popBackStack())
        assertEquals(NavDestination.SocCommandCenterHud, navigator.currentDestination)

        assertTrue(navigator.popBackStack())
        assertEquals(NavDestination.GlobalThreatIntel, navigator.currentDestination)

        assertTrue(navigator.popBackStack())
        assertEquals(NavDestination.ActiveProtection, navigator.currentDestination)

        assertTrue(navigator.popBackStack())
        assertEquals(NavDestination.Dashboard, navigator.currentDestination)

        assertFalse(navigator.canGoBack)
    }

    @Test
    fun test_cinematic3DDrawables_existAndAreNonZero() {
        assertNotEquals(0, R.drawable.cinematic_3d_shield)
        assertNotEquals(0, R.drawable.cinematic_3d_earth)
        assertNotEquals(0, R.drawable.cinematic_3d_ai_core)
        assertNotEquals(0, R.drawable.cinematic_3d_companion)
    }

    @Test
    fun test_real3DCrystalGlassmorphism_tokensAdhereToStitchSpecs() {
        // Base Void must match #050B16
        assertEquals(0xFF050B16.toInt(), BaseVoid.toArgb())

        // Subsurface Canvas must match #0A1528
        assertEquals(0xFF0A1528.toInt(), SubsurfaceCanvas.toArgb())

        // Electric Cyan must match #21D4FD
        assertEquals(0xFF21D4FD.toInt(), ElectricCyan.toArgb())

        // Primary Core must match #147DCC
        assertEquals(0xFF147DCC.toInt(), PrimaryCore.toArgb())

        // AI Violet must match #8B5CF6
        assertEquals(0xFF8B5CF6.toInt(), AiViolet.toArgb())

        // Crystal Glass background plate
        assertEquals(0xA60A1528.toInt(), CrystalGlassBackground.toArgb())

        // Dual Layer Border Brush must not be null
        assertNotNull(DualLayerBorderBrush)
        assertNotNull(BorderHighlight)
    }

    @Test
    fun test_tacticalDestinations_allIncludeWave1Screens() {
        val tactical = NavDestination.tacticalDestinations
        assertTrue(tactical.contains(NavDestination.ActiveProtection))
        assertTrue(tactical.contains(NavDestination.GlobalThreatIntel))
        assertTrue(tactical.contains(NavDestination.SocCommandCenterHud))
        assertTrue(tactical.contains(NavDestination.QuantumKeyVault))
    }
}
