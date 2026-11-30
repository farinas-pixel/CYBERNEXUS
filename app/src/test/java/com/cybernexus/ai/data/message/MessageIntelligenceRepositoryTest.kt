package com.cybernexus.ai.data.message

import com.cybernexus.ai.core.security.SensitiveDataSanitizerImpl
import com.cybernexus.ai.data.message.repository.MessageIntelligenceRepositoryImpl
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
import com.cybernexus.ai.domain.message.model.DetectedLanguage
import com.cybernexus.ai.domain.message.model.MessageFindingSeverity
import com.cybernexus.ai.domain.message.model.MessageRiskLevel
import com.cybernexus.ai.domain.message.model.MessageThreatCategory
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageIntelligenceRepositoryTest {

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
                throw RuntimeException("Network timeout in AI provider")
            }
            return AiResponse(
                requestId = request.id,
                provider = ProviderType.LOCAL,
                status = responseStatus,
                resultContent = "AI VERDICT: Analysis confirms heuristic findings.",
                confidenceScore = 0.92f,
                executionLatencyMs = 30L
            )
        }
    }

    private class FakeLinkRepository : LinkIntelligenceRepository {
        var analyzedUrls = mutableListOf<String>()

        override suspend fun analyzeLink(
            rawUrl: String,
            deepScanEnabled: Boolean,
            sslValidationEnabled: Boolean,
            redirectUnpackingEnabled: Boolean,
            processingPreference: ProcessingPreference
        ): LinkAnalysisResult {
            analyzedUrls.add(rawUrl)
            val normalized = NormalizedUrl(
                rawInput = rawUrl,
                scheme = "https",
                host = "phishing-portal.com",
                port = 443,
                path = "/login",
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
            )

            return LinkAnalysisResult(
                id = "link-id-1",
                targetUrl = rawUrl,
                normalizedUrl = normalized,
                structureFindings = emptyList(),
                redirectAnalysis = null,
                domainIntelligence = null,
                riskAssessment = LinkRiskAssessment(
                    score = 90,
                    level = LinkRiskLevel.CRITICAL,
                    summary = "Phishing domain detected",
                    recommendedAction = "Avoid link",
                    findings = emptyList(),
                    positiveIndicators = emptyList(),
                    unverifiedChecks = emptyList()
                ),
                aiAssessment = null,
                analyzedAtMs = System.currentTimeMillis()
            )
        }
    }

    @Test
    fun test_endToEndMessageAnalysis_withLinkCorrelation() = runBlocking {
        val fakeOrchestrator = FakeOrchestrator()
        val fakeLinkRepo = FakeLinkRepository()
        val repository = MessageIntelligenceRepositoryImpl(
            orchestrator = fakeOrchestrator,
            linkRepository = fakeLinkRepo
        )

        val message = "SBI Alert: Your account is blocked due to incomplete KYC. Update immediately at https://phishing-portal.com/login"
        val result = repository.analyzeMessage(
            message = message,
            sender = "+923001234567"
        )

        assertEquals(1, result.extractedUrls.size)
        assertEquals("https://phishing-portal.com/login", result.extractedUrls[0])
        assertEquals(1, fakeLinkRepo.analyzedUrls.size)
        assertEquals(MessageRiskLevel.CRITICAL, result.riskAssessment.level)
        assertTrue(result.riskAssessment.score >= 80)
        assertNotNull(result.aiAssessment)
        assertEquals("Verified", result.aiAssessment?.status)
    }

    @Test
    fun test_fakeOtp_enforcesStrictlyLocalPrivacy() = runBlocking {
        val fakeOrchestrator = FakeOrchestrator()
        val repository = MessageIntelligenceRepositoryImpl(
            orchestrator = fakeOrchestrator
        )

        val message = "Dear user, share your OTP 482910 to confirm password reset."
        val result = repository.analyzeMessage(message = message)

        assertTrue(result.riskAssessment.threatCategoriesDetected.contains(MessageThreatCategory.FAKE_OTP))
        assertEquals(PrivacyClassification.STRICTLY_LOCAL, fakeOrchestrator.lastRequest?.privacyClassification)
    }

    @Test
    fun test_aiFailureGracefulDegradation_preservesDeterministicFindings() = runBlocking {
        val failingOrchestrator = FakeOrchestrator(shouldThrow = true)
        val repository = MessageIntelligenceRepositoryImpl(
            orchestrator = failingOrchestrator
        )

        val message = "Congratulations! Cashback of Rs 3,000 approved on PhonePe. Enter UPI PIN to receive money."
        val result = repository.analyzeMessage(message = message)

        // Deterministic score and findings must remain intact even if AI throws
        assertEquals(MessageRiskLevel.CRITICAL, result.riskAssessment.level)
        assertTrue(result.riskAssessment.threatCategoriesDetected.contains(MessageThreatCategory.UPI_FRAUD))
        assertEquals(null, result.aiAssessment)
    }

    @Test
    fun test_falsePositiveResistance_legitimateBankAlert() = runBlocking {
        val fakeOrchestrator = FakeOrchestrator()
        val repository = MessageIntelligenceRepositoryImpl(
            orchestrator = fakeOrchestrator
        )

        val message = "A/C *5829 debited by INR 350.00 on 19-Nov-26. Info: UPI/7483920. Avail Bal: INR 24,100.00."
        val result = repository.analyzeMessage(
            message = message,
            sender = "VM-HDFCBK"
        )

        assertEquals(MessageRiskLevel.LOW, result.riskAssessment.level)
        assertEquals(0, result.riskAssessment.score)
        assertTrue(result.riskAssessment.positiveIndicators.isNotEmpty())
    }

    @Test
    fun test_falsePositiveResistance_legitimateOtpNotice() = runBlocking {
        val fakeOrchestrator = FakeOrchestrator()
        val repository = MessageIntelligenceRepositoryImpl(
            orchestrator = fakeOrchestrator
        )

        val message = "392817 is your secret OTP for your account. Valid for 10 minutes. Do not share your OTP with anyone."
        val result = repository.analyzeMessage(
            message = message,
            sender = "AX-ICICIB"
        )

        assertEquals(MessageRiskLevel.LOW, result.riskAssessment.level)
        assertEquals(0, result.riskAssessment.score)
        assertFalse(result.riskAssessment.threatCategoriesDetected.contains(MessageThreatCategory.FAKE_OTP))
    }

    @Test
    fun test_emptyAndExcessivelyLongMessages() = runBlocking {
        val fakeOrchestrator = FakeOrchestrator()
        val repository = MessageIntelligenceRepositoryImpl(
            orchestrator = fakeOrchestrator
        )

        // Empty message
        val emptyResult = repository.analyzeMessage(message = "   ")
        assertEquals(0, emptyResult.riskAssessment.score)
        assertEquals(MessageRiskLevel.LOW, emptyResult.riskAssessment.level)

        // Long benign message
        val longMessage = "Hello friend, ".repeat(200)
        val longResult = repository.analyzeMessage(message = longMessage)
        assertEquals(MessageRiskLevel.LOW, longResult.riskAssessment.level)
    }

    @Test
    fun test_multilingualTamilTanglishScam() = runBlocking {
        val fakeOrchestrator = FakeOrchestrator()
        val repository = MessageIntelligenceRepositoryImpl(
            orchestrator = fakeOrchestrator
        )

        val message = "Ungal parcel vilasam thavaru karanamaga varavillai. Kattanam seluthavum udane: http://malicious-parcel.xyz"
        val result = repository.analyzeMessage(message = message)

        assertEquals(DetectedLanguage.TAMIL, result.detectedLanguage)
        assertTrue(result.riskAssessment.threatCategoriesDetected.contains(MessageThreatCategory.DELIVERY_SCAM))
        assertTrue(result.riskAssessment.score >= 60)
    }
}
