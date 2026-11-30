package com.cybernexus.ai.data.ai.ondevice

import com.cybernexus.ai.core.security.SensitiveDataSanitizerImpl
import com.cybernexus.ai.domain.ai.model.AiError
import com.cybernexus.ai.domain.ai.model.AiRequest
import com.cybernexus.ai.domain.ai.model.AiResponseStatus
import com.cybernexus.ai.domain.ai.model.AiTaskCategory
import com.cybernexus.ai.domain.ai.model.PrivacyClassification
import com.cybernexus.ai.domain.ai.model.ProviderStatus
import com.cybernexus.ai.domain.ai.model.ProviderType
import com.cybernexus.ai.domain.ai.provider.OnDeviceModelReadiness
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnDeviceAiProviderTest {

    private class FakeOnDeviceAiClient(
        var responseContent: String? = "VERDICT: SAFE\nRISK_SCORE: 10\nSUMMARY: Clean on-device evaluation.",
        var readiness: OnDeviceModelReadiness = OnDeviceModelReadiness.AVAILABLE,
        var downloadSuccess: Boolean = true,
        var exceptionToThrow: Exception? = null
    ) : OnDeviceAiClient {

        var generateContentCallCount: Int = 0
        var lastPromptReceived: String? = null

        override suspend fun generateContent(prompt: String): String? {
            generateContentCallCount++
            lastPromptReceived = prompt
            exceptionToThrow?.let { throw it }
            return responseContent
        }

        override suspend fun checkReadiness(): OnDeviceModelReadiness = readiness

        override suspend fun triggerDownload(): Boolean = downloadSuccess
    }

    private fun createDetector(
        isApi34OrHigher: Boolean = true,
        packageEnabled: Boolean = true,
        packageInstalled: Boolean = true
    ): OnDeviceCapabilityDetector {
        return OnDeviceCapabilityDetector(
            sdkIntProvider = { if (isApi34OrHigher) 34 else 31 },
            packageQuery = {
                if (!packageInstalled) {
                    PackageCheckResult.NotFound
                } else {
                    PackageCheckResult.Installed(packageEnabled)
                }
            }
        )
    }

    @Test
    fun test_providerMetadataAndCapabilities() {
        val detector = createDetector()
        val client = FakeOnDeviceAiClient()
        val provider = OnDeviceAiProviderImpl(detector, client)

        assertEquals(ProviderType.ON_DEVICE, provider.type)
        assertEquals("Gemini Nano (Android AICore)", provider.name)
        assertTrue(provider.capabilities.isOfflineCapable)
        assertTrue(provider.capabilities.supportsStreaming)
        assertEquals(2048, provider.capabilities.maxInputTokens)

        // Verifies all privacy tiers are permitted (strictly local is safe!)
        assertTrue(provider.capabilities.allowedPrivacyTiers.contains(PrivacyClassification.STRICTLY_LOCAL))
        assertTrue(provider.capabilities.allowedPrivacyTiers.contains(PrivacyClassification.SENSITIVE))
        assertTrue(provider.capabilities.allowedPrivacyTiers.contains(PrivacyClassification.PUBLIC))

        // Verifies supported task categories
        assertTrue(provider.capabilities.supportedTaskCategories.contains(AiTaskCategory.LINK))
        assertTrue(provider.capabilities.supportedTaskCategories.contains(AiTaskCategory.MESSAGE))
        assertTrue(provider.capabilities.supportedTaskCategories.contains(AiTaskCategory.QR))
        assertTrue(provider.capabilities.supportedTaskCategories.contains(AiTaskCategory.OPPORTUNITY))
        assertTrue(provider.capabilities.supportedTaskCategories.contains(AiTaskCategory.ASSISTANT))
        assertFalse(provider.capabilities.supportedTaskCategories.contains(AiTaskCategory.THREAT))
    }

    @Test
    fun test_unsupportedDevice_returnsUnavailableWithoutCallingClient() = runBlocking {
        val detector = createDetector(isApi34OrHigher = false) // API 31 (Android 12)
        val client = FakeOnDeviceAiClient()
        val provider = OnDeviceAiProviderImpl(detector, client)

        val status = provider.getStatus()
        assertTrue(status is ProviderStatus.Unsupported)

        val request = AiRequest(
            taskCategory = AiTaskCategory.MESSAGE,
            inputContent = "Your account is locked. Verify at http://fake.com"
        )
        val response = provider.execute(request)

        assertEquals(AiResponseStatus.UNAVAILABLE, response.status)
        assertNull(response.resultContent)
        assertTrue(response.error is AiError.UnsupportedDeviceError)
        assertEquals(0, client.generateContentCallCount)
    }

    @Test
    fun test_modelReadinessAndDownloadTrigger() = runBlocking {
        val detector = createDetector()
        val client = FakeOnDeviceAiClient(
            readiness = OnDeviceModelReadiness.AVAILABLE,
            downloadSuccess = true
        )
        val provider = OnDeviceAiProviderImpl(detector, client)

        assertEquals(OnDeviceModelReadiness.AVAILABLE, provider.checkModelReadiness())
        assertTrue(provider.triggerModelDownload())

        client.readiness = OnDeviceModelReadiness.DOWNLOADING
        assertEquals(OnDeviceModelReadiness.DOWNLOADING, provider.checkModelReadiness())
    }

    @Test
    fun test_successfulExecution_strictlyLocalAllowed() = runBlocking {
        val detector = createDetector()
        val client = FakeOnDeviceAiClient(
            responseContent = "VERDICT: SAFE\nRISK_SCORE: 5\nSUMMARY: Authenticated locally."
        )
        val provider = OnDeviceAiProviderImpl(detector, client)

        val request = AiRequest(
            taskCategory = AiTaskCategory.MESSAGE,
            inputContent = "Check this private message",
            privacyClassification = PrivacyClassification.STRICTLY_LOCAL
        )
        val response = provider.execute(request)

        assertEquals(AiResponseStatus.SUCCESS, response.status)
        assertNotNull(response.resultContent)
        assertTrue(response.resultContent!!.contains("SAFE"))
        assertEquals(1, client.generateContentCallCount)
        assertEquals("GeminiNanoAICore", response.metadata["engine"])
        assertEquals("STRICTLY_LOCAL", response.metadata["privacyTier"])
        assertEquals("true", response.metadata["offlineProcessed"])
    }

    @Test
    fun test_incompatibleTaskCategory_returnsFailed() = runBlocking {
        val detector = createDetector()
        val client = FakeOnDeviceAiClient()
        val provider = OnDeviceAiProviderImpl(detector, client)

        val request = AiRequest(
            taskCategory = AiTaskCategory.THREAT, // Incompatible with on-device Nano
            inputContent = "Correlate telemetry logs across cluster"
        )
        val response = provider.execute(request)

        assertEquals(AiResponseStatus.FAILED, response.status)
        assertNull(response.resultContent)
        assertTrue(response.error is AiError.ExecutionError)
        assertTrue(response.error!!.message.contains("not supported"))
        assertEquals(0, client.generateContentCallCount)
    }

    @Test
    fun test_emptyOrBlankResponse_returnsFailed() = runBlocking {
        val detector = createDetector()
        val client = FakeOnDeviceAiClient(responseContent = "   ")
        val provider = OnDeviceAiProviderImpl(detector, client)

        val request = AiRequest(
            taskCategory = AiTaskCategory.LINK,
            inputContent = "https://example.com"
        )
        val response = provider.execute(request)

        assertEquals(AiResponseStatus.FAILED, response.status)
        assertNull(response.resultContent)
        assertTrue(response.error is AiError.ExecutionError)
        assertTrue(response.error!!.message.contains("empty or blank"))
    }

    @Test
    fun test_inferenceException_mappedToExecutionError() = runBlocking {
        val detector = createDetector()
        val client = FakeOnDeviceAiClient(
            exceptionToThrow = RuntimeException("AICore inference process died")
        )
        val provider = OnDeviceAiProviderImpl(detector, client)

        val request = AiRequest(
            taskCategory = AiTaskCategory.QR,
            inputContent = "https://pay.example.com"
        )
        val response = provider.execute(request)

        assertEquals(AiResponseStatus.FAILED, response.status)
        assertNull(response.resultContent)
        assertTrue(response.error is AiError.ExecutionError)
        assertTrue(response.error!!.message.contains("AICore inference process died"))
    }

    @Test
    fun test_promptRedactsSensitiveData() = runBlocking {
        val detector = createDetector()
        val client = FakeOnDeviceAiClient()
        val provider = OnDeviceAiProviderImpl(
            capabilityDetector = detector,
            client = client,
            sanitizer = SensitiveDataSanitizerImpl()
        )

        val request = AiRequest(
            taskCategory = AiTaskCategory.LINK,
            inputContent = "https://bank.com/reset?token=SUPER_SECRET_TOKEN_123"
        )
        provider.execute(request)

        val prompt = client.lastPromptReceived
        assertNotNull(prompt)
        assertFalse(prompt!!.contains("SUPER_SECRET_TOKEN_123"))
        assertTrue(prompt.contains("[REDACTED]"))
    }

    @Test
    fun test_cancel_activeRequestCancelled() = runBlocking {
        val detector = createDetector()
        val client = FakeOnDeviceAiClient()
        val provider = OnDeviceAiProviderImpl(detector, client)

        val request = AiRequest(
            taskCategory = AiTaskCategory.ASSISTANT,
            inputContent = "How do I secure my router?"
        )

        // Cancel the request ID before calling execute
        provider.cancel(request.id)

        try {
            provider.execute(request)
            org.junit.Assert.fail("Expected CancellationException")
        } catch (e: Throwable) {
            assertTrue(e is CancellationException)
        }
    }
}
