package com.cybernexus.ai.data.opportunity

import com.cybernexus.ai.core.security.SensitiveDataSanitizerImpl
import com.cybernexus.ai.data.opportunity.repository.OpportunityXRayRepositoryImpl
import com.cybernexus.ai.domain.ai.model.AiRequest
import com.cybernexus.ai.domain.ai.model.AiResponse
import com.cybernexus.ai.domain.ai.model.AiResponseStatus
import com.cybernexus.ai.domain.ai.model.PrivacyClassification
import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.ai.model.ProviderType
import com.cybernexus.ai.domain.ai.orchestrator.AiOrchestrator
import com.cybernexus.ai.domain.ai.provider.AiProvider
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult
import com.cybernexus.ai.domain.link.model.LinkRiskAssessment
import com.cybernexus.ai.domain.link.model.LinkRiskLevel
import com.cybernexus.ai.domain.link.model.NormalizedUrl
import com.cybernexus.ai.domain.link.repository.LinkIntelligenceRepository
import com.cybernexus.ai.domain.opportunity.model.OpportunityFraudCategory
import com.cybernexus.ai.domain.opportunity.model.OpportunityRiskLevel
import com.cybernexus.ai.domain.qr.model.ParsedQrPayload
import com.cybernexus.ai.domain.qr.model.QrAnalysisResult
import com.cybernexus.ai.domain.qr.model.QrPayloadType
import com.cybernexus.ai.domain.qr.model.QrRiskAssessment
import com.cybernexus.ai.domain.qr.model.QrRiskLevel
import com.cybernexus.ai.domain.qr.repository.QrShieldRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class OpportunityXRayRepositoryTest {

    private class FakeOrchestrator(
        var responseStatus: AiResponseStatus = AiResponseStatus.SUCCESS,
        var shouldThrow: Boolean = false
    ) : AiOrchestrator {
        var lastRequest: AiRequest? = null

        override fun getProvider(type: ProviderType): AiProvider? = null
        override fun getAllProviders(): List<AiProvider> = emptyList()
        override suspend fun checkProviderStatuses() = emptyMap<ProviderType, com.cybernexus.ai.domain.ai.model.ProviderStatus>()
        override fun cancelRequest(requestId: String) {}

        override suspend fun process(request: AiRequest): AiResponse {
            lastRequest = request
            if (shouldThrow) {
                throw RuntimeException("Network timeout in cloud AI")
            }
            return AiResponse(
                requestId = request.id,
                provider = ProviderType.LOCAL,
                status = responseStatus,
                resultContent = "AI VERDICT: Deceptive patterns confirmed. Recommend blocking contact.",
                confidenceScore = 0.95f,
                executionLatencyMs = 25L
            )
        }
    }

    private class FakeLinkRepository : LinkIntelligenceRepository {
        data class LinkInvocation(
            val rawUrl: String,
            val deepScanEnabled: Boolean,
            val sslValidationEnabled: Boolean,
            val redirectUnpackingEnabled: Boolean,
            val processingPreference: ProcessingPreference
        )

        val invocations = mutableListOf<LinkInvocation>()
        val analyzedUrls = mutableListOf<String>()
        var shouldThrow = false

        override suspend fun analyzeLink(
            rawUrl: String,
            deepScanEnabled: Boolean,
            sslValidationEnabled: Boolean,
            redirectUnpackingEnabled: Boolean,
            processingPreference: ProcessingPreference
        ): LinkAnalysisResult {
            analyzedUrls.add(rawUrl)
            invocations.add(
                LinkInvocation(
                    rawUrl = rawUrl,
                    deepScanEnabled = deepScanEnabled,
                    sslValidationEnabled = sslValidationEnabled,
                    redirectUnpackingEnabled = redirectUnpackingEnabled,
                    processingPreference = processingPreference
                )
            )
            if (shouldThrow) {
                throw RuntimeException("SSRF / Timeout in link analysis")
            }
            return LinkAnalysisResult(
                id = "link-1",
                targetUrl = rawUrl,
                normalizedUrl = NormalizedUrl(
                    rawInput = rawUrl,
                    scheme = "https",
                    host = "opportunity-portal.com",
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
                    score = 15,
                    level = LinkRiskLevel.LOW,
                    summary = "Safe link",
                    recommendedAction = "Allow",
                    findings = emptyList(),
                    positiveIndicators = emptyList(),
                    unverifiedChecks = emptyList()
                ),
                aiAssessment = null,
                analyzedAtMs = System.currentTimeMillis()
            )
        }
    }

    private class FakeQrRepository : QrShieldRepository {
        val analyzedPayloads = mutableListOf<String>()

        override suspend fun analyzeQrPayload(
            payload: String,
            processingPreference: ProcessingPreference
        ): QrAnalysisResult {
            analyzedPayloads.add(payload)
            return QrAnalysisResult(
                id = "qr-1",
                parsedPayload = ParsedQrPayload(
                    rawPayload = payload,
                    payloadType = QrPayloadType.UPI_PAYMENT,
                    normalizedContent = payload
                ),
                urlAnalyses = emptyList(),
                findings = emptyList(),
                riskAssessment = QrRiskAssessment(
                    score = 10,
                    level = QrRiskLevel.LOW,
                    summary = "Safe UPI",
                    recommendedAction = "Verify",
                    findings = emptyList(),
                    positiveIndicators = emptyList(),
                    threatCategoriesDetected = emptySet()
                ),
                aiAssessment = null,
                analyzedAtMs = System.currentTimeMillis()
            )
        }
    }

    private lateinit var fakeOrchestrator: FakeOrchestrator
    private lateinit var fakeLinkRepository: FakeLinkRepository
    private lateinit var fakeQrRepository: FakeQrRepository
    private lateinit var repository: OpportunityXRayRepositoryImpl

    @Before
    fun setUp() {
        fakeOrchestrator = FakeOrchestrator()
        fakeLinkRepository = FakeLinkRepository()
        fakeQrRepository = FakeQrRepository()
        repository = OpportunityXRayRepositoryImpl(
            orchestrator = fakeOrchestrator,
            linkRepository = fakeLinkRepository,
            qrRepository = fakeQrRepository,
            sanitizer = SensitiveDataSanitizerImpl()
        )
    }

    @Test
    fun analyzeOpportunity_ponziPitch_returnsCriticalAssessmentWithAiSynthesis() = runBlocking {
        val pitch = "100% guaranteed profit! Double your money with our secret trading bot. Contact Telegram @ApexFund."
        val result = repository.analyzeOpportunity(pitch, "Apex Fund")

        assertEquals(OpportunityRiskLevel.CRITICAL, result.riskAssessment.level)
        assertTrue(result.riskAssessment.score >= 80)
        assertTrue(result.riskAssessment.detectedCategories.contains(OpportunityFraudCategory.PONZI_INVESTMENT_FRAUD))

        // AI synthesis verified
        assertNotNull(result.aiAssessment)
        assertEquals("Local Heuristics", result.aiAssessment?.provider)
        assertNotNull(fakeOrchestrator.lastRequest)
    }

    @Test
    fun analyzeOpportunity_recursiveLinkIntelligenceDelegation() = runBlocking {
        val pitch = "Check our jobs: https://example.com/job1 and https://example.com/job2"
        val result = repository.analyzeOpportunity(pitch, "Example Corp")

        assertEquals(2, fakeLinkRepository.analyzedUrls.size)
        assertEquals(2, result.urlAnalyses.size)
    }

    @Test
    fun analyzeOpportunity_embeddedUrlAnalysis_passesDeepScanEnabledTrue() = runBlocking {
        val pitch = "Apply now at https://careers.example.com/apply"
        val result = repository.analyzeOpportunity(pitch, "Example Corp")

        assertEquals(1, fakeLinkRepository.invocations.size)
        val invocation = fakeLinkRepository.invocations.first()
        assertEquals("https://careers.example.com/apply", invocation.rawUrl)
        assertTrue("deepScanEnabled must be passed as true to LinkIntelligenceRepository", invocation.deepScanEnabled)
        assertTrue("redirectUnpackingEnabled must be passed as true", invocation.redirectUnpackingEnabled)
        assertFalse("sslValidationEnabled should remain false", invocation.sslValidationEnabled)
    }

    @Test
    fun analyzeOpportunity_linkAnalysisFailureDoesNotCrashAudit() = runBlocking {
        fakeLinkRepository.shouldThrow = true
        val pitch = "Visit https://failed-domain.com for job details. Pay $100 registration fee."
        val result = repository.analyzeOpportunity(pitch, "Fail Corp")

        // Should complete successfully despite link failure
        assertNotNull(result)
        assertTrue(result.findings.any { it.category == OpportunityFraudCategory.ADVANCE_FEE_EMPLOYMENT })
        // Failed URL is explicitly flagged as incomplete verification
        assertTrue(result.riskAssessment.isIncompleteVerification)
        assertTrue(result.findings.any { it.title.contains("Unverified Embedded URL") })
    }

    @Test
    fun analyzeOpportunity_legitimateGoogleLlcOffer_corroboratedDomainAndLowRisk() = runBlocking {
        val pitch = """
            We are pleased to offer you the position of Senior Software Engineer at Google LLC.
            Annual salary: $180,000 with 401(k) matching, health insurance, and 25 days paid time off.
            The offer is contingent on passing technical interview rounds. No fees will ever be requested.
            Contact: recruiting@google.com.
        """.trimIndent()
        val result = repository.analyzeOpportunity(pitch, "Google LLC")

        assertEquals(OpportunityRiskLevel.LOW, result.riskAssessment.level)
        assertFalse(result.riskAssessment.isIncompleteVerification)
        assertFalse(result.findings.any { it.title.contains("Mismatch") })
        assertTrue(result.riskAssessment.positiveIndicators.any { it.contains("directly corroborates") })
    }

    @Test
    fun analyzeOpportunity_qrPayloadDelegation() = runBlocking {
        val pitch = "Send fee to upi://pay?pa=hr@okhdfcbank&pn=Hiring"
        val result = repository.analyzeOpportunity(pitch, "Quick Jobs")

        assertEquals(1, fakeQrRepository.analyzedPayloads.size)
        assertEquals(1, result.qrAnalyses.size)
    }

    @Test
    fun analyzeOpportunity_strictlyLocalQuarantineForSensitivePaymentOrCredentials() = runBlocking {
        // Pitch contains UPI VPA (sensitive financial artifact) and applicant credentials
        val pitch = "Send registration fee to recruiter@okhdfcbank. Provide your password: secretPassword123"
        repository.analyzeOpportunity(pitch, "Bank Recruitment")

        assertNotNull(fakeOrchestrator.lastRequest)
        assertEquals(
            PrivacyClassification.STRICTLY_LOCAL,
            fakeOrchestrator.lastRequest?.privacyClassification
        )
    }

    @Test
    fun analyzeOpportunity_aiFailureGracefullyPreservesDeterministicFindings() = runBlocking {
        fakeOrchestrator.shouldThrow = true
        val pitch = "100% guaranteed profit! Double your money."
        val result = repository.analyzeOpportunity(pitch, "Apex Trading")

        // Deterministic analysis completes with critical finding intact
        assertEquals(OpportunityRiskLevel.CRITICAL, result.riskAssessment.level)
        assertTrue(result.riskAssessment.score >= 80)
        assertEquals(null, result.aiAssessment)
    }

    @Test
    fun analyzeOpportunity_promptSanitizesSensitiveDataBeforeDispatch() = runBlocking {
        val pitch = "Earn $500 daily. My internal auth token is ghp_111111111111111111111111111111111111"
        repository.analyzeOpportunity(pitch, "Tech Inc")

        val promptPayload = fakeOrchestrator.lastRequest?.inputContent ?: ""
        assertFalse(promptPayload.contains("ghp_111111111111111111111111111111111111"))
        assertTrue(promptPayload.contains("[CREDENTIAL_REDACTED]"))
    }
}
