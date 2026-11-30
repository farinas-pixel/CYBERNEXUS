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
 * Phase 3 Wave 2 Unit Test Suite — Validating tactical screen contracts,
 * navigation routing integrity, 3D asset resource bindings, and Real 3D Crystal Glassmorphism tokens.
 */
class Phase3Wave2ScreensContractTest {

    @Test
    fun test_wave2Destinations_areRegisteredAndResolvable() {
        val aiCore = NavDestination.fromRoute("quantum_ai_core_screen")
        assertEquals(NavDestination.QuantumAiCore, aiCore)
        assertEquals("Quantum AI Core", aiCore?.title)

        val killChain = NavDestination.fromRoute("killchain_attack_graph_screen")
        assertEquals(NavDestination.KillChainAttackGraph, killChain)
        assertEquals("Kill Chain Attack Graph", killChain?.title)

        val darkWeb = NavDestination.fromRoute("dark_web_breach_screen")
        assertEquals(NavDestination.DarkWebBreach, darkWeb)
        assertEquals("Dark Web Breach Intelligence", darkWeb?.title)

        val advSim = NavDestination.fromRoute("adversary_simulation_screen")
        assertEquals(NavDestination.AdversarySimulation, advSim)
        assertEquals("Adversary Simulation", advSim?.title)

        val zeroTrust = NavDestination.fromRoute("zero_trust_settings_screen")
        assertEquals(NavDestination.ZeroTrustSettings, zeroTrust)
        assertEquals("Zero Trust Governance Settings", zeroTrust?.title)

        val keyLifecycle = NavDestination.fromRoute("cryptographic_key_lifecycle_screen")
        assertEquals(NavDestination.CryptographicKeyLifecycle, keyLifecycle)
        assertEquals("Cryptographic Key Lifecycle", keyLifecycle?.title)

        val quarantine = NavDestination.fromRoute("quantum_scan_quarantine_screen")
        assertEquals(NavDestination.QuantumScanQuarantine, quarantine)
        assertEquals("Quantum Scan Threat Quarantine", quarantine?.title)

        val assistant = NavDestination.fromRoute("nexus_assistant_screen")
        assertEquals(NavDestination.NexusAssistant, assistant)
        assertEquals("Nexus AI Assistant", assistant?.title)
    }

    @Test
    fun test_wave2Navigation_backstackFlow() {
        val navigator = NexusNavigator(NavDestination.Dashboard)
        assertFalse(navigator.canGoBack)

        // Navigate through Phase 3 Wave 2 screens
        navigator.navigate(NavDestination.NexusAssistant)
        assertEquals(NavDestination.NexusAssistant, navigator.currentDestination)
        assertTrue(navigator.canGoBack)

        navigator.navigate(NavDestination.QuantumAiCore)
        assertEquals(NavDestination.QuantumAiCore, navigator.currentDestination)

        navigator.navigate(NavDestination.KillChainAttackGraph)
        assertEquals(NavDestination.KillChainAttackGraph, navigator.currentDestination)

        navigator.navigate(NavDestination.DarkWebBreach)
        assertEquals(NavDestination.DarkWebBreach, navigator.currentDestination)

        navigator.navigate(NavDestination.AdversarySimulation)
        assertEquals(NavDestination.AdversarySimulation, navigator.currentDestination)

        navigator.navigate(NavDestination.ZeroTrustSettings)
        assertEquals(NavDestination.ZeroTrustSettings, navigator.currentDestination)

        navigator.navigate(NavDestination.CryptographicKeyLifecycle)
        assertEquals(NavDestination.CryptographicKeyLifecycle, navigator.currentDestination)

        navigator.navigate(NavDestination.QuantumScanQuarantine)
        assertEquals(NavDestination.QuantumScanQuarantine, navigator.currentDestination)

        // Pop back in reverse order
        assertTrue(navigator.popBackStack())
        assertEquals(NavDestination.CryptographicKeyLifecycle, navigator.currentDestination)

        assertTrue(navigator.popBackStack())
        assertEquals(NavDestination.ZeroTrustSettings, navigator.currentDestination)

        assertTrue(navigator.popBackStack())
        assertEquals(NavDestination.AdversarySimulation, navigator.currentDestination)

        assertTrue(navigator.popBackStack())
        assertEquals(NavDestination.DarkWebBreach, navigator.currentDestination)

        assertTrue(navigator.popBackStack())
        assertEquals(NavDestination.KillChainAttackGraph, navigator.currentDestination)

        assertTrue(navigator.popBackStack())
        assertEquals(NavDestination.QuantumAiCore, navigator.currentDestination)

        assertTrue(navigator.popBackStack())
        assertEquals(NavDestination.NexusAssistant, navigator.currentDestination)

        assertTrue(navigator.popBackStack())
        assertEquals(NavDestination.Dashboard, navigator.currentDestination)

        assertFalse(navigator.canGoBack)
    }

    @Test
    fun test_cinematic3DDrawables_allFourCoreAssetsExist() {
        assertNotEquals(0, R.drawable.cinematic_3d_companion)
        assertNotEquals(0, R.drawable.cinematic_3d_ai_core)
        assertNotEquals(0, R.drawable.cinematic_3d_earth)
        assertNotEquals(0, R.drawable.cinematic_3d_shield)
    }

    @Test
    fun test_tacticalCatalog_containsAllEightPhase3Screens() {
        val tactical = NavDestination.tacticalDestinations
        assertTrue(tactical.contains(NavDestination.NexusAssistant))
        assertTrue(tactical.contains(NavDestination.QuantumAiCore))
        assertTrue(tactical.contains(NavDestination.KillChainAttackGraph))
        assertTrue(tactical.contains(NavDestination.DarkWebBreach))
        assertTrue(tactical.contains(NavDestination.AdversarySimulation))
        assertTrue(tactical.contains(NavDestination.ZeroTrustSettings))
        assertTrue(tactical.contains(NavDestination.CryptographicKeyLifecycle))
        assertTrue(tactical.contains(NavDestination.QuantumScanQuarantine))
    }

    @Test
    fun test_real3DCrystalGlassmorphism_tokensAdhereToStitchSpecs() {
        assertEquals(0xFF050B16.toInt(), BaseVoid.toArgb())
        assertEquals(0xFF0A1528.toInt(), SubsurfaceCanvas.toArgb())
        assertEquals(0xFF21D4FD.toInt(), ElectricCyan.toArgb())
        assertEquals(0xFF147DCC.toInt(), PrimaryCore.toArgb())
        assertEquals(0xFF8B5CF6.toInt(), AiViolet.toArgb())
        assertEquals(0xA60A1528.toInt(), CrystalGlassBackground.toArgb())
        assertNotNull(DualLayerBorderBrush)
        assertNotNull(BorderHighlight)
    }
}
