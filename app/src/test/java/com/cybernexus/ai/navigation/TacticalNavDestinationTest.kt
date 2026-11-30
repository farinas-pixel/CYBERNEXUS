package com.cybernexus.ai.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TacticalNavDestinationTest {

    @Test
    fun test_tacticalDestinations_containsAll19StitchScreens() {
        val tactical = NavDestination.tacticalDestinations
        assertEquals(19, tactical.size)

        val expected = listOf(
            NavDestination.ActiveProtection,
            NavDestination.AdversarySimulation,
            NavDestination.CryptographicKeyLifecycle,
            NavDestination.DarkWebBreach,
            NavDestination.ExecutiveCompliance,
            NavDestination.FieldTabletConsole,
            NavDestination.GlobalMeshTopology,
            NavDestination.GlobalThreatIntel,
            NavDestination.EnclaveOnboarding,
            NavDestination.KillChainAttackGraph,
            NavDestination.NeuralBiometricAttestation,
            NavDestination.NexusAssistant,
            NavDestination.QuantumAiCore,
            NavDestination.QuantumKeyVault,
            NavDestination.QuantumScanQuarantine,
            NavDestination.ZeroTrustSettings,
            NavDestination.SocCommandCenterHud,
            NavDestination.ThreatForensicRemediation,
            NavDestination.PamIdentityGovernance
        )

        for (dest in expected) {
            assertTrue("Missing tactical destination: ${dest.route}", tactical.contains(dest))
        }
    }

    @Test
    fun test_fullCatalog_routesAreUniqueAndNonBlank() {
        val fullCatalog = NavDestination.fullCatalog
        val routeSet = mutableSetOf<String>()

        for (dest in fullCatalog) {
            assertTrue("Route cannot be blank: ${dest.javaClass.simpleName}", dest.route.isNotBlank())
            assertTrue("Title cannot be blank: ${dest.javaClass.simpleName}", dest.title.isNotBlank())
            assertFalse("Duplicate route in full catalog: ${dest.route}", routeSet.contains(dest.route))
            routeSet.add(dest.route)
        }

        assertEquals(fullCatalog.size, routeSet.size)
    }

    @Test
    fun test_fromRoute_resolvesCoreAndTacticalDestinations() {
        assertEquals(NavDestination.ActiveProtection, NavDestination.fromRoute("active_protection_screen"))
        assertEquals(NavDestination.ActiveProtection, NavDestination.fromRoute("ACTIVE_PROTECTION_SCREEN"))
        assertEquals(NavDestination.ActiveProtection, NavDestination.fromRoute("  active_protection_screen  "))
        assertEquals(NavDestination.QuantumAiCore, NavDestination.fromRoute("quantum_ai_core_screen"))
        assertEquals(NavDestination.QuantumAiCore, NavDestination.fromRoute("\tquantum_ai_core_screen\n"))
        assertEquals(NavDestination.SocCommandCenterHud, NavDestination.fromRoute("soc_command_center_hud_screen"))
        assertEquals(NavDestination.Dashboard, NavDestination.fromRoute("dashboard_screen"))
        assertEquals(NavDestination.NexusAssistant, NavDestination.fromRoute("nexus_assistant_screen"))
        assertNull(NavDestination.fromRoute("unknown_tactical_screen"))
        assertNull(NavDestination.fromRoute(""))
        assertNull(NavDestination.fromRoute("   "))
    }

    @Test
    fun test_nexusNavigator_navigateToRoute_tactical() {
        val navigator = NexusNavigator(NavDestination.Splash)
        val success = navigator.navigateToRoute("active_protection_screen")
        assertTrue(success)
        assertEquals(NavDestination.ActiveProtection, navigator.currentDestination)

        val fail = navigator.navigateToRoute("invalid_route_key")
        assertFalse(fail)
        assertEquals(NavDestination.ActiveProtection, navigator.currentDestination)
    }

    @Test
    fun test_nexusNavigator_navigateTactical() {
        val navigator = NexusNavigator(NavDestination.Splash)
        navigator.navigateTactical(NavDestination.KillChainAttackGraph)
        assertEquals(NavDestination.KillChainAttackGraph, navigator.currentDestination)
        assertTrue(navigator.canGoBack)
    }
}
