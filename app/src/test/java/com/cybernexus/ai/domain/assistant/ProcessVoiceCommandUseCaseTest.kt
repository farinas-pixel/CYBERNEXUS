package com.cybernexus.ai.domain.assistant

import com.cybernexus.ai.core.security.SensitiveDataSanitizerImpl
import com.cybernexus.ai.data.ai.local.LocalIntelligenceProviderImpl
import com.cybernexus.ai.data.ai.orchestrator.AiOrchestratorImpl
import com.cybernexus.ai.domain.ai.model.AiRequest
import com.cybernexus.ai.domain.ai.model.AiResponse
import com.cybernexus.ai.domain.ai.model.AiResponseStatus
import com.cybernexus.ai.domain.ai.model.AiTaskCategory
import com.cybernexus.ai.domain.ai.model.PrivacyClassification
import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.ai.model.ProviderCapabilities
import com.cybernexus.ai.domain.ai.model.ProviderStatus
import com.cybernexus.ai.domain.ai.model.ProviderType
import com.cybernexus.ai.domain.ai.orchestrator.AiOrchestrator
import com.cybernexus.ai.domain.ai.provider.AiProvider
import com.cybernexus.ai.domain.assistant.model.AssistantResult
import com.cybernexus.ai.domain.assistant.model.AssistantSpeechError
import com.cybernexus.ai.domain.assistant.model.AssistantVoiceIntent
import com.cybernexus.ai.domain.assistant.usecase.ProcessVoiceCommandUseCase
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult
import com.cybernexus.ai.domain.link.model.LinkRiskAssessment
import com.cybernexus.ai.domain.link.model.LinkRiskLevel
import com.cybernexus.ai.domain.link.model.NormalizedUrl
import com.cybernexus.ai.domain.link.repository.LinkIntelligenceRepository
import com.cybernexus.ai.domain.link.usecase.AnalyzeLinkUseCase
import com.cybernexus.ai.domain.message.model.MessageAnalysisResult
import com.cybernexus.ai.domain.message.model.MessageRiskAssessment
import com.cybernexus.ai.domain.message.model.MessageRiskLevel
import com.cybernexus.ai.domain.message.repository.MessageIntelligenceRepository
import com.cybernexus.ai.domain.message.usecase.AnalyzeMessageUseCase
import com.cybernexus.ai.domain.opportunity.model.OpportunityAnalysisResult
import com.cybernexus.ai.domain.opportunity.model.OpportunityFraudCategory
import com.cybernexus.ai.domain.opportunity.model.OpportunityRiskAssessment
import com.cybernexus.ai.domain.opportunity.model.OpportunityRiskLevel
import com.cybernexus.ai.domain.opportunity.repository.OpportunityXRayRepository
import com.cybernexus.ai.domain.opportunity.usecase.AnalyzeOpportunityUseCase
import com.cybernexus.ai.domain.message.model.DetectedLanguage
import com.cybernexus.ai.domain.message.model.MessageThreatCategory
import com.cybernexus.ai.domain.opportunity.model.ExtractedOpportunityData
import com.cybernexus.ai.domain.qr.model.ParsedQrPayload
import com.cybernexus.ai.domain.qr.model.QrAnalysisResult
import com.cybernexus.ai.domain.qr.model.QrPayloadType
import com.cybernexus.ai.domain.qr.model.QrRiskAssessment
import com.cybernexus.ai.domain.qr.model.QrRiskLevel
import com.cybernexus.ai.domain.qr.repository.QrShieldRepository
import com.cybernexus.ai.domain.qr.usecase.AnalyzeQrPayloadUseCase
import com.cybernexus.ai.navigation.NavDestination
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ProcessVoiceCommandUseCaseTest {

    private class FakeOrchestrator : AiOrchestrator {
        var lastRequest: AiRequest? = null
        var shouldThrow = false

        override fun getProvider(type: ProviderType): AiProvider? = null
        override fun getAllProviders(): List<AiProvider> = emptyList()
        override suspend fun checkProviderStatuses() = emptyMap<ProviderType, com.cybernexus.ai.domain.ai.model.ProviderStatus>()
        override fun cancelRequest(requestId: String) {}

        override suspend fun process(request: AiRequest): AiResponse {
            lastRequest = request
            if (shouldThrow) {
                throw RuntimeException("Orchestrator timeout")
            }
            return AiResponse(
                requestId = request.id,
                provider = ProviderType.LOCAL,
                status = AiResponseStatus.SUCCESS,
                resultContent = "Passkeys use asymmetric cryptography and cannot be phished.",
                confidenceScore = 0.95f,
                executionLatencyMs = 20L
            )
        }
    }

    private class FakeLinkRepo : LinkIntelligenceRepository {
        var lastAnalyzedUrl: String? = null
        override suspend fun analyzeLink(
            rawUrl: String,
            deepScanEnabled: Boolean,
            sslValidationEnabled: Boolean,
            redirectUnpackingEnabled: Boolean,
            processingPreference: ProcessingPreference
        ): LinkAnalysisResult {
            lastAnalyzedUrl = rawUrl
            return LinkAnalysisResult(
                id = "link-test",
                targetUrl = rawUrl,
                normalizedUrl = NormalizedUrl(
                    rawInput = rawUrl,
                    scheme = "https",
                    host = "paypal-update.top",
                    port = 443,
                    path = "",
                    query = null,
                    fragment = null,
                    isIpAddress = false,
                    isIpv6 = false,
                    isPrivateOrLoopback = false,
                    isUnusualPort = false,
                    hasUserInfo = false,
                    userInfoText = null,
                    hasPunycode = false,
                    punycodeDecodedHost = null,
                    subdomainCount = 1,
                    fullUrl = rawUrl
                ),
                structureFindings = emptyList(),
                redirectAnalysis = null,
                domainIntelligence = null,
                riskAssessment = LinkRiskAssessment(
                    score = 85,
                    level = LinkRiskLevel.HIGH,
                    summary = "Deceptive domain mimicking financial portal.",
                    recommendedAction = "Block and do not visit.",
                    findings = emptyList(),
                    positiveIndicators = emptyList(),
                    unverifiedChecks = emptyList()
                ),
                aiAssessment = null,
                analyzedAtMs = System.currentTimeMillis()
            )
        }
    }

    private class FakeMessageRepo : MessageIntelligenceRepository {
        var lastMessage: String? = null
        override suspend fun analyzeMessage(
            message: String,
            sender: String?,
            processingPreference: ProcessingPreference
        ): MessageAnalysisResult {
            lastMessage = message
            return MessageAnalysisResult(
                id = "msg-test",
                rawMessage = message,
                sender = sender,
                detectedLanguage = DetectedLanguage.ENGLISH,
                languageConfidence = 1.0f,
                extractedUrls = emptyList(),
                urlAnalyses = emptyList(),
                findings = emptyList(),
                riskAssessment = MessageRiskAssessment(
                    score = 90,
                    level = MessageRiskLevel.CRITICAL,
                    summary = "Urgent credential harvesting lure detected.",
                    recommendedAction = "Do not reply or click any links.",
                    findings = emptyList(),
                    positiveIndicators = emptyList(),
                    threatCategoriesDetected = setOf(MessageThreatCategory.FAKE_OTP)
                ),
                aiAssessment = null,
                analyzedAtMs = System.currentTimeMillis()
            )
        }
    }

    private class FakeQrRepo : QrShieldRepository {
        var lastPayload: String? = null
        override suspend fun analyzeQrPayload(
            payload: String,
            processingPreference: ProcessingPreference
        ): QrAnalysisResult {
            lastPayload = payload
            return QrAnalysisResult(
                id = "qr-test",
                parsedPayload = ParsedQrPayload(
                    rawPayload = payload,
                    payloadType = QrPayloadType.UPI_PAYMENT,
                    normalizedContent = payload
                ),
                urlAnalyses = emptyList(),
                findings = emptyList(),
                riskAssessment = QrRiskAssessment(
                    score = 30,
                    level = QrRiskLevel.MEDIUM,
                    summary = "Unverified merchant payment request.",
                    recommendedAction = "Verify recipient identity.",
                    findings = emptyList(),
                    positiveIndicators = emptyList(),
                    threatCategoriesDetected = emptySet()
                ),
                aiAssessment = null,
                analyzedAtMs = System.currentTimeMillis()
            )
        }
    }

    private class FakeOpportunityRepo : OpportunityXRayRepository {
        var lastContent: String? = null
        override suspend fun analyzeOpportunity(
            content: String,
            companyName: String?,
            processingPreference: ProcessingPreference
        ): OpportunityAnalysisResult {
            lastContent = content
            return OpportunityAnalysisResult(
                id = "opp-test",
                companyInput = companyName,
                rawContent = content,
                extractedData = ExtractedOpportunityData(),
                urlAnalyses = emptyList(),
                qrAnalyses = emptyList(),
                findings = emptyList(),
                riskAssessment = OpportunityRiskAssessment(
                    score = 95,
                    level = OpportunityRiskLevel.CRITICAL,
                    summary = "Guaranteed profit Ponzi fraud detected.",
                    recommendedAction = "Block contact and report fraud.",
                    findings = emptyList(),
                    positiveIndicators = emptyList(),
                    detectedCategories = setOf(OpportunityFraudCategory.PONZI_INVESTMENT_FRAUD)
                ),
                aiAssessment = null,
                analyzedAtMs = System.currentTimeMillis()
            )
        }
    }

    private lateinit var fakeOrchestrator: FakeOrchestrator
    private lateinit var fakeLinkRepo: FakeLinkRepo
    private lateinit var fakeMessageRepo: FakeMessageRepo
    private lateinit var fakeQrRepo: FakeQrRepo
    private lateinit var fakeOpportunityRepo: FakeOpportunityRepo
    private lateinit var useCase: ProcessVoiceCommandUseCase

    @Before
    fun setUp() {
        fakeOrchestrator = FakeOrchestrator()
        fakeLinkRepo = FakeLinkRepo()
        fakeMessageRepo = FakeMessageRepo()
        fakeQrRepo = FakeQrRepo()
        fakeOpportunityRepo = FakeOpportunityRepo()

        useCase = ProcessVoiceCommandUseCase(
            orchestrator = fakeOrchestrator,
            linkUseCase = AnalyzeLinkUseCase(fakeLinkRepo),
            messageUseCase = AnalyzeMessageUseCase(fakeMessageRepo),
            qrUseCase = AnalyzeQrPayloadUseCase(fakeQrRepo),
            opportunityUseCase = AnalyzeOpportunityUseCase(fakeOpportunityRepo),
            sanitizer = SensitiveDataSanitizerImpl()
        )
    }

    @Test
    fun invoke_emptyOrBlankTranscript_returnsFailure() = runBlocking {
        val result = useCase("   ")
        assertTrue(result is AssistantResult.Failure)
        assertEquals(AssistantSpeechError.NoSpeechDetected, (result as AssistantResult.Failure).speechError)
    }

    @Test
    fun invoke_linkIntent_routesToLinkUseCaseAndExtractsUrl() = runBlocking {
        val transcript = "Check this suspicious link: https://paypal-update.top"
        val result = useCase(transcript)

        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue(data.intent is AssistantVoiceIntent.LinkAnalysis)
        assertEquals("https://paypal-update.top", (data.intent as AssistantVoiceIntent.LinkAnalysis).url)
        assertEquals("https://paypal-update.top", fakeLinkRepo.lastAnalyzedUrl)
        assertTrue(data.spokenText.contains("HIGH"))
        assertTrue(data.spokenText.contains("85"))
        assertEquals("Link Intelligence Engine", data.provider)
        assertFalse(data.isLocalOnly)
    }

    @Test
    fun invoke_messageIntent_routesToMessageUseCase() = runBlocking {
        val transcript = "Is this message smishing: Your account is suspended, click to unlock"
        val result = useCase(transcript)

        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue(data.intent is AssistantVoiceIntent.MessageAnalysis)
        assertEquals(transcript, fakeMessageRepo.lastMessage)
        assertTrue(data.spokenText.contains("CRITICAL"))
        assertEquals("Message Intelligence Engine", data.provider)
    }

    @Test
    fun invoke_qrIntent_routesToQrUseCase() = runBlocking {
        val transcript = "Audit this qr code: upi://pay?pa=scam@bank&pn=Merchant"
        val result = useCase(transcript)

        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue(data.intent is AssistantVoiceIntent.QrAnalysis)
        assertEquals(transcript, fakeQrRepo.lastPayload)
        assertTrue(data.spokenText.contains("MEDIUM"))
        assertEquals("QR Shield Engine", data.provider)
    }

    @Test
    fun invoke_opportunityIntent_routesToOpportunityUseCase() = runBlocking {
        val transcript = "Is this job offer real: earn 500 dollars daily guaranteed profit"
        val result = useCase(transcript)

        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue(data.intent is AssistantVoiceIntent.OpportunityAudit)
        assertEquals(transcript, fakeOpportunityRepo.lastContent)
        assertTrue(data.spokenText.contains("CRITICAL"))
        assertEquals("Opportunity X-Ray Engine", data.provider)
    }

    @Test
    fun invoke_generalCyberInquiry_routesToAiOrchestrator() = runBlocking {
        val transcript = "How do hardware passkeys defend against phishing?"
        val result = useCase(transcript)

        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue(data.intent is AssistantVoiceIntent.GeneralCyberInquiry)
        assertNotNull(fakeOrchestrator.lastRequest)
        assertEquals(com.cybernexus.ai.domain.ai.model.AiTaskCategory.ASSISTANT, fakeOrchestrator.lastRequest?.taskCategory)
        assertTrue(data.spokenText.contains("Passkeys"))
    }

    @Test
    fun invoke_sensitiveCredentialsInTranscript_enforcesStrictlyLocalPrivacy() = runBlocking {
        // Transcript contains an API key / credential token
        val transcript = "Explain how to secure password: mySecretPassword123 and ghp_111111111111111111111111111111111111"
        val result = useCase(transcript)

        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue(data.isLocalOnly)

        // Verify orchestrator request was quarantined as STRICTLY_LOCAL
        val request = fakeOrchestrator.lastRequest
        assertNotNull(request)
        assertEquals(PrivacyClassification.STRICTLY_LOCAL, request?.privacyClassification)

        // Verify credentials were redacted before prompt packaging
        assertFalse(request?.inputContent?.contains("mySecretPassword123") ?: true)
        assertFalse(request?.inputContent?.contains("ghp_111111111111111111111111111111111111") ?: true)
        assertTrue(request?.inputContent?.contains("[CREDENTIAL_REDACTED]") ?: false)
    }

    @Test
    fun invoke_sensitiveOtpInTranscript_enforcesStrictlyLocalPrivacy() = runBlocking {
        val transcript = "I got a suspicious text message with otp: 849201"
        val result = useCase(transcript)

        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue(data.isLocalOnly)
    }

    @Test
    fun invoke_whenUnderlyingUseCaseThrows_returnsFailureGracefully() = runBlocking {
        fakeOrchestrator.shouldThrow = true
        val result = useCase("What is a zero-day exploit?")

        assertTrue(result is AssistantResult.Failure)
        assertTrue((result as AssistantResult.Failure).error.contains("Orchestrator timeout"))
    }

    private class SpyCloudProviderForVoiceTest : AiProvider {
        var executeCallCount = 0
        override val type = ProviderType.CLOUD
        override val name = "Spy Cloud Voice Test"
        override val capabilities = ProviderCapabilities(
            supportedTaskCategories = AiTaskCategory.values().toSet(),
            allowedPrivacyTiers = PrivacyClassification.values().toSet(),
            isOfflineCapable = false
        )
        override suspend fun getStatus() = ProviderStatus.Available
        override suspend fun execute(request: AiRequest): AiResponse {
            executeCallCount++
            return AiResponse(
                requestId = request.id,
                provider = ProviderType.CLOUD,
                status = AiResponseStatus.SUCCESS,
                resultContent = "Cloud leak",
                confidenceScore = 1.0f
            )
        }
        override fun cancel(requestId: String) {}
    }

    @Test
    fun invoke_sensitiveCredentialsInVoiceCommand_routedThroughRealAiOrchestrator_cloudCountZero() = runBlocking {
        val spyCloud = SpyCloudProviderForVoiceTest()
        val localProvider = LocalIntelligenceProviderImpl()
        val realOrchestrator = AiOrchestratorImpl(
            context = null,
            providers = mapOf(
                ProviderType.LOCAL to localProvider,
                ProviderType.CLOUD to spyCloud
            ),
            networkChecker = { true }
        )

        val secureVoiceUseCase = ProcessVoiceCommandUseCase(
            orchestrator = realOrchestrator,
            linkUseCase = AnalyzeLinkUseCase(fakeLinkRepo),
            messageUseCase = AnalyzeMessageUseCase(fakeMessageRepo),
            qrUseCase = AnalyzeQrPayloadUseCase(fakeQrRepo),
            opportunityUseCase = AnalyzeOpportunityUseCase(fakeOpportunityRepo),
            sanitizer = SensitiveDataSanitizerImpl()
        )

        val transcript = "How do I securely store my secret key: sk_live_98374928347293847293 and OTP: 928374"
        val result = secureVoiceUseCase(transcript)

        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue(data.isLocalOnly)
        assertEquals("Spy Cloud provider must NEVER be invoked for sensitive voice queries", 0, spyCloud.executeCallCount)
    }

    // ==========================================
    // STEP 3: SEQUENTIAL VOICE NAVIGATION TESTS
    // ==========================================

    @Test
    fun invoke_navigationIntent_openMessageIntelligence_mapsToDestination() = runBlocking {
        val result = useCase("Open Message Intelligence")
        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue(data.intent is AssistantVoiceIntent.NavigationRequest)
        val navIntent = data.intent as AssistantVoiceIntent.NavigationRequest
        assertEquals(NavDestination.MessageIntelligence, navIntent.destination)
        assertEquals(NavDestination.MessageIntelligence.route, navIntent.targetScreen)
        assertEquals("Opening Message Intelligence.", data.spokenText)
    }

    @Test
    fun invoke_navigationIntent_openLinkScanner_mapsToDestination() = runBlocking {
        val result = useCase("Open Link Scanner")
        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue(data.intent is AssistantVoiceIntent.NavigationRequest)
        val navIntent = data.intent as AssistantVoiceIntent.NavigationRequest
        assertEquals(NavDestination.LinkIntelligence, navIntent.destination)
        assertEquals(NavDestination.LinkIntelligence.route, navIntent.targetScreen)
        assertEquals("Opening Link Scanner.", data.spokenText)
    }

    @Test
    fun invoke_navigationIntent_scanQrCode_mapsToDestination() = runBlocking {
        val result = useCase("Scan QR Code")
        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue(data.intent is AssistantVoiceIntent.NavigationRequest)
        val navIntent = data.intent as AssistantVoiceIntent.NavigationRequest
        assertEquals(NavDestination.QrShield, navIntent.destination)
        assertEquals(NavDestination.QrShield.route, navIntent.targetScreen)
        assertEquals("Opening QR Shield.", data.spokenText)
    }

    @Test
    fun invoke_navigationIntent_openOpportunityXRay_mapsToDestination() = runBlocking {
        val result = useCase("Open Opportunity X-Ray")
        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue(data.intent is AssistantVoiceIntent.NavigationRequest)
        val navIntent = data.intent as AssistantVoiceIntent.NavigationRequest
        assertEquals(NavDestination.OpportunityXRay, navIntent.destination)
        assertEquals(NavDestination.OpportunityXRay.route, navIntent.targetScreen)
        assertEquals("Opening Opportunity X-Ray.", data.spokenText)
    }

    @Test
    fun invoke_navigationIntent_goToDashboard_mapsToDestination() = runBlocking {
        val result = useCase("Go to Dashboard")
        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue(data.intent is AssistantVoiceIntent.NavigationRequest)
        val navIntent = data.intent as AssistantVoiceIntent.NavigationRequest
        assertEquals(NavDestination.Dashboard, navIntent.destination)
        assertEquals(NavDestination.Dashboard.route, navIntent.targetScreen)
        assertEquals("Opening Dashboard.", data.spokenText)
    }

    @Test
    fun invoke_navigationIntent_openPrivacyGuardian_mapsToDestination() = runBlocking {
        val result = useCase("Open Privacy Guardian")
        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue(data.intent is AssistantVoiceIntent.NavigationRequest)
        val navIntent = data.intent as AssistantVoiceIntent.NavigationRequest
        assertEquals(NavDestination.PrivacyGuardian, navIntent.destination)
        assertEquals(NavDestination.PrivacyGuardian.route, navIntent.targetScreen)
        assertEquals("Opening Privacy Guardian.", data.spokenText)
    }

    @Test
    fun invoke_navigationIntent_openAppSecurity_mapsToDestination() = runBlocking {
        val result = useCase("Open App Security")
        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue(data.intent is AssistantVoiceIntent.NavigationRequest)
        val navIntent = data.intent as AssistantVoiceIntent.NavigationRequest
        assertEquals(NavDestination.AppSecurity, navIntent.destination)
        assertEquals(NavDestination.AppSecurity.route, navIntent.targetScreen)
        assertEquals("Opening App Security.", data.spokenText)
    }

    @Test
    fun invoke_navigationIntent_openThreatConnection_mapsToDestination() = runBlocking {
        val result = useCase("Open Threat Connection")
        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue(data.intent is AssistantVoiceIntent.NavigationRequest)
        val navIntent = data.intent as AssistantVoiceIntent.NavigationRequest
        assertEquals(NavDestination.ThreatConnection, navIntent.destination)
        assertEquals(NavDestination.ThreatConnection.route, navIntent.targetScreen)
        assertEquals("Opening Threat Connection.", data.spokenText)
    }

    @Test
    fun invoke_navigationIntent_openActivityHistory_mapsToDestination() = runBlocking {
        val result = useCase("Open Activity History")
        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue(data.intent is AssistantVoiceIntent.NavigationRequest)
        val navIntent = data.intent as AssistantVoiceIntent.NavigationRequest
        assertEquals(NavDestination.ActivityHistory, navIntent.destination)
        assertEquals(NavDestination.ActivityHistory.route, navIntent.targetScreen)
        assertEquals("Opening Activity History.", data.spokenText)
    }

    @Test
    fun invoke_navigationIntent_unsupportedDestination_doesNotResolveDestination() = runBlocking {
        val result = useCase("Open Crypto Wallet")
        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue(data.intent is AssistantVoiceIntent.NavigationRequest)
        val navIntent = data.intent as AssistantVoiceIntent.NavigationRequest
        assertNull("Unsupported screen must never resolve a valid destination", navIntent.destination)
        assertTrue(data.spokenText.contains("not supported"))
    }

    @Test
    fun invoke_navigationIntent_ambiguousScannerCommand_promptsForClarification() = runBlocking {
        val result = useCase("Open Scanner")
        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue(data.intent is AssistantVoiceIntent.NavigationRequest)
        val navIntent = data.intent as AssistantVoiceIntent.NavigationRequest
        assertNull("Ambiguous screen must not resolve destination", navIntent.destination)
        assertTrue(data.spokenText.contains("Which scanner would you like to open"))
    }

    @Test
    fun invoke_navigationIntent_ambiguousIntelligenceCommand_promptsForClarification() = runBlocking {
        val result = useCase("Open Intelligence")
        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue(data.intent is AssistantVoiceIntent.NavigationRequest)
        val navIntent = data.intent as AssistantVoiceIntent.NavigationRequest
        assertNull("Ambiguous intelligence screen must not resolve destination", navIntent.destination)
        assertTrue(data.spokenText.contains("Which intelligence module would you like to open"))
    }

    @Test
    fun invoke_securityAnalysisPriority_linkUrlWithOpenWord_retainsLinkAnalysis() = runBlocking {
        // Contains "Open" but also a target URL to analyze
        val transcript = "Open this link: https://paypal-update.top"
        val result = useCase(transcript)

        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue("Query containing URL must prioritize LinkAnalysis over Navigation", data.intent is AssistantVoiceIntent.LinkAnalysis)
        assertEquals("https://paypal-update.top", fakeLinkRepo.lastAnalyzedUrl)
    }

    @Test
    fun invoke_securityAnalysisPriority_messageTextWithOpenWord_retainsMessageAnalysis() = runBlocking {
        // Starts with forensic trigger "is this message smishing"
        val transcript = "Is this message smishing: Urgent bank alert open link to verify"
        val result = useCase(transcript)

        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue("Forensic message inquiry must prioritize MessageAnalysis", data.intent is AssistantVoiceIntent.MessageAnalysis)
        assertEquals(transcript, fakeMessageRepo.lastMessage)
    }

    @Test
    fun invoke_securityAnalysisPriority_qrPayloadWithScanWord_retainsQrAnalysis() = runBlocking {
        // Contains "Audit this qr code" and URI payload
        val transcript = "Audit this qr code: upi://pay?pa=scam@bank&pn=Merchant"
        val result = useCase(transcript)

        assertTrue(result is AssistantResult.Success)
        val data = (result as AssistantResult.Success).data
        assertTrue("Forensic QR inquiry must prioritize QrAnalysis", data.intent is AssistantVoiceIntent.QrAnalysis)
        assertEquals(transcript, fakeQrRepo.lastPayload)
    }

    @Test
    fun invoke_tacticalScreensVoiceNavigation_routesToCorrectTacticalDestinations() = runBlocking {
        val testCases = mapOf(
            "open active protection" to NavDestination.ActiveProtection,
            "go to soc command center" to NavDestination.SocCommandCenterHud,
            "open quantum key vault" to NavDestination.QuantumKeyVault,
            "launch quantum ai core" to NavDestination.QuantumAiCore,
            "view kill chain attack graph" to NavDestination.KillChainAttackGraph,
            "open dark web breach" to NavDestination.DarkWebBreach,
            "navigate to adversary simulation" to NavDestination.AdversarySimulation,
            "open zero trust settings" to NavDestination.ZeroTrustSettings,
            "open key lifecycle" to NavDestination.CryptographicKeyLifecycle,
            "open quantum scan quarantine" to NavDestination.QuantumScanQuarantine,
            "view executive compliance" to NavDestination.ExecutiveCompliance,
            "open field tablet console" to NavDestination.FieldTabletConsole,
            "open global mesh topology" to NavDestination.GlobalMeshTopology,
            "open enclave onboarding" to NavDestination.EnclaveOnboarding,
            "launch neural biometric attestation" to NavDestination.NeuralBiometricAttestation,
            "open threat forensic remediation" to NavDestination.ThreatForensicRemediation,
            "open pam identity governance" to NavDestination.PamIdentityGovernance
        )

        for ((phrase, expectedDest) in testCases) {
            val result = useCase(phrase)
            assertTrue("Expected success for phrase: $phrase", result is AssistantResult.Success)
            val data = (result as AssistantResult.Success).data
            assertTrue("Expected navigation request for: $phrase", data.intent is AssistantVoiceIntent.NavigationRequest)
            val navIntent = data.intent as AssistantVoiceIntent.NavigationRequest
            assertEquals("Expected destination $expectedDest for phrase: $phrase", expectedDest, navIntent.destination)
        }
    }
}
