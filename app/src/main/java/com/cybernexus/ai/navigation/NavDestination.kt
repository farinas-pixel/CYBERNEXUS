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
    }
}
