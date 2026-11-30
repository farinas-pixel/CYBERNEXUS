package com.cybernexus.ai.data.qr

import com.cybernexus.ai.core.security.SensitiveDataSanitizerImpl
import com.cybernexus.ai.data.qr.repository.QrShieldRepositoryImpl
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
import com.cybernexus.ai.domain.qr.model.QrPayloadType
import com.cybernexus.ai.domain.qr.model.QrRiskLevel
import com.cybernexus.ai.domain.qr.model.QrThreatCategory
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class QrShieldRepositoryTest {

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
                throw RuntimeException("AI provider unavailable")
            }
            return AiResponse(
                requestId = request.id,
                provider = ProviderType.LOCAL,
                status = responseStatus,
                resultContent = "AI VERDICT: Payload contains verified security vectors.",
                confidenceScore = 0.90f,
                executionLatencyMs = 25L
            )
        }
    }

    private class FakeLinkRepository(
        var shouldThrow: Boolean = false
    ) : LinkIntelligenceRepository {
        val analyzedUrls = mutableListOf<String>()

        override suspend fun analyzeLink(
            rawUrl: String,
            deepScanEnabled: Boolean,
            sslValidationEnabled: Boolean,
            redirectUnpackingEnabled: Boolean,
            processingPreference: ProcessingPreference
        ): LinkAnalysisResult {
            if (shouldThrow) {
                throw RuntimeException("Network unreachable in link analysis")
            }
            analyzedUrls.add(rawUrl)
            return LinkAnalysisResult(
                id = "link-id-1",
                targetUrl = rawUrl,
                normalizedUrl = NormalizedUrl(
                    rawInput = rawUrl,
                    scheme = "https",
                    host = "verified-bank.com",
                    port = 443,
                    path = "/",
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
                    subdomainCount = 0,
                    fullUrl = rawUrl
                ),
                structureFindings = emptyList(),
                redirectAnalysis = null,
                domainIntelligence = null,
                riskAssessment = LinkRiskAssessment(
                    score = 10,
                    level = LinkRiskLevel.LOW,
                    summary = "Standard HTTPS domain",
                    recommendedAction = "Safe",
                    findings = emptyList(),
                    positiveIndicators = listOf("Valid HTTPS certificate"),
                    unverifiedChecks = emptyList()
                ),
                aiAssessment = null,
                analyzedAtMs = System.currentTimeMillis()
            )
        }
    }

    private lateinit var fakeOrchestrator: FakeOrchestrator
    private lateinit var fakeLinkRepository: FakeLinkRepository
    private lateinit var repository: QrShieldRepositoryImpl

    @Before
    fun setUp() {
        fakeOrchestrator = FakeOrchestrator()
        fakeLinkRepository = FakeLinkRepository()
        repository = QrShieldRepositoryImpl(
            orchestrator = fakeOrchestrator,
            linkRepository = fakeLinkRepository,
            sanitizer = SensitiveDataSanitizerImpl()
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `blank payload throws IllegalArgumentException`() {
        runBlocking {
            repository.analyzeQrPayload("   ")
        }
    }

    @Test
    fun `analyzes URL payload with Link Intelligence integration`() {
        runBlocking {
            val payload = "https://verified-bank.com/portal"
            val result = repository.analyzeQrPayload(payload)

            assertEquals(QrPayloadType.URL, result.parsedPayload.payloadType)
            assertEquals(1, fakeLinkRepository.analyzedUrls.size)
            assertEquals(1, result.urlAnalyses.size)
            assertNotNull(result.aiAssessment)
            assertEquals("Verified", result.aiAssessment?.status)
        }
    }

    @Test
    fun `Wi-Fi configuration strictly enforces STRICTLY_LOCAL privacy`() {
        runBlocking {
            val payload = "WIFI:S:MySecretRouter;T:WPA2;P:SuperSecretPass123;;"
            val result = repository.analyzeQrPayload(payload)

            assertEquals(QrPayloadType.WIFI, result.parsedPayload.payloadType)
            assertNotNull(fakeOrchestrator.lastRequest)
            // Privacy invariant: Wi-Fi credentials MUST be classified as STRICTLY_LOCAL
            assertEquals(PrivacyClassification.STRICTLY_LOCAL, fakeOrchestrator.lastRequest?.privacyClassification)
            // Password redaction invariant: Raw password must NEVER appear in prompt payload
            assertFalse(fakeOrchestrator.lastRequest?.inputContent?.contains("SuperSecretPass123") == true)
            assertTrue(fakeOrchestrator.lastRequest?.inputContent?.contains("[REDACTED_LOCAL_CREDENTIAL]") == true)
        }
    }

    @Test
    fun `UPI payment strictly enforces STRICTLY_LOCAL privacy and detects reverse fraud`() {
        runBlocking {
            val payload = "upi://pay?pa=scammer@paytm&pn=Refund&am=5000.00&tn=Claim%20your%20lottery%20refund"
            val result = repository.analyzeQrPayload(payload)

            assertEquals(QrPayloadType.UPI_PAYMENT, result.parsedPayload.payloadType)
            assertEquals(PrivacyClassification.STRICTLY_LOCAL, fakeOrchestrator.lastRequest?.privacyClassification)
            assertEquals(QrRiskLevel.CRITICAL, result.riskAssessment.level)
            assertTrue(result.riskAssessment.threatCategoriesDetected.contains(QrThreatCategory.PAYMENT_HIJACK))
            assertFalse(fakeOrchestrator.lastRequest?.inputContent?.contains("scammer@paytm") == true)
        }
    }

    @Test
    fun `vCard contact card strictly enforces STRICTLY_LOCAL privacy`() {
        runBlocking {
            val payload = """
                BEGIN:VCARD
                VERSION:3.0
                FN:Alice Smith
                TEL:+15551234567
                EMAIL:alice@private.com
                END:VCARD
            """.trimIndent()

            val result = repository.analyzeQrPayload(payload)

            assertEquals(QrPayloadType.CONTACT, result.parsedPayload.payloadType)
            assertEquals(PrivacyClassification.STRICTLY_LOCAL, fakeOrchestrator.lastRequest?.privacyClassification)
            // PII redaction invariant
            assertFalse(fakeOrchestrator.lastRequest?.inputContent?.contains("alice@private.com") == true)
        }
    }

    @Test
    fun `call forwarding star 21 star exploit yields CRITICAL risk and cannot be downgraded`() {
        runBlocking {
            val payload = "tel:*21*9876543210#"
            val result = repository.analyzeQrPayload(payload)

            assertEquals(QrPayloadType.TELEPHONY, result.parsedPayload.payloadType)
            assertEquals(QrRiskLevel.CRITICAL, result.riskAssessment.level)
            assertTrue(result.riskAssessment.score >= 80)
            assertTrue(result.riskAssessment.recommendedAction.contains("DO NOT DIAL"))
        }
    }

    @Test
    fun `privileged intent yields CRITICAL risk`() {
        runBlocking {
            val payload = "intent:#Intent;action=android.intent.action.INSTALL_PACKAGE;package=com.android.packageinstaller;end"
            val result = repository.analyzeQrPayload(payload)

            assertEquals(QrPayloadType.ANDROID_INTENT, result.parsedPayload.payloadType)
            assertEquals(QrRiskLevel.CRITICAL, result.riskAssessment.level)
            assertTrue(result.riskAssessment.threatCategoriesDetected.contains(QrThreatCategory.MALICIOUS_INTENT))
            assertTrue(result.riskAssessment.recommendedAction.contains("DO NOT EXECUTE"))
        }
    }

    @Test
    fun `handles Link Intelligence network failure gracefully without marking safe`() {
        runBlocking {
            fakeLinkRepository.shouldThrow = true
            val payload = "https://unreachable-domain.com/token"
            val result = repository.analyzeQrPayload(payload)

            assertTrue(result.riskAssessment.isIncomplete)
            assertNotNull(result.riskAssessment.incompleteReason)
            // An unverified link must not be scored as 0 (safe)
            assertTrue(result.riskAssessment.score > 0)
            assertTrue(result.findings.any { it.title.contains("Incomplete Link Verification") })
        }
    }

    @Test
    fun `AI orchestrator failure gracefully preserves deterministic security findings`() {
        runBlocking {
            fakeOrchestrator.shouldThrow = true
            val payload = "tel:*21*1234567890#"
            val result = repository.analyzeQrPayload(payload)

            // Deterministic findings preserved
            assertEquals(QrRiskLevel.CRITICAL, result.riskAssessment.level)
            assertTrue(result.riskAssessment.score >= 80)
            // AI assessment is null on degradation
            assertNull(result.aiAssessment)
        }
    }
}
