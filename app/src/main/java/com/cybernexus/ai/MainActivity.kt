package com.cybernexus.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.cybernexus.ai.data.model.SystemInfo
import com.cybernexus.ai.data.repository.SystemInfoRepositoryImpl
import com.cybernexus.ai.domain.usecase.GetSystemInfoUseCase
import com.cybernexus.ai.navigation.NavDestination
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.navigation.rememberNexusNavigator
import com.cybernexus.ai.ui.screens.ActivityHistoryScreen
import com.cybernexus.ai.ui.screens.AppSecurityScreen
import com.cybernexus.ai.ui.screens.DashboardScreen
import com.cybernexus.ai.ui.screens.FoundationScreen
import com.cybernexus.ai.ui.screens.LinkIntelligenceScreen
import com.cybernexus.ai.ui.screens.LoginScreen
import com.cybernexus.ai.ui.screens.MessageIntelligenceScreen
import com.cybernexus.ai.ui.screens.NexusAssistantScreen
import com.cybernexus.ai.ui.screens.OpportunityXRayScreen
import com.cybernexus.ai.ui.screens.PrivacyGuardianScreen
import com.cybernexus.ai.ui.screens.QrShieldScreen
import com.cybernexus.ai.ui.screens.RegisterScreen
import com.cybernexus.ai.ui.screens.SplashScreen
import com.cybernexus.ai.ui.screens.ThreatConnectionScreen
import com.cybernexus.ai.ui.theme.CybernexusTheme

/**
 * Application Entry Point for CYBERNEXUS AI.
 * Hosts Jetpack Compose navigation, backstack handling, and the complete Phase 2 UI/UX suite.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Authentic telemetry pipeline preserved from Phase 1
        val systemInfoRepository = SystemInfoRepositoryImpl()
        val getSystemInfoUseCase = GetSystemInfoUseCase(systemInfoRepository)
        val systemInfo = getSystemInfoUseCase()

        setContent {
            CybernexusTheme {
                NexusApp(systemInfo = systemInfo)
            }
        }
    }
}

/**
 * Root Composable orchestrating type-safe navigation across all 13 Phase 2 screens
 * and preserving Phase 1 diagnostics with full Android back navigation support.
 */
@Composable
fun NexusApp(
    systemInfo: SystemInfo,
    navigator: NexusNavigator = rememberNexusNavigator(initialDestination = NavDestination.Splash)
) {
    // Intercept hardware and gesture back navigation
    BackHandler(enabled = navigator.canGoBack) {
        navigator.popBackStack()
    }

    Crossfade(
        targetState = navigator.currentDestination,
        label = "screen_navigation_crossfade",
        modifier = Modifier.fillMaxSize()
    ) { destination ->
        when (destination) {
            NavDestination.Splash -> SplashScreen(navigator = navigator)
            NavDestination.Login -> LoginScreen(navigator = navigator)
            NavDestination.Register -> RegisterScreen(navigator = navigator)
            NavDestination.Dashboard -> DashboardScreen(navigator = navigator, systemInfo = systemInfo)
            NavDestination.LinkIntelligence -> LinkIntelligenceScreen(navigator = navigator)
            NavDestination.MessageIntelligence -> MessageIntelligenceScreen(navigator = navigator)
            NavDestination.QrShield -> QrShieldScreen(navigator = navigator)
            NavDestination.OpportunityXRay -> OpportunityXRayScreen(navigator = navigator)
            NavDestination.NexusAssistant -> NexusAssistantScreen(navigator = navigator)
            NavDestination.PrivacyGuardian -> PrivacyGuardianScreen(navigator = navigator)
            NavDestination.AppSecurity -> AppSecurityScreen(navigator = navigator)
            NavDestination.ThreatConnection -> ThreatConnectionScreen(navigator = navigator)
            NavDestination.ActivityHistory -> ActivityHistoryScreen(navigator = navigator)
            NavDestination.Foundation -> FoundationScreen(
                systemInfo = systemInfo,
                onBackClick = { navigator.popBackStack() }
            )
        }
    }
}
