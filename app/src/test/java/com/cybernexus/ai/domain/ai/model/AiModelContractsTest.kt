package com.cybernexus.ai.domain.ai.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AiModelContractsTest {

    @Test
    fun test_aiRequest_defaultValues() {
        val request = AiRequest(
            taskCategory = AiTaskCategory.LINK,
            inputContent = "https://example.com"
        )

        assertNotNull(request.id)
        assertEquals(AiTaskCategory.LINK, request.taskCategory)
        assertEquals("https://example.com", request.inputContent)
        assertEquals(ProcessingPreference.HYBRID_AUTO, request.processingPreference)
        assertEquals(PrivacyClassification.SENSITIVE, request.privacyClassification)
        assertEquals(15_000L, request.timeoutMs)
        assertTrue(request.context.isEmpty())
        assertTrue(request.metadata.isEmpty())
    }

    @Test
    fun test_aiResponse_successStructure() {
        val response = AiResponse(
            requestId = "req-123",
            provider = ProviderType.LOCAL,
            status = AiResponseStatus.SUCCESS,
            resultContent = "Safe URL verified.",
            confidenceScore = 0.95f,
            executionLatencyMs = 12L
        )

        assertEquals("req-123", response.requestId)
        assertEquals(ProviderType.LOCAL, response.provider)
        assertEquals(AiResponseStatus.SUCCESS, response.status)
        assertEquals("Safe URL verified.", response.resultContent)
        assertEquals(0.95f, response.confidenceScore, 0.001f)
        assertEquals(12L, response.executionLatencyMs)
        assertFalse(response.fallbackOccurred)
        assertNull(response.error)
    }

    @Test
    fun test_providerStatus_isReady() {
        assertTrue(ProviderStatus.Available.isReady)
        assertFalse(ProviderStatus.Unavailable("Offline").isReady)
        assertFalse(ProviderStatus.Unsupported("Hardware lacking NPU").isReady)
        assertFalse(ProviderStatus.NotConfigured("Missing key").isReady)
        assertFalse(ProviderStatus.Disabled("User toggle").isReady)
        assertFalse(ProviderStatus.Error("Crash").isReady)
    }

    @Test
    fun test_providerCapabilities_offlineProfile() {
        val capabilities = ProviderCapabilities(
            supportedTaskCategories = setOf(AiTaskCategory.LINK, AiTaskCategory.MESSAGE),
            allowedPrivacyTiers = setOf(PrivacyClassification.STRICTLY_LOCAL),
            isOfflineCapable = true,
            maxInputTokens = 2048,
            estimatedLatencyMs = 15L
        )

        assertTrue(capabilities.isOfflineCapable)
        assertTrue(capabilities.allowedPrivacyTiers.contains(PrivacyClassification.STRICTLY_LOCAL))
        assertEquals(2048, capabilities.maxInputTokens)
    }
}
