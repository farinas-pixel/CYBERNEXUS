package com.cybernexus.ai.data.link

import com.cybernexus.ai.core.security.SensitiveDataSanitizerImpl
import com.cybernexus.ai.data.ai.local.LocalIntelligenceProviderImpl
import com.cybernexus.ai.data.link.analyzer.DomainIntelligenceAnalyzer
import com.cybernexus.ai.data.link.analyzer.SafeRedirectAnalyzer
import com.cybernexus.ai.data.link.repository.LinkIntelligenceRepositoryImpl
import com.cybernexus.ai.domain.ai.model.AiRequest
import com.cybernexus.ai.domain.ai.model.AiResponse
import com.cybernexus.ai.domain.ai.model.AiResponseStatus
import com.cybernexus.ai.domain.ai.model.AiTaskCategory
import com.cybernexus.ai.domain.ai.model.PrivacyClassification
import com.cybernexus.ai.domain.ai.model.ProviderType
import com.cybernexus.ai.domain.ai.orchestrator.AiOrchestrator
import com.cybernexus.ai.domain.ai.provider.AiProvider
import com.cybernexus.ai.domain.link.model.LinkRiskLevel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LinkIntelligenceRepositoryTest {

    private class FakeOrchestrator(
        var responseStatus: AiResponseStatus = AiResponseStatus.SUCCESS,
        var responseContent: String = "AI VERDICT: Analysis confirmed by supplementary intelligence."
    ) : AiOrchestrator {

        var lastRequest: AiRequest? = null

        override fun getProvider(type: ProviderType): AiProvider? = null
        override fun getAllProviders(): List<AiProvider> = emptyList()
        override suspend fun checkProviderStatuses() = emptyMap<ProviderType, com.cybernexus.ai.domain.ai.model.ProviderStatus>()
        override fun cancelRequest(requestId: String) {}

        override suspend fun process(request: AiRequest): AiResponse {
            lastRequest = request
            return AiResponse(
                requestId = request.id,
                provider = ProviderType.LOCAL,
                status = responseStatus,
                resultContent = responseContent,
                confidenceScore = 0.95f,
                executionLatencyMs = 25L
            )
        }
    }

    @Test
    fun test_endToEndLinkAnalysis_successfulSynthesis() = runBlocking {
        val fakeOrchestrator = FakeOrchestrator()
        val redirectAnalyzer = SafeRedirectAnalyzer(httpConnectionProvider = { Pair(200, null) })
        val domainAnalyzer = DomainIntelligenceAnalyzer(
            dnsResolver = { listOf("93.184.216.34") },
            tlsCertProvider = {
                DomainIntelligenceAnalyzer.TlsCertInfo(
                    isValid = true,
                    issuer = "CN=DigiCert",
                    subject = "CN=example.com",
                    expiry = "2026-12-31",
                    isHostnameMismatch = false
                )
            }
        )

        val repository = LinkIntelligenceRepositoryImpl(
            orchestrator = fakeOrchestrator,
            sanitizer = SensitiveDataSanitizerImpl(),
            redirectAnalyzer = redirectAnalyzer,
            domainAnalyzer = domainAnalyzer
        )

        val result = repository.analyzeLink(
            rawUrl = "https://example.com/checkout?token=SECRET_AUTH_KEY_123"
        )

        assertNotNull(result)
        assertEquals("https://example.com/checkout?token=SECRET_AUTH_KEY_123", result.targetUrl)
        assertEquals(LinkRiskLevel.LOW, result.riskAssessment.level)

        // Verifies AI Orchestrator received LINK task category
        val aiReq = fakeOrchestrator.lastRequest
        assertNotNull(aiReq)
        assertEquals(AiTaskCategory.LINK, aiReq!!.taskCategory)

        // Verifies sensitive token was redacted from prompt sent to AI
        assertFalse("Secret token must be redacted from AI prompt payload", aiReq.inputContent.contains("SECRET_AUTH_KEY_123"))
        assertTrue(aiReq.inputContent.contains("[REDACTED]"))

        // Verifies supplementary AI assessment was attached
        val assessment = result.aiAssessment
        assertNotNull(assessment)
        assertEquals("SUCCESS", assessment!!.status)
        assertTrue(assessment.content?.contains("Analysis confirmed") == true)
    }

    @Test
    fun test_privateDestination_enforcesStrictlyLocalPrivacy() = runBlocking {
        val fakeOrchestrator = FakeOrchestrator()
        val repository = LinkIntelligenceRepositoryImpl(
            orchestrator = fakeOrchestrator
        )

        val result = repository.analyzeLink(
            rawUrl = "http://192.168.1.50/router/admin"
        )

        val aiReq = fakeOrchestrator.lastRequest
        assertNotNull(aiReq)
        assertEquals(PrivacyClassification.STRICTLY_LOCAL, aiReq!!.privacyClassification)
        assertTrue(result.riskAssessment.score >= 50)
    }

    @Test
    fun test_orchestratorFailure_preservesDeterministicFindings() = runBlocking {
        val failingOrchestrator = FakeOrchestrator(
            responseStatus = AiResponseStatus.FAILED,
            responseContent = "AI provider timeout"
        )
        val repository = LinkIntelligenceRepositoryImpl(
            orchestrator = failingOrchestrator
        )

        val result = repository.analyzeLink(
            rawUrl = "https://paypal-update-account.com/auth"
        )

        // Even though AI failed, deterministic critical finding MUST be preserved
        assertEquals(LinkRiskLevel.CRITICAL, result.riskAssessment.level)
        assertTrue(result.riskAssessment.score >= 80)
        assertNotNull(result.aiAssessment)
        assertEquals("FAILED", result.aiAssessment!!.status)
    }
}
