package com.cybernexus.ai.ui.screens

import androidx.compose.ui.graphics.toArgb
import com.cybernexus.ai.R
import com.cybernexus.ai.domain.assistant.model.AssistantUiState
import com.cybernexus.ai.domain.assistant.model.AssistantVoiceState
import com.cybernexus.ai.navigation.NavDestination
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.ui.theme.AiViolet
import com.cybernexus.ai.ui.theme.BaseVoid
import com.cybernexus.ai.ui.theme.BorderHighlight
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
 * Phase 3 Wave 2A Unit Test Suite — Validating tactical screen contracts,
 * navigation routing integrity, 3D resource bindings, and Real 3D Crystal Glassmorphism tokens
 * for NexusAssistantScreen, QuantumAiCoreScreen, KillChainAttackGraphScreen, and DarkWebBreachScreen.
 */
class Phase3Wave2AScreensContractTest {

    @Test
    fun test_wave2ADestinations_areRegisteredAndResolvable() {
        val assistant = NavDestination.fromRoute("nexus_assistant_screen")
        assertNotNull(assistant)
        assertEquals(NavDestination.NexusAssistant, assistant)
        assertEquals("Nexus AI Assistant", assistant?.title)

        val quantumCore = NavDestination.fromRoute("quantum_ai_core_screen")
        assertNotNull(quantumCore)
        assertEquals(NavDestination.QuantumAiCore, quantumCore)
        assertEquals("Quantum AI Core", quantumCore?.title)

        val killChain = NavDestination.fromRoute("killchain_attack_graph_screen")
        assertNotNull(killChain)
        assertEquals(NavDestination.KillChainAttackGraph, killChain)
        assertEquals("Kill Chain Attack Graph", killChain?.title)

        val darkWeb = NavDestination.fromRoute("dark_web_breach_screen")
        assertNotNull(darkWeb)
        assertEquals(NavDestination.DarkWebBreach, darkWeb)
        assertEquals("Dark Web Breach Intelligence", darkWeb?.title)
    }

    @Test
    fun test_wave2ANavigation_backstackTraversal() {
        val navigator = NexusNavigator(NavDestination.Dashboard)
        assertFalse(navigator.canGoBack)

        // 1. Navigate to NexusAssistant
        navigator.navigate(NavDestination.NexusAssistant)
        assertEquals(NavDestination.NexusAssistant, navigator.currentDestination)
        assertTrue(navigator.canGoBack)

        // 2. Navigate to QuantumAiCore
        navigator.navigate(NavDestination.QuantumAiCore)
        assertEquals(NavDestination.QuantumAiCore, navigator.currentDestination)

        // 3. Navigate to KillChainAttackGraph
        navigator.navigate(NavDestination.KillChainAttackGraph)
        assertEquals(NavDestination.KillChainAttackGraph, navigator.currentDestination)

        // 4. Navigate to DarkWebBreach
        navigator.navigate(NavDestination.DarkWebBreach)
        assertEquals(NavDestination.DarkWebBreach, navigator.currentDestination)

        // Pop backstack sequentially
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
    fun test_cinematic3DDrawables_existAndAreNonZero() {
        assertNotEquals(0, R.drawable.cinematic_3d_companion)
        assertNotEquals(0, R.drawable.cinematic_3d_ai_core)
        assertNotEquals(0, R.drawable.cinematic_3d_earth)
        assertNotEquals(0, R.drawable.cinematic_3d_shield)
    }

    @Test
    fun test_real3DCrystalGlassmorphism_tokensFidelity() {
        // Base Void #050B16
        assertEquals(0xFF050B16.toInt(), BaseVoid.toArgb())

        // Subsurface Canvas #0A1528
        assertEquals(0xFF0A1528.toInt(), SubsurfaceCanvas.toArgb())

        // Primary Core #147DCC
        assertEquals(0xFF147DCC.toInt(), PrimaryCore.toArgb())

        // Electric Cyan #21D4FD
        assertEquals(0xFF21D4FD.toInt(), ElectricCyan.toArgb())

        // AI Violet #8B5CF6
        assertEquals(0xFF8B5CF6.toInt(), AiViolet.toArgb())

        // Border Highlight rgba(241, 247, 255, 0.20)
        assertEquals(0x33F1F7FF, BorderHighlight.toArgb())
    }

    @Test
    fun test_assistantVoiceState_lifecycleModel() {
        val states = AssistantVoiceState.values()
        assertTrue(states.contains(AssistantVoiceState.IDLE))
        assertTrue(states.contains(AssistantVoiceState.LISTENING))
        assertTrue(states.contains(AssistantVoiceState.PROCESSING))
        assertTrue(states.contains(AssistantVoiceState.SPEAKING))
        assertTrue(states.contains(AssistantVoiceState.ERROR))

        val defaultUiState = AssistantUiState()
        assertEquals(AssistantVoiceState.IDLE, defaultUiState.voiceState)
        assertEquals(0f, defaultUiState.rmsDbLevel, 0.001f)
        assertFalse(defaultUiState.isSpeaking)
        assertFalse(defaultUiState.isMicPermissionGranted)
        assertEquals("", defaultUiState.recognizedTranscript)
    }
}
