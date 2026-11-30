package com.cybernexus.ai

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.cybernexus.ai.ui.components.GlassNavItem
import com.cybernexus.ai.ui.components.GlassNavigationBar
import com.cybernexus.ai.ui.components.cyberMicroGrid
import com.cybernexus.ai.ui.theme.BaseVoid
import com.cybernexus.ai.ui.theme.CyberGlassMotion
import com.cybernexus.ai.data.model.SystemInfo
import com.cybernexus.ai.data.repository.AuthRepositoryImpl
import com.cybernexus.ai.data.repository.SystemInfoRepositoryImpl
import com.cybernexus.ai.domain.usecase.GetCurrentUserUseCase
import com.cybernexus.ai.domain.usecase.GetSystemInfoUseCase
import com.cybernexus.ai.domain.usecase.SendPasswordResetUseCase
import com.cybernexus.ai.domain.usecase.SignInUseCase
import com.cybernexus.ai.domain.usecase.SignOutUseCase
import com.cybernexus.ai.domain.usecase.SignUpUseCase
import com.cybernexus.ai.navigation.NavDestination
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.navigation.rememberNexusNavigator
import com.cybernexus.ai.data.audit.repository.AuditVaultRepositoryImpl
import com.cybernexus.ai.domain.audit.repository.AuditVaultRepository
import com.cybernexus.ai.core.security.vault.VaultKeyManager
import com.cybernexus.ai.core.security.vault.AndroidVaultKeyManager
import com.cybernexus.ai.domain.privacy.repository.PrivacyGuardianRepository
import com.cybernexus.ai.data.privacy.repository.PrivacyGuardianRepositoryImpl
import com.cybernexus.ai.ui.screens.ActiveProtectionScreen
import com.cybernexus.ai.ui.screens.ActivityHistoryScreen
import com.cybernexus.ai.ui.screens.AdversarySimulationScreen
import com.cybernexus.ai.ui.screens.AppSecurityScreen
import com.cybernexus.ai.ui.screens.CryptographicKeyLifecycleScreen
import com.cybernexus.ai.ui.screens.DarkWebBreachScreen
import com.cybernexus.ai.ui.screens.DashboardScreen
import com.cybernexus.ai.ui.screens.EnclaveOnboardingScreen
import com.cybernexus.ai.ui.screens.ExecutiveComplianceScreen
import com.cybernexus.ai.ui.screens.FieldTabletConsoleScreen
import com.cybernexus.ai.ui.screens.FoundationScreen
import com.cybernexus.ai.ui.screens.GlobalMeshTopologyScreen
import com.cybernexus.ai.ui.screens.GlobalThreatIntelScreen
import com.cybernexus.ai.ui.screens.KillChainAttackGraphScreen
import com.cybernexus.ai.ui.screens.LinkIntelligenceScreen
import com.cybernexus.ai.ui.screens.LoginScreen
import com.cybernexus.ai.ui.screens.MessageIntelligenceScreen
import com.cybernexus.ai.ui.screens.NeuralBiometricAttestationScreen
import com.cybernexus.ai.ui.screens.NexusAssistantScreen
import com.cybernexus.ai.ui.screens.OpportunityXRayScreen
import com.cybernexus.ai.ui.screens.PamIdentityGovernanceScreen
import com.cybernexus.ai.ui.screens.PrivacyGuardianScreen
import com.cybernexus.ai.ui.screens.QrShieldScreen
import com.cybernexus.ai.ui.screens.QuantumAiCoreScreen
import com.cybernexus.ai.ui.screens.QuantumKeyVaultScreen
import com.cybernexus.ai.ui.screens.QuantumScanQuarantineScreen
import com.cybernexus.ai.ui.screens.RegisterScreen
import com.cybernexus.ai.ui.screens.SocCommandCenterHudScreen
import com.cybernexus.ai.ui.screens.SplashScreen
import com.cybernexus.ai.ui.screens.ThreatConnectionScreen
import com.cybernexus.ai.ui.screens.ThreatForensicRemediationScreen
import com.cybernexus.ai.ui.screens.ZeroTrustSettingsScreen
import com.cybernexus.ai.ui.theme.CybernexusTheme
import com.cybernexus.ai.ui.viewmodel.AuthViewModel
import com.cybernexus.ai.ui.viewmodel.LinkIntelligenceViewModel
import com.cybernexus.ai.ui.viewmodel.MessageIntelligenceViewModel
import com.cybernexus.ai.ui.viewmodel.OpportunityXRayViewModel
import com.cybernexus.ai.ui.viewmodel.QrShieldViewModel
import com.cybernexus.ai.ui.viewmodel.QuantumAiCoreViewModel

/**
 * Application Entry Point for CYBERNEXUS AI.
 * Hosts Jetpack Compose navigation, backstack handling, authenticated session routing,
 * Android Share Intent receivers, and the complete Hybrid AI security suite.
 */
class MainActivity : ComponentActivity() {

    private var pendingShareText: String? = null
    private var messageViewModelRef: MessageIntelligenceViewModel? = null
    private var navigatorRef: NexusNavigator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Capture incoming Share Intent if started via ACTION_SEND
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            pendingShareText = intent.getStringExtra(Intent.EXTRA_TEXT)
        }

        // Authentic telemetry pipeline preserved from Phase 1
        val systemInfoRepository = SystemInfoRepositoryImpl()
        val getSystemInfoUseCase = GetSystemInfoUseCase(systemInfoRepository)
        val systemInfo = getSystemInfoUseCase()

        // Authentic Firebase Auth & Profile pipeline
        val authRepository = AuthRepositoryImpl()
        val signInUseCase = SignInUseCase(authRepository)
        val signUpUseCase = SignUpUseCase(authRepository)
        val signOutUseCase = SignOutUseCase(authRepository)
        val sendPasswordResetUseCase = SendPasswordResetUseCase(authRepository)
        val getCurrentUserUseCase = GetCurrentUserUseCase(authRepository)

        val authViewModel = AuthViewModel(
            signInUseCase = signInUseCase,
            signUpUseCase = signUpUseCase,
            signOutUseCase = signOutUseCase,
            sendPasswordResetUseCase = sendPasswordResetUseCase,
            getCurrentUserUseCase = getCurrentUserUseCase
        )

        // Hybrid AI Pipeline Initialization
        val localProvider = com.cybernexus.ai.data.ai.local.LocalIntelligenceProviderImpl()
        val onDeviceDetector = com.cybernexus.ai.data.ai.ondevice.OnDeviceCapabilityDetector(applicationContext)
        val onDeviceProvider = com.cybernexus.ai.data.ai.ondevice.OnDeviceAiProviderImpl(onDeviceDetector)
        val cloudAiProvider = com.cybernexus.ai.data.ai.cloud.CloudAiProviderImpl()
        val aiOrchestrator = com.cybernexus.ai.data.ai.orchestrator.AiOrchestratorImpl(
            context = applicationContext,
            providers = mapOf(
                com.cybernexus.ai.domain.ai.model.ProviderType.LOCAL to localProvider,
                com.cybernexus.ai.domain.ai.model.ProviderType.ON_DEVICE to onDeviceProvider,
                com.cybernexus.ai.domain.ai.model.ProviderType.CLOUD to cloudAiProvider
            )
        )

        // Phase 4 Task 4: Link Intelligence Engine Initialization
        val linkRepository = com.cybernexus.ai.data.link.repository.LinkIntelligenceRepositoryImpl(
            orchestrator = aiOrchestrator
        )
        val analyzeLinkUseCase = com.cybernexus.ai.domain.link.usecase.AnalyzeLinkUseCase(linkRepository)
        val linkIntelligenceViewModel = LinkIntelligenceViewModel(analyzeLinkUseCase)

        // Phase 4 Task 5: Message Intelligence Engine Initialization
        val messageRepository = com.cybernexus.ai.data.message.repository.MessageIntelligenceRepositoryImpl(
            orchestrator = aiOrchestrator,
            linkRepository = linkRepository
        )
        val analyzeMessageUseCase = com.cybernexus.ai.domain.message.usecase.AnalyzeMessageUseCase(messageRepository)
        val messageIntelligenceViewModel = MessageIntelligenceViewModel(analyzeMessageUseCase)
        messageViewModelRef = messageIntelligenceViewModel

        // Phase 4 Task 6: QR Shield Engine Initialization
        val qrRepository = com.cybernexus.ai.data.qr.repository.QrShieldRepositoryImpl(
            orchestrator = aiOrchestrator,
            linkRepository = linkRepository
        )
        val analyzeQrPayloadUseCase = com.cybernexus.ai.domain.qr.usecase.AnalyzeQrPayloadUseCase(qrRepository)
        val qrShieldViewModel = QrShieldViewModel(analyzeQrPayloadUseCase)

        // Phase 4 Task 7: Opportunity X-Ray Engine Initialization
        val opportunityRepository = com.cybernexus.ai.data.opportunity.repository.OpportunityXRayRepositoryImpl(
            orchestrator = aiOrchestrator,
            linkRepository = linkRepository,
            qrRepository = qrRepository
        )
        val analyzeOpportunityUseCase = com.cybernexus.ai.domain.opportunity.usecase.AnalyzeOpportunityUseCase(opportunityRepository)
        val opportunityXRayViewModel = OpportunityXRayViewModel(analyzeOpportunityUseCase)

        // Phase 4 Task 8: Nexus AI Assistant Engine Initialization
        val speechClient = com.cybernexus.ai.data.assistant.speech.SystemSpeechClient(applicationContext)
        val speechService = com.cybernexus.ai.data.assistant.speech.AndroidSpeechRecognizerService(speechClient)
        val ttsClient = com.cybernexus.ai.data.assistant.tts.SystemTtsClient(applicationContext)
        val ttsService = com.cybernexus.ai.data.assistant.tts.AndroidTextToSpeechService(ttsClient)
        val assistantRepository = com.cybernexus.ai.data.assistant.repository.NexusAssistantRepositoryImpl(
            speechService = speechService,
            ttsService = ttsService
        )
        val processVoiceCommandUseCase = com.cybernexus.ai.domain.assistant.usecase.ProcessVoiceCommandUseCase(
            orchestrator = aiOrchestrator,
            linkUseCase = analyzeLinkUseCase,
            messageUseCase = analyzeMessageUseCase,
            qrUseCase = analyzeQrPayloadUseCase,
            opportunityUseCase = analyzeOpportunityUseCase
        )
        val nexusAssistantViewModel = com.cybernexus.ai.ui.viewmodel.NexusAssistantViewModel(
            repository = assistantRepository,
            processVoiceCommandUseCase = processVoiceCommandUseCase
        )

        // Phase 4 Feature Integration: Audit Vault, Key Manager, Privacy Guardian & AI Core ViewModels
        val auditVaultRepository = AuditVaultRepositoryImpl(applicationContext)
        val vaultKeyManager = AndroidVaultKeyManager(applicationContext)
        val privacyGuardianRepository = PrivacyGuardianRepositoryImpl(applicationContext)
        val quantumAiCoreViewModel = QuantumAiCoreViewModel(orchestrator = aiOrchestrator)

        setContent {
            CybernexusTheme {
                NexusApp(
                    systemInfo = systemInfo,
                    authViewModel = authViewModel,
                    linkIntelligenceViewModel = linkIntelligenceViewModel,
                    messageIntelligenceViewModel = messageIntelligenceViewModel,
                    qrShieldViewModel = qrShieldViewModel,
                    opportunityXRayViewModel = opportunityXRayViewModel,
                    nexusAssistantViewModel = nexusAssistantViewModel,
                    quantumAiCoreViewModel = quantumAiCoreViewModel,
                    auditVaultRepository = auditVaultRepository,
                    vaultKeyManager = vaultKeyManager,
                    privacyGuardianRepository = privacyGuardianRepository,
                    pendingShareText = pendingShareText,
                    onNavigatorReady = { navigatorRef = it }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (!sharedText.isNullOrBlank()) {
                messageViewModelRef?.setMessage(sharedText)
                navigatorRef?.navigate(NavDestination.MessageIntelligence)
            }
        }
    }
}

/**
 * Root Composable orchestrating type-safe navigation across all screens,
 * enforcing authenticated session guards, and preserving Phase 1 diagnostics.
 */
@Composable
fun NexusApp(
    systemInfo: SystemInfo,
    authViewModel: AuthViewModel,
    linkIntelligenceViewModel: LinkIntelligenceViewModel? = null,
    messageIntelligenceViewModel: MessageIntelligenceViewModel? = null,
    qrShieldViewModel: QrShieldViewModel? = null,
    opportunityXRayViewModel: OpportunityXRayViewModel? = null,
    nexusAssistantViewModel: com.cybernexus.ai.ui.viewmodel.NexusAssistantViewModel? = null,
    quantumAiCoreViewModel: QuantumAiCoreViewModel? = null,
    auditVaultRepository: AuditVaultRepository? = null,
    vaultKeyManager: VaultKeyManager? = null,
    privacyGuardianRepository: PrivacyGuardianRepository? = null,
    pendingShareText: String? = null,
    onNavigatorReady: ((NexusNavigator) -> Unit)? = null,
    navigator: NexusNavigator = rememberNexusNavigator(
        initialDestination = if (pendingShareText != null && (authViewModel.isAuthenticated || authViewModel.isGuestMode)) {
            NavDestination.MessageIntelligence
        } else if (authViewModel.isAuthenticated || authViewModel.isGuestMode) {
            NavDestination.Dashboard
        } else {
            NavDestination.Splash
        }
    )
) {
    LaunchedEffect(navigator) {
        onNavigatorReady?.invoke(navigator)
    }

    LaunchedEffect(pendingShareText) {
        if (!pendingShareText.isNullOrBlank()) {
            messageIntelligenceViewModel?.setMessage(pendingShareText)
            if (authViewModel.isAuthenticated || authViewModel.isGuestMode) {
                navigator.navigate(NavDestination.MessageIntelligence)
            }
        }
    }

    // Intercept hardware and gesture back navigation
    BackHandler(enabled = navigator.canGoBack) {
        navigator.popBackStack()
    }

    val coreHubNavItems = remember {
        CoreHubNavDestinations.map { dest ->
            val shortLabel = when (dest) {
                NavDestination.Dashboard -> "Command"
                NavDestination.LinkIntelligence -> "Links"
                NavDestination.QrShield -> "QR Shield"
                NavDestination.PrivacyGuardian -> "Privacy"
                else -> dest.title
            }
            GlassNavItem(
                route = dest.route,
                label = shortLabel,
                contentDescription = dest.title,
                icon = { _ ->
                    CoreHubNavGlyph(destination = dest)
                }
            )
        }
    }

    val showBottomNav = shouldShowGlassNavigationBar(
        destination = navigator.currentDestination,
        isAuthenticated = authViewModel.isAuthenticated,
        isGuestMode = authViewModel.isGuestMode
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 16.dp, backgroundColor = BaseVoid)
    ) {
        Crossfade(
            targetState = navigator.currentDestination,
            label = "screen_navigation_crossfade",
            modifier = Modifier.fillMaxSize()
        ) { destination ->
            // Protect authenticated screens: redirect unauthenticated sessions (excluding guest demo) to Login
            if (!authViewModel.isAuthenticated && !authViewModel.isGuestMode && isProtectedRoute(destination)) {
                LoginScreen(navigator = navigator, authViewModel = authViewModel)
            } else {
                when (destination) {
                    NavDestination.Splash -> SplashScreen(navigator = navigator)
                    NavDestination.Login -> LoginScreen(navigator = navigator, authViewModel = authViewModel)
                    NavDestination.Register -> RegisterScreen(navigator = navigator, authViewModel = authViewModel)
                    NavDestination.Dashboard -> DashboardScreen(
                        navigator = navigator,
                        systemInfo = systemInfo,
                        userProfile = if (authViewModel.isGuestMode) authViewModel.guestProfile else authViewModel.currentProfile,
                        isDemoMode = authViewModel.isGuestMode,
                        onSignOut = {
                            authViewModel.logout {
                                navigator.navigateAndClear(NavDestination.Login)
                            }
                        },
                        onExitDemo = {
                            authViewModel.exitGuestMode {
                                navigator.navigateAndClear(NavDestination.Login)
                            }
                        }
                    )
                    NavDestination.LinkIntelligence -> LinkIntelligenceScreen(
                        navigator = navigator,
                        viewModel = linkIntelligenceViewModel
                    )
                    NavDestination.MessageIntelligence -> MessageIntelligenceScreen(
                        navigator = navigator,
                        viewModel = messageIntelligenceViewModel
                    )
                    NavDestination.QrShield -> QrShieldScreen(
                        navigator = navigator,
                        viewModel = qrShieldViewModel
                    )
                    NavDestination.OpportunityXRay -> OpportunityXRayScreen(
                        navigator = navigator,
                        viewModel = opportunityXRayViewModel
                    )
                    NavDestination.NexusAssistant -> NexusAssistantScreen(
                        navigator = navigator,
                        viewModel = nexusAssistantViewModel
                    )
                    NavDestination.PrivacyGuardian -> PrivacyGuardianScreen(
                        navigator = navigator,
                        repository = privacyGuardianRepository
                    )
                    NavDestination.AppSecurity -> AppSecurityScreen(navigator = navigator)
                    NavDestination.ThreatConnection -> ThreatConnectionScreen(navigator = navigator)
                    NavDestination.ActivityHistory -> ActivityHistoryScreen(navigator = navigator)
                    NavDestination.Foundation -> FoundationScreen(
                        systemInfo = systemInfo,
                        onBackClick = { navigator.popBackStack() }
                    )
                    // Phase 2 Wave 1 Tactical Core Screens Wired to Native Compose
                    NavDestination.ActiveProtection -> ActiveProtectionScreen(
                        navigator = navigator,
                        systemInfo = systemInfo
                    )
                    NavDestination.GlobalThreatIntel -> GlobalThreatIntelScreen(navigator = navigator)
                    NavDestination.SocCommandCenterHud -> SocCommandCenterHudScreen(
                        navigator = navigator,
                        systemInfo = systemInfo
                    )
                    NavDestination.QuantumKeyVault -> QuantumKeyVaultScreen(
                        navigator = navigator,
                        vaultKeyManager = vaultKeyManager,
                        auditVaultRepository = auditVaultRepository
                    )
                    // Phase 3 Wave 2 Tactical Screens Wired to Native Compose
                    NavDestination.QuantumAiCore -> QuantumAiCoreScreen(navigator = navigator, viewModel = quantumAiCoreViewModel)
                    NavDestination.KillChainAttackGraph -> KillChainAttackGraphScreen(navigator = navigator)
                    NavDestination.DarkWebBreach -> DarkWebBreachScreen(navigator = navigator)
                    NavDestination.AdversarySimulation -> AdversarySimulationScreen(navigator = navigator)
                    NavDestination.ZeroTrustSettings -> ZeroTrustSettingsScreen(
                        navigator = navigator,
                        repository = privacyGuardianRepository
                    )
                    NavDestination.CryptographicKeyLifecycle -> CryptographicKeyLifecycleScreen(
                        navigator = navigator,
                        vaultKeyManager = vaultKeyManager,
                        auditVaultRepository = auditVaultRepository
                    )
                    NavDestination.QuantumScanQuarantine -> QuantumScanQuarantineScreen(navigator = navigator)
                    // Phase 4 Tactical Screens Wired to Native Compose
                    NavDestination.ExecutiveCompliance -> ExecutiveComplianceScreen(navigator = navigator, auditVaultRepository = auditVaultRepository)
                    NavDestination.FieldTabletConsole -> FieldTabletConsoleScreen(navigator = navigator, auditVaultRepository = auditVaultRepository)
                    NavDestination.GlobalMeshTopology -> GlobalMeshTopologyScreen(navigator = navigator, auditVaultRepository = auditVaultRepository)
                    NavDestination.EnclaveOnboarding -> EnclaveOnboardingScreen(navigator = navigator, auditVaultRepository = auditVaultRepository)
                    NavDestination.NeuralBiometricAttestation -> NeuralBiometricAttestationScreen(navigator = navigator, auditVaultRepository = auditVaultRepository)
                    NavDestination.ThreatForensicRemediation -> ThreatForensicRemediationScreen(navigator = navigator, auditVaultRepository = auditVaultRepository)
                    NavDestination.PamIdentityGovernance -> PamIdentityGovernanceScreen(navigator = navigator, auditVaultRepository = auditVaultRepository)
                }
            }
        }

        AnimatedVisibility(
            visible = showBottomNav,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn(tween(CyberGlassMotion.STANDARD_DURATION_MS)) +
                slideInVertically(tween(CyberGlassMotion.STANDARD_DURATION_MS)) { it / 2 },
            exit = fadeOut(tween(CyberGlassMotion.FAST_DURATION_MS)) +
                slideOutVertically(tween(CyberGlassMotion.FAST_DURATION_MS)) { it / 2 }
        ) {
            GlassNavigationBar(
                items = coreHubNavItems,
                selectedRoute = navigator.currentDestination.route,
                onItemSelected = { item ->
                    val target = NavDestination.fromRoute(item.route) ?: return@GlassNavigationBar
                    if (target == NavDestination.Dashboard) {
                        navigator.navigateUpTo(NavDestination.Dashboard)
                    } else {
                        navigator.navigate(target)
                    }
                }
            )
        }
    }
}

@Composable
private fun CoreHubNavGlyph(destination: NavDestination) {
    val tint = LocalContentColor.current
    Canvas(modifier = Modifier.size(18.dp)) {
        val stroke = Stroke(
            width = 1.75.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        when (destination) {
            NavDestination.Dashboard -> {
                val cell = size.width * 0.34f
                val gap = size.width * 0.32f
                val r = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
                drawRoundRect(color = tint, topLeft = Offset(size.width * 0.10f, size.height * 0.10f), size = Size(cell, cell), cornerRadius = r, style = stroke)
                drawRoundRect(color = tint, topLeft = Offset(size.width * 0.10f + gap + cell * 0.25f, size.height * 0.10f), size = Size(cell, cell), cornerRadius = r, style = stroke)
                drawRoundRect(color = tint, topLeft = Offset(size.width * 0.10f, size.height * 0.10f + gap + cell * 0.25f), size = Size(cell, cell), cornerRadius = r, style = stroke)
                drawRoundRect(color = tint, topLeft = Offset(size.width * 0.10f + gap + cell * 0.25f, size.height * 0.10f + gap + cell * 0.25f), size = Size(cell, cell), cornerRadius = r, style = stroke)
            }
            NavDestination.LinkIntelligence -> {
                drawArc(
                    color = tint,
                    startAngle = 120f,
                    sweepAngle = 210f,
                    useCenter = false,
                    topLeft = Offset(size.width * 0.10f, size.height * 0.28f),
                    size = Size(size.width * 0.48f, size.height * 0.44f),
                    style = stroke
                )
                drawArc(
                    color = tint,
                    startAngle = -60f,
                    sweepAngle = 210f,
                    useCenter = false,
                    topLeft = Offset(size.width * 0.42f, size.height * 0.28f),
                    size = Size(size.width * 0.48f, size.height * 0.44f),
                    style = stroke
                )
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.36f, size.height * 0.50f),
                    end = Offset(size.width * 0.64f, size.height * 0.50f),
                    strokeWidth = 1.75.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            NavDestination.QrShield -> {
                val seg = size.width * 0.24f
                // Top-left bracket
                drawLine(tint, Offset(size.width * 0.14f, size.height * 0.14f), Offset(size.width * 0.14f + seg, size.height * 0.14f), strokeWidth = 1.75.dp.toPx(), cap = StrokeCap.Round)
                drawLine(tint, Offset(size.width * 0.14f, size.height * 0.14f), Offset(size.width * 0.14f, size.height * 0.14f + seg), strokeWidth = 1.75.dp.toPx(), cap = StrokeCap.Round)
                // Top-right bracket
                drawLine(tint, Offset(size.width * 0.86f - seg, size.height * 0.14f), Offset(size.width * 0.86f, size.height * 0.14f), strokeWidth = 1.75.dp.toPx(), cap = StrokeCap.Round)
                drawLine(tint, Offset(size.width * 0.86f, size.height * 0.14f), Offset(size.width * 0.86f, size.height * 0.14f + seg), strokeWidth = 1.75.dp.toPx(), cap = StrokeCap.Round)
                // Bottom-left bracket
                drawLine(tint, Offset(size.width * 0.14f, size.height * 0.86f), Offset(size.width * 0.14f + seg, size.height * 0.86f), strokeWidth = 1.75.dp.toPx(), cap = StrokeCap.Round)
                drawLine(tint, Offset(size.width * 0.14f, size.height * 0.86f - seg), Offset(size.width * 0.14f, size.height * 0.86f), strokeWidth = 1.75.dp.toPx(), cap = StrokeCap.Round)
                // Bottom-right bracket
                drawLine(tint, Offset(size.width * 0.86f - seg, size.height * 0.86f), Offset(size.width * 0.86f, size.height * 0.86f), strokeWidth = 1.75.dp.toPx(), cap = StrokeCap.Round)
                drawLine(tint, Offset(size.width * 0.86f, size.height * 0.86f - seg), Offset(size.width * 0.86f, size.height * 0.86f), strokeWidth = 1.75.dp.toPx(), cap = StrokeCap.Round)
                // Center scan dot
                drawCircle(color = tint, radius = 2.dp.toPx(), center = center)
            }
            else -> {
                // Shield glyph for PrivacyGuardian
                val path = Path().apply {
                    moveTo(size.width * 0.50f, size.height * 0.12f)
                    lineTo(size.width * 0.84f, size.height * 0.25f)
                    lineTo(size.width * 0.84f, size.height * 0.54f)
                    cubicTo(
                        size.width * 0.84f, size.height * 0.74f,
                        size.width * 0.66f, size.height * 0.85f,
                        size.width * 0.50f, size.height * 0.90f
                    )
                    cubicTo(
                        size.width * 0.34f, size.height * 0.85f,
                        size.width * 0.16f, size.height * 0.74f,
                        size.width * 0.16f, size.height * 0.54f
                    )
                    lineTo(size.width * 0.16f, size.height * 0.25f)
                    close()
                }
                drawPath(path = path, color = tint, style = stroke)
            }
        }
    }
}

internal val CoreHubNavDestinations: List<NavDestination> = listOf(
    NavDestination.Dashboard,
    NavDestination.LinkIntelligence,
    NavDestination.QrShield,
    NavDestination.PrivacyGuardian
)

internal fun shouldShowGlassNavigationBar(
    destination: NavDestination,
    isAuthenticated: Boolean,
    isGuestMode: Boolean
): Boolean {
    if (!isAuthenticated && !isGuestMode) return false
    if (!isProtectedRoute(destination)) return false
    return destination in CoreHubNavDestinations
}

internal fun isProtectedRoute(destination: NavDestination): Boolean {
    return when (destination) {
        NavDestination.Splash,
        NavDestination.Login,
        NavDestination.Register,
        NavDestination.Foundation -> false
        else -> true
    }
}
