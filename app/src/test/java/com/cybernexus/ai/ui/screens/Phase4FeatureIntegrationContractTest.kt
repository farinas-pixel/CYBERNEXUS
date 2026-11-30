package com.cybernexus.ai.ui.screens

import com.cybernexus.ai.R
import com.cybernexus.ai.domain.ai.model.ProviderType
import com.cybernexus.ai.domain.audit.model.AuditCategory
import com.cybernexus.ai.domain.audit.model.AuditEventType
import com.cybernexus.ai.navigation.NavDestination
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.ui.viewmodel.QuantumAiCoreViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Phase 4 Feature Integration Contract Test Suite.
 * Validates full integration of all 7 tactical screens, Quantum AI Core ViewModel routing,
 * complete 19-screen tactical catalog registration, navigation backstack flows, and audit vault event contracts.
 */
class Phase4FeatureIntegrationContractTest {

    @Test
    fun test_phase4Destinations_areRegisteredAndResolvable() {
        val execCompliance = NavDestination.fromRoute("executive_compliance_screen")
        assertEquals(NavDestination.ExecutiveCompliance, execCompliance)
        assertEquals("Executive Compliance Posture", execCompliance?.title)

        val fieldTablet = NavDestination.fromRoute("field_tablet_console_screen")
        assertEquals(NavDestination.FieldTabletConsole, fieldTablet)
        assertEquals("Field Tablet Console", fieldTablet?.title)

        val globalMesh = NavDestination.fromRoute("global_mesh_topology_screen")
        assertEquals(NavDestination.GlobalMeshTopology, globalMesh)
        assertEquals("Global Mesh Satellite Topology", globalMesh?.title)

        val enclaveOnboard = NavDestination.fromRoute("enclave_onboarding_screen")
        assertEquals(NavDestination.EnclaveOnboarding, enclaveOnboard)
        assertEquals("Hardware Enclave Onboarding", enclaveOnboard?.title)

        val neuralBiometric = NavDestination.fromRoute("neural_biometric_attestation_screen")
        assertEquals(NavDestination.NeuralBiometricAttestation, neuralBiometric)
        assertEquals("Neural Biometric Attestation", neuralBiometric?.title)

        val threatRemediation = NavDestination.fromRoute("threat_forensic_remediation_screen")
        assertEquals(NavDestination.ThreatForensicRemediation, threatRemediation)
        assertEquals("Threat Forensic Remediation", threatRemediation?.title)

        val pamGov = NavDestination.fromRoute("pam_identity_governance_screen")
        assertEquals(NavDestination.PamIdentityGovernance, pamGov)
        assertEquals("Zero Trust PAM Identity Governance", pamGov?.title)
    }

    @Test
    fun test_phase4Navigation_backstackFlow() {
        val navigator = NexusNavigator(NavDestination.Dashboard)
        assertFalse(navigator.canGoBack)

        // Navigate through all 7 Phase 4 destinations
        navigator.navigate(NavDestination.ExecutiveCompliance)
        assertEquals(NavDestination.ExecutiveCompliance, navigator.currentDestination)
        assertTrue(navigator.canGoBack)

        navigator.navigate(NavDestination.FieldTabletConsole)
        assertEquals(NavDestination.FieldTabletConsole, navigator.currentDestination)

        navigator.navigate(NavDestination.GlobalMeshTopology)
        assertEquals(NavDestination.GlobalMeshTopology, navigator.currentDestination)

        navigator.navigate(NavDestination.EnclaveOnboarding)
        assertEquals(NavDestination.EnclaveOnboarding, navigator.currentDestination)

        navigator.navigate(NavDestination.NeuralBiometricAttestation)
        assertEquals(NavDestination.NeuralBiometricAttestation, navigator.currentDestination)

        navigator.navigate(NavDestination.ThreatForensicRemediation)
        assertEquals(NavDestination.ThreatForensicRemediation, navigator.currentDestination)

        navigator.navigate(NavDestination.PamIdentityGovernance)
        assertEquals(NavDestination.PamIdentityGovernance, navigator.currentDestination)

        // Pop back in reverse order
        assertTrue(navigator.popBackStack())
        assertEquals(NavDestination.ThreatForensicRemediation, navigator.currentDestination)

        assertTrue(navigator.popBackStack())
        assertEquals(NavDestination.NeuralBiometricAttestation, navigator.currentDestination)

        assertTrue(navigator.popBackStack())
        assertEquals(NavDestination.EnclaveOnboarding, navigator.currentDestination)

        assertTrue(navigator.popBackStack())
        assertEquals(NavDestination.GlobalMeshTopology, navigator.currentDestination)

        assertTrue(navigator.popBackStack())
        assertEquals(NavDestination.FieldTabletConsole, navigator.currentDestination)

        assertTrue(navigator.popBackStack())
        assertEquals(NavDestination.ExecutiveCompliance, navigator.currentDestination)

        assertTrue(navigator.popBackStack())
        assertEquals(NavDestination.Dashboard, navigator.currentDestination)

        assertFalse(navigator.canGoBack)
    }

    @Test
    fun test_tacticalCatalog_containsAllNineteenStitchScreens() {
        val tactical = NavDestination.tacticalDestinations
        assertEquals(19, tactical.size)

        // Phase 2 Wave 1
        assertTrue(tactical.contains(NavDestination.ActiveProtection))
        assertTrue(tactical.contains(NavDestination.GlobalThreatIntel))
        assertTrue(tactical.contains(NavDestination.SocCommandCenterHud))
        assertTrue(tactical.contains(NavDestination.QuantumKeyVault))

        // Phase 3 Wave 2
        assertTrue(tactical.contains(NavDestination.NexusAssistant))
        assertTrue(tactical.contains(NavDestination.QuantumAiCore))
        assertTrue(tactical.contains(NavDestination.KillChainAttackGraph))
        assertTrue(tactical.contains(NavDestination.DarkWebBreach))
        assertTrue(tactical.contains(NavDestination.AdversarySimulation))
        assertTrue(tactical.contains(NavDestination.ZeroTrustSettings))
        assertTrue(tactical.contains(NavDestination.CryptographicKeyLifecycle))
        assertTrue(tactical.contains(NavDestination.QuantumScanQuarantine))

        // Phase 4 Wave 3
        assertTrue(tactical.contains(NavDestination.ExecutiveCompliance))
        assertTrue(tactical.contains(NavDestination.FieldTabletConsole))
        assertTrue(tactical.contains(NavDestination.GlobalMeshTopology))
        assertTrue(tactical.contains(NavDestination.EnclaveOnboarding))
        assertTrue(tactical.contains(NavDestination.NeuralBiometricAttestation))
        assertTrue(tactical.contains(NavDestination.ThreatForensicRemediation))
        assertTrue(tactical.contains(NavDestination.PamIdentityGovernance))
    }

    @Test
    fun test_quantumAiCoreViewModel_tierSelectionAndDefaults() {
        val viewModel = QuantumAiCoreViewModel(orchestrator = null)

        assertEquals(14.8f, viewModel.tflops.value, 0.01f)
        assertEquals(ProviderType.LOCAL, viewModel.selectedTier.value)

        viewModel.selectTier(ProviderType.ON_DEVICE)
        assertEquals(ProviderType.ON_DEVICE, viewModel.selectedTier.value)

        viewModel.selectTier(ProviderType.CLOUD)
        assertEquals(ProviderType.CLOUD, viewModel.selectedTier.value)

        viewModel.selectTier(ProviderType.LOCAL)
        assertEquals(ProviderType.LOCAL, viewModel.selectedTier.value)

        // Initial default latencies
        assertTrue(viewModel.localLatencyMs.value > 0)
        assertTrue(viewModel.onDeviceLatencyMs.value > 0)
        assertTrue(viewModel.cloudLatencyMs.value > 0)
    }

    @Test
    fun test_auditVaultEventTypes_forPhase4Ceremonies() {
        val attestation = AuditEventType.INTEGRITY_ATTESTATION
        assertEquals(AuditCategory.SYSTEM_STATE, attestation.category)
        assertEquals("Platform Integrity Verification", attestation.displayTitle)

        val airgap = AuditEventType.AIR_GAPPED_MODE_TOGGLE
        assertEquals(AuditCategory.SYSTEM, airgap.category)
        assertEquals("Air-Gapped Privacy Mode Toggle", airgap.displayTitle)

        val tamper = AuditEventType.TAMPER_CHECK
        assertEquals(AuditCategory.SYSTEM_STATE, tamper.category)
        assertEquals("Runtime Tamper Verification", tamper.displayTitle)
    }

    @Test
    fun test_forensicTabEnum_hasAllThreeInspectors() {
        val tabs = ForensicTab.values()
        assertEquals(3, tabs.size)
        assertTrue(tabs.contains(ForensicTab.HEX))
        assertTrue(tabs.contains(ForensicTab.STACK))
        assertTrue(tabs.contains(ForensicTab.NETWORK))
    }
}
