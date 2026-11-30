package com.cybernexus.ai.ui.viewmodel

import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult
import com.cybernexus.ai.domain.link.model.LinkRiskAssessment
import com.cybernexus.ai.domain.link.model.LinkRiskLevel
import com.cybernexus.ai.domain.link.model.NormalizedUrl
import com.cybernexus.ai.domain.link.repository.LinkIntelligenceRepository
import com.cybernexus.ai.domain.link.usecase.AnalyzeLinkUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LinkIntelligenceViewModelTest {

    private class FakeLinkRepository : LinkIntelligenceRepository {
        var callCount = 0
        var shouldThrow: Exception? = null

        override suspend fun analyzeLink(
            rawUrl: String,
            deepScanEnabled: Boolean,
            sslValidationEnabled: Boolean,
            redirectUnpackingEnabled: Boolean,
            processingPreference: ProcessingPreference
        ): LinkAnalysisResult {
            callCount++
            shouldThrow?.let { throw it }

            val normalized = NormalizedUrl(
                rawInput = rawUrl,
                scheme = "https",
                host = "example.com",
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
                fullUrl = "https://example.com/login"
            )

            val risk = LinkRiskAssessment(
                score = 10,
                level = LinkRiskLevel.LOW,
                summary = "Low Risk",
                recommendedAction = "Safe to proceed",
                findings = emptyList(),
                positiveIndicators = listOf("Valid HTTPS"),
                unverifiedChecks = emptyList()
            )

            return LinkAnalysisResult(
                id = "test-id-123",
                targetUrl = "https://example.com/login",
                normalizedUrl = normalized,
                structureFindings = emptyList(),
                redirectAnalysis = null,
                domainIntelligence = null,
                riskAssessment = risk,
                aiAssessment = null,
                analyzedAtMs = System.currentTimeMillis()
            )
        }
    }

    private fun createViewModel(repo: FakeLinkRepository): LinkIntelligenceViewModel {
        val useCase = AnalyzeLinkUseCase(repo)
        return LinkIntelligenceViewModel(
            analyzeLinkUseCase = useCase,
            coroutineScope = CoroutineScope(Dispatchers.Unconfined)
        )
    }

    @Test
    fun test_initialState_isIdle() {
        val repo = FakeLinkRepository()
        val viewModel = createViewModel(repo)

        assertEquals(LinkIntelligenceUiState.Idle, viewModel.uiState)
        assertEquals("", viewModel.urlInput)
        assertTrue(viewModel.deepScanEnabled)
        assertTrue(viewModel.sslValidationEnabled)
        assertTrue(viewModel.redirectUnpackingEnabled)
        assertFalse(viewModel.isAnalyzing)
    }

    @Test
    fun test_parameterToggles() {
        val repo = FakeLinkRepository()
        val viewModel = createViewModel(repo)

        viewModel.toggleDeepScan()
        assertFalse(viewModel.deepScanEnabled)

        viewModel.toggleSslValidation()
        assertFalse(viewModel.sslValidationEnabled)

        viewModel.toggleRedirectUnpacking()
        assertFalse(viewModel.redirectUnpackingEnabled)
    }

    @Test
    fun test_analyzeUrl_successfulExecution() {
        val repo = FakeLinkRepository()
        val viewModel = createViewModel(repo)

        viewModel.onUrlInputChanged("https://example.com/login")
        viewModel.analyzeUrl()

        // With Dispatchers.Unconfined, coroutines run eagerly on the current thread
        assertTrue(viewModel.uiState is LinkIntelligenceUiState.Success)
        val successState = viewModel.uiState as LinkIntelligenceUiState.Success
        assertEquals("test-id-123", successState.result.id)
        assertEquals(1, repo.callCount)
    }

    @Test
    fun test_analyzeUrl_blankInput_ignored() {
        val repo = FakeLinkRepository()
        val viewModel = createViewModel(repo)

        viewModel.onUrlInputChanged("   ")
        viewModel.analyzeUrl()

        assertEquals(LinkIntelligenceUiState.Idle, viewModel.uiState)
        assertEquals(0, repo.callCount)
    }

    @Test
    fun test_analyzeUrl_errorHandling() {
        val repo = FakeLinkRepository().apply {
            shouldThrow = IllegalArgumentException("Unsupported URL scheme 'file:'.")
        }
        val viewModel = createViewModel(repo)

        viewModel.onUrlInputChanged("file:///etc/hosts")
        viewModel.analyzeUrl()

        assertTrue(viewModel.uiState is LinkIntelligenceUiState.Error)
        val errorState = viewModel.uiState as LinkIntelligenceUiState.Error
        assertTrue(errorState.message.contains("Unsupported URL scheme"))
    }

    @Test
    fun test_reset_restoresIdle() {
        val repo = FakeLinkRepository()
        val viewModel = createViewModel(repo)

        viewModel.onUrlInputChanged("https://example.com")
        viewModel.analyzeUrl()
        assertTrue(viewModel.uiState is LinkIntelligenceUiState.Success)

        viewModel.reset()
        assertEquals(LinkIntelligenceUiState.Idle, viewModel.uiState)
        assertEquals("", viewModel.urlInput)
    }
}
