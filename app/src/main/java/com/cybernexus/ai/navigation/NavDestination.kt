package com.cybernexus.ai.navigation

/**
 * Type-safe navigation destination contract defining all Phase 2 UI/UX screens
 * and preserving Phase 1 foundation destinations.
 */
sealed interface NavDestination {
    val route: String
    val title: String

    // Auth & Onboarding Flow
    data object Splash : NavDestination {
        override val route: String = "splash_screen"
        override val title: String = "CYBERNEXUS AI"
    }

    data object Login : NavDestination {
        override val route: String = "login_screen"
        override val title: String = "Security Sign In"
    }

    data object Register : NavDestination {
        override val route: String = "register_screen"
        override val title: String = "Initialize Shield Account"
    }

    // Command Centre
    data object Dashboard : NavDestination {
        override val route: String = "dashboard_screen"
        override val title: String = "Nexus Command Centre"
    }

    // Core Security & Intelligence Modules
    data object LinkIntelligence : NavDestination {
        override val route: String = "link_intelligence_screen"
        override val title: String = "Link Intelligence"
    }

    data object MessageIntelligence : NavDestination {
        override val route: String = "message_intelligence_screen"
        override val title: String = "Message Intelligence"
    }

    data object QrShield : NavDestination {
        override val route: String = "qr_shield_screen"
        override val title: String = "QR Shield"
    }

    data object OpportunityXRay : NavDestination {
        override val route: String = "opportunity_xray_screen"
        override val title: String = "Opportunity X-Ray"
    }

    data object NexusAssistant : NavDestination {
        override val route: String = "nexus_assistant_screen"
        override val title: String = "Nexus AI Assistant"
    }

    data object PrivacyGuardian : NavDestination {
        override val route: String = "privacy_guardian_screen"
        override val title: String = "Privacy Guardian"
    }

    data object AppSecurity : NavDestination {
        override val route: String = "app_security_screen"
        override val title: String = "App Security Review"
    }

    data object ThreatConnection : NavDestination {
        override val route: String = "threat_connection_screen"
        override val title: String = "Threat Connection Engine"
    }

    data object ActivityHistory : NavDestination {
        override val route: String = "activity_history_screen"
        override val title: String = "Activity & Security Alerts"
    }

    // Phase 1 Engineering & Diagnostics Preserved
    data object Foundation : NavDestination {
        override val route: String = "foundation_screen"
        override val title: String = "Phase 1 Foundation"
    }

    // Stitch Tactical & Deep Intelligence Screens
    data object ActiveProtection : NavDestination {
        override val route: String = "active_protection_screen"
        override val title: String = "Active Protection"
    }

    data object AdversarySimulation : NavDestination {
        override val route: String = "adversary_simulation_screen"
        override val title: String = "Adversary Simulation"
    }

    data object CryptographicKeyLifecycle : NavDestination {
        override val route: String = "cryptographic_key_lifecycle_screen"
        override val title: String = "Cryptographic Key Lifecycle"
    }

    data object DarkWebBreach : NavDestination {
        override val route: String = "dark_web_breach_screen"
        override val title: String = "Dark Web Breach Intelligence"
    }

    data object ExecutiveCompliance : NavDestination {
        override val route: String = "executive_compliance_screen"
        override val title: String = "Executive Compliance Posture"
    }

    data object FieldTabletConsole : NavDestination {
        override val route: String = "field_tablet_console_screen"
        override val title: String = "Field Tablet Console"
    }

    data object GlobalMeshTopology : NavDestination {
        override val route: String = "global_mesh_topology_screen"
        override val title: String = "Global Mesh Satellite Topology"
    }

    data object GlobalThreatIntel : NavDestination {
        override val route: String = "global_threat_intel_screen"
        override val title: String = "Global Threat Intel"
    }

    data object EnclaveOnboarding : NavDestination {
        override val route: String = "enclave_onboarding_screen"
        override val title: String = "Hardware Enclave Onboarding"
    }

    data object KillChainAttackGraph : NavDestination {
        override val route: String = "killchain_attack_graph_screen"
        override val title: String = "Kill Chain Attack Graph"
    }

    data object NeuralBiometricAttestation : NavDestination {
        override val route: String = "neural_biometric_attestation_screen"
        override val title: String = "Neural Biometric Attestation"
    }

    data object QuantumAiCore : NavDestination {
        override val route: String = "quantum_ai_core_screen"
        override val title: String = "Quantum AI Core"
    }

    data object QuantumKeyVault : NavDestination {
        override val route: String = "quantum_key_vault_screen"
        override val title: String = "Quantum Key Vault"
    }

    data object QuantumScanQuarantine : NavDestination {
        override val route: String = "quantum_scan_quarantine_screen"
        override val title: String = "Quantum Scan Threat Quarantine"
    }

    data object ZeroTrustSettings : NavDestination {
        override val route: String = "zero_trust_settings_screen"
        override val title: String = "Zero Trust Governance Settings"
    }

    data object SocCommandCenterHud : NavDestination {
        override val route: String = "soc_command_center_hud_screen"
        override val title: String = "SOC Command Center HUD"
    }

    data object ThreatForensicRemediation : NavDestination {
        override val route: String = "threat_forensic_remediation_screen"
        override val title: String = "Threat Forensic Remediation"
    }

    data object PamIdentityGovernance : NavDestination {
        override val route: String = "pam_identity_governance_screen"
        override val title: String = "Zero Trust PAM Identity Governance"
    }

    companion object {
        val allDestinations: List<NavDestination> = listOf(
            Splash,
            Login,
            Register,
            Dashboard,
            LinkIntelligence,
            MessageIntelligence,
            QrShield,
            OpportunityXRay,
            NexusAssistant,
            PrivacyGuardian,
            AppSecurity,
            ThreatConnection,
            ActivityHistory,
            Foundation
        )

        val tacticalDestinations: List<NavDestination> = listOf(
            ActiveProtection,
            AdversarySimulation,
            CryptographicKeyLifecycle,
            DarkWebBreach,
            ExecutiveCompliance,
            FieldTabletConsole,
            GlobalMeshTopology,
            GlobalThreatIntel,
            EnclaveOnboarding,
            KillChainAttackGraph,
            NeuralBiometricAttestation,
            NexusAssistant,
            QuantumAiCore,
            QuantumKeyVault,
            QuantumScanQuarantine,
            ZeroTrustSettings,
            SocCommandCenterHud,
            ThreatForensicRemediation,
            PamIdentityGovernance
        )

        val fullCatalog: List<NavDestination> = (allDestinations + tacticalDestinations).distinct()

        fun fromRoute(route: String): NavDestination? {
            val trimmed = route.trim()
            if (trimmed.isEmpty()) return null
            return fullCatalog.firstOrNull { it.route.equals(trimmed, ignoreCase = true) }
        }
    }
}
