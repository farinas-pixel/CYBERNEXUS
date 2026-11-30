package com.cybernexus.ai.ui.screens

import com.cybernexus.ai.CoreHubNavDestinations
import com.cybernexus.ai.isProtectedRoute
import com.cybernexus.ai.navigation.NavDestination
import com.cybernexus.ai.shouldShowGlassNavigationBar
import com.cybernexus.ai.ui.components.GlassNavItem
import com.cybernexus.ai.ui.components.resolveGlassNavSelectedIndex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class M2ShellAndEntryScreensContractTest {

    private fun resolveAppSourceRoot(): File {
        val candidates = listOf(
            File("src/main/java/com/cybernexus/ai"),
            File("app/src/main/java/com/cybernexus/ai")
        )
        return candidates.firstOrNull { it.exists() && it.isDirectory }
            ?: error("Could not locate app source directory from user.dir=${System.getProperty("user.dir")}")
    }

    private fun readAppFile(relativePath: String): String {
        val file = File(resolveAppSourceRoot(), relativePath)
        assertTrue("Expected source file $relativePath at ${file.absolutePath}", file.exists())
        return file.readText()
    }

    // =========================================================================
    // 1. Route Protection, CoreHubNavDestinations & GlassNavigationBar Guard
    // =========================================================================

    @Test
    fun test_isProtectedRoute_exact4OpenAnd28ProtectedAcrossFullCatalog() {
        val catalog = NavDestination.fullCatalog
        assertEquals("Expected 32 total destinations in fullCatalog", 32, catalog.size)

        val openRoutes = catalog.filter { !isProtectedRoute(it) }.toSet()
        val protectedRoutes = catalog.filter { isProtectedRoute(it) }.toSet()

        assertEquals(
            setOf(
                NavDestination.Splash,
                NavDestination.Login,
                NavDestination.Register,
                NavDestination.Foundation
            ),
            openRoutes
        )
        assertEquals(28, protectedRoutes.size)
    }

    @Test
    fun test_coreHubNavDestinations_and_resolveGlassNavSelectedIndex() {
        assertEquals(
            listOf(
                NavDestination.Dashboard,
                NavDestination.LinkIntelligence,
                NavDestination.QrShield,
                NavDestination.PrivacyGuardian
            ),
            CoreHubNavDestinations
        )

        CoreHubNavDestinations.forEach { dest ->
            assertTrue("Core hub ${dest.route} must be a protected route", isProtectedRoute(dest))
            assertNotNull("Core hub ${dest.route} must round-trip via fromRoute", NavDestination.fromRoute(dest.route))
        }

        val items = CoreHubNavDestinations.map { GlassNavItem(route = it.route, label = it.title, icon = {}) }
        CoreHubNavDestinations.forEachIndexed { index, dest ->
            assertEquals(index, resolveGlassNavSelectedIndex(items, dest.route))
        }
        assertEquals(0, resolveGlassNavSelectedIndex(items, NavDestination.ActiveProtection.route))
    }

    @Test
    fun test_shouldShowGlassNavigationBar_enforcesAuthOpenHubAndVoiceDockExclusions() {
        // Unauthenticated and not guest: NEVER show on any destination
        NavDestination.fullCatalog.forEach { dest ->
            assertFalse(
                "Nav bar must stay hidden when unauthenticated on ${dest.route}",
                shouldShowGlassNavigationBar(dest, isAuthenticated = false, isGuestMode = false)
            )
        }

        // Open routes (Splash, Login, Register, Foundation): NEVER show even if authenticated or guest
        listOf(
            NavDestination.Splash,
            NavDestination.Login,
            NavDestination.Register,
            NavDestination.Foundation
        ).forEach { openDest ->
            assertFalse(
                "Nav bar must stay hidden on open route ${openDest.route} when authenticated",
                shouldShowGlassNavigationBar(openDest, isAuthenticated = true, isGuestMode = false)
            )
            assertFalse(
                "Nav bar must stay hidden on open route ${openDest.route} in guest mode",
                shouldShowGlassNavigationBar(openDest, isAuthenticated = false, isGuestMode = true)
            )
        }

        // Core hub destinations: MUST show for authenticated and guest sessions
        CoreHubNavDestinations.forEach { hubDest ->
            assertTrue(
                "Nav bar must show on core hub ${hubDest.route} when authenticated",
                shouldShowGlassNavigationBar(hubDest, isAuthenticated = true, isGuestMode = false)
            )
            assertTrue(
                "Nav bar must show on core hub ${hubDest.route} in guest mode",
                shouldShowGlassNavigationBar(hubDest, isAuthenticated = false, isGuestMode = true)
            )
        }

        // NexusAssistant (has its own bottom voice thumb-dock) and tactical consoles: MUST stay hidden
        val nonHubProtected = NavDestination.fullCatalog.filter {
            isProtectedRoute(it) && it !in CoreHubNavDestinations
        }
        assertEquals(24, nonHubProtected.size)
        nonHubProtected.forEach { dest ->
            assertFalse(
                "Nav bar must stay hidden on ${dest.route} to avoid overlapping voice dock or tactical HUDs",
                shouldShowGlassNavigationBar(dest, isAuthenticated = true, isGuestMode = false)
            )
            assertFalse(
                "Nav bar must stay hidden on ${dest.route} in guest mode",
                shouldShowGlassNavSelectedOrHidden(dest)
            )
        }
    }

    private fun shouldShowGlassNavSelectedOrHidden(dest: NavDestination): Boolean {
        return shouldShowGlassNavigationBar(dest, isAuthenticated = false, isGuestMode = true)
    }

    // =========================================================================
    // 2. Source-Contract Guard: Zero Forbidden APIs Across All 6 M2 Files
    // =========================================================================

    @Test
    fun test_m2Files_containZeroForbiddenApis() {
        val m2Files = listOf(
            "MainActivity.kt",
            "ui/screens/SplashScreen.kt",
            "ui/screens/LoginScreen.kt",
            "ui/screens/RegisterScreen.kt",
            "ui/screens/FoundationScreen.kt",
            "ui/screens/DashboardScreen.kt"
        )

        val forbiddenPatterns = listOf(
            "Modifier\\.blur\\(" to "Modifier.blur(",
            "\\.blur\\(" to ".blur(",
            "\\bRenderEffect\\b" to "RenderEffect",
            "\\bSwitch\\s*\\(" to "raw Material3 Switch(",
            "\\bAlertDialog\\s*\\(" to "raw AlertDialog(",
            "\\bSurface\\s*\\(" to "raw Material3 Surface(",
            "\\bCard\\s*\\(" to "raw Material3 Card(",
            "\\bCircularProgressIndicator\\s*\\(" to "raw CircularProgressIndicator("
        ).map { (pattern, label) -> Regex(pattern) to label }

        m2Files.forEach { path ->
            val content = readAppFile(path)
            forbiddenPatterns.forEach { (regex, label) ->
                assertFalse(
                    "$path must not use forbidden API $label",
                    regex.containsMatchIn(content)
                )
            }
        }
    }

    // =========================================================================
    // 3. Per-Screen M2 Glassmorphism & Feature Preservation Contracts
    // =========================================================================

    @Test
    fun test_mainActivity_integratesGlassNavigationBarAndPreservesRoutes() {
        val source = readAppFile("MainActivity.kt")

        assertTrue(source.contains("GlassNavigationBar("))
        assertTrue(source.contains("CoreHubNavDestinations"))
        assertTrue(source.contains("shouldShowGlassNavigationBar("))
        assertTrue(source.contains("navigator.navigateUpTo(NavDestination.Dashboard)"))
        assertTrue(source.contains("BackHandler(enabled = navigator.canGoBack)"))
        assertTrue(source.contains("Intent.ACTION_SEND"))
        assertTrue(source.contains("pendingShareText"))
        assertTrue(source.contains("onNewIntent"))
        assertTrue(source.contains("internal fun isProtectedRoute("))

        // Every NavDestination branch remains wired in MainActivity.kt
        val expectedBranchNames = listOf(
            "Splash", "Login", "Register", "Dashboard",
            "LinkIntelligence", "MessageIntelligence", "QrShield", "OpportunityXRay",
            "NexusAssistant", "PrivacyGuardian", "AppSecurity", "ThreatConnection",
            "ActivityHistory", "Foundation",
            "ActiveProtection", "GlobalThreatIntel", "SocCommandCenterHud", "QuantumKeyVault",
            "QuantumAiCore", "KillChainAttackGraph", "DarkWebBreach", "AdversarySimulation",
            "ZeroTrustSettings", "CryptographicKeyLifecycle", "QuantumScanQuarantine",
            "ExecutiveCompliance", "FieldTabletConsole", "GlobalMeshTopology",
            "EnclaveOnboarding", "NeuralBiometricAttestation", "ThreatForensicRemediation",
            "PamIdentityGovernance"
        )
        expectedBranchNames.forEach { name ->
            assertTrue(
                "MainActivity.kt must preserve route branch NavDestination.$name",
                source.contains("NavDestination.$name ->")
            )
        }
    }

    @Test
    fun test_splashScreen_usesGlassComponentsAndPreservesEntryNavigation() {
        val source = readAppFile("ui/screens/SplashScreen.kt")

        assertTrue(source.contains("fun SplashScreen("))
        assertTrue(source.contains("CyberGlass"))
        assertTrue(source.contains("CyberGlassMotion.AMBIENT_PULSE_MS"))
        assertTrue(source.contains("GlassCard("))
        assertTrue(source.contains("GlassPanel("))
        assertTrue(source.contains("GlassChip("))
        assertTrue(source.contains("GlassButton("))
        assertTrue(source.contains("showLaserSweep = true"))
        assertTrue(source.contains("R.drawable.cinematic_3d_shield"))
        assertTrue(source.contains("NavDestination.Dashboard"))
        assertTrue(source.contains("NavDestination.Login"))
        assertTrue(source.contains("NavDestination.Register"))
        assertTrue(source.contains("NavDestination.Foundation"))
    }

    @Test
    fun test_loginScreen_usesGlassDialogAndRemovesDecorativeRememberToken() {
        val source = readAppFile("ui/screens/LoginScreen.kt")

        assertTrue(source.contains("fun LoginScreen("))
        assertTrue(source.contains("GlassTopBar("))
        assertTrue(source.contains("GlassCard("))
        assertTrue(source.contains("GlassPanel("))
        assertTrue(source.contains("GlassInputField("))
        assertTrue(source.contains("GlassButton("))
        assertTrue(source.contains("GlassDialog("))
        assertTrue(source.contains("GlassChip("))
        assertTrue(source.contains("GlassLoadingState("))
        assertTrue(source.contains("GlassErrorState("))
        assertTrue(source.contains("authViewModel.login("))
        assertTrue(source.contains("authViewModel.enterGuestMode"))
        assertTrue(source.contains("authViewModel.sendPasswordReset("))
        assertTrue(source.contains("NavDestination.Register"))
        assertFalse(
            "LoginScreen.kt must remove decorative rememberToken toggle state",
            source.contains("rememberToken")
        )
    }

    @Test
    fun test_registerScreen_usesGlassComponentsAndPreservesInputsTiersAndAuth() {
        val source = readAppFile("ui/screens/RegisterScreen.kt")

        assertTrue(source.contains("fun RegisterScreen("))
        assertTrue(source.contains("GlassTopBar("))
        assertTrue(source.contains("GlassCard("))
        assertTrue(source.contains("GlassPanel("))
        assertTrue(source.contains("GlassInputField("))
        assertTrue(source.contains("GlassButton("))
        assertTrue(source.contains("GlassChip("))
        assertTrue(source.contains("GlassLoadingState("))
        assertTrue(source.contains("GlassErrorState("))
        assertTrue(source.contains("Personal Shield"))
        assertTrue(source.contains("Opportunity X-Ray"))
        assertTrue(source.contains("Enterprise Nexus"))
        assertTrue(source.contains("authViewModel.register("))
        assertTrue(source.contains("authViewModel.isGuestMode"))
        assertTrue(source.contains("users/{uid}"))
    }

    @Test
    fun test_foundationScreen_preservesSystemInfoAndCompletesGlassUplift() {
        val source = readAppFile("ui/screens/FoundationScreen.kt")

        assertTrue(source.contains("fun FoundationScreen("))
        assertTrue(source.contains("GlassTopBar("))
        assertTrue(source.contains("GlassCard("))
        assertTrue(source.contains("GlassPanel("))
        assertTrue(source.contains("GlassButton("))
        assertTrue(source.contains("GlassChip("))
        assertTrue(source.contains("GlassProgressIndicator("))
        assertTrue(source.contains("GlassProgressStyle.Segmented"))
        assertTrue(source.contains("CyberGlass"))
        assertTrue(source.contains("StatusBadge("))
        assertTrue(source.contains("InfoRow("))
        assertTrue(source.contains("ArchitectureCard("))
        assertTrue(source.contains("systemInfo.manufacturer"))
        assertTrue(source.contains("systemInfo.model"))
        assertTrue(source.contains("systemInfo.codeName"))
        assertTrue(source.contains("systemInfo.apiLevel"))
        assertTrue(source.contains("systemInfo.supportedAbis"))
        assertTrue(source.contains("systemInfo.isMinSdkCompliant"))
    }

    @Test
    fun test_dashboardScreen_usesGlassComponentsHasBottomClearanceAndPreserves28PlusRoutes() {
        val source = readAppFile("ui/screens/DashboardScreen.kt")

        assertTrue(source.contains("fun DashboardScreen("))
        assertTrue(source.contains("GlassTopBar("))
        assertTrue(source.contains("GlassIconButton("))
        assertTrue(source.contains("GlassCard("))
        assertTrue(source.contains("GlassPanel("))
        assertTrue(source.contains("GlassChip("))
        assertTrue(source.contains("CyberFeatureCard("))
        assertTrue(source.contains("GlassNavBarHeight + GlassNavBarBottomMargin"))
        assertTrue(source.contains("R.drawable.cinematic_3d_earth"))
        assertTrue(source.contains("onExitDemo ?: onSignOut"))

        // Preserve all 28+ module destinations reachable from DashboardScreen
        val expectedModuleTargets = listOf(
            "ActiveProtection", "GlobalThreatIntel", "SocCommandCenterHud", "QuantumKeyVault",
            "QuantumAiCore", "KillChainAttackGraph", "DarkWebBreach", "AdversarySimulation",
            "ZeroTrustSettings", "CryptographicKeyLifecycle", "QuantumScanQuarantine", "NexusAssistant",
            "ExecutiveCompliance", "FieldTabletConsole", "GlobalMeshTopology",
            "EnclaveOnboarding", "NeuralBiometricAttestation", "ThreatForensicRemediation",
            "PamIdentityGovernance",
            "LinkIntelligence", "MessageIntelligence", "QrShield", "OpportunityXRay",
            "PrivacyGuardian", "AppSecurity", "ThreatConnection", "ActivityHistory",
            "Foundation"
        )
        expectedModuleTargets.forEach { target ->
            assertTrue(
                "DashboardScreen.kt must preserve navigation target NavDestination.$target",
                source.contains("NavDestination.$target")
            )
        }
    }
}
