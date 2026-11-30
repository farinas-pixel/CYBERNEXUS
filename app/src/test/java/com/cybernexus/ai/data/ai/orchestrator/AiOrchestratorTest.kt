package com.cybernexus.ai.data.ai.orchestrator

import com.cybernexus.ai.data.ai.local.LocalIntelligenceProviderImpl
import com.cybernexus.ai.domain.ai.model.AiError
import com.cybernexus.ai.domain.ai.model.AiRequest
import com.cybernexus.ai.domain.ai.model.AiResponse
import com.cybernexus.ai.domain.ai.model.AiResponseStatus
import com.cybernexus.ai.domain.ai.model.AiTaskCategory
import com.cybernexus.ai.domain.ai.model.PrivacyClassification
import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.ai.model.ProviderCapabilities
import com.cybernexus.ai.domain.ai.model.ProviderStatus
import com.cybernexus.ai.domain.ai.model.ProviderType
import com.cybernexus.ai.domain.ai.provider.AiProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiOrchestratorTest {

    private class FakeTestProvider(
        override val type: ProviderType,
        override val name: String,
        var currentStatus: ProviderStatus = ProviderStatus.Available,
        var shouldSucceed: Boolean = true,
        var resultText: String = "Test result from $name"
    ) : AiProvider {

        override val capabilities = ProviderCapabilities(
            supportedTaskCategories = AiTaskCategory.entries.toSet(),
            allowedPrivacyTiers = PrivacyClassification.entries.toSet(),
            isOfflineCapable = type != ProviderType.CLOUD
        )

        override suspend fun getStatus(): ProviderStatus = currentStatus

        override suspend fun execute(request: AiRequest): AiResponse {
            if (!shouldSucceed) {
                return AiResponse(
                    requestId = request.id,
                    provider = type,
                    status = AiResponseStatus.FAILED,
                    resultContent = null,
                    error = AiError.ExecutionError("Simulated failure on $name")
                )
            }
            return AiResponse(
                requestId = request.id,
                provider = type,
                status = AiResponseStatus.SUCCESS,
                resultContent = resultText,
                confidenceScore = 0.90f
            )
        }

        override fun cancel(requestId: String) {}
    }

    private fun createOrchestrator(
        localProvider: AiProvider = LocalIntelligenceProviderImpl(),
        onDeviceProvider: AiProvider = FakeTestProvider(ProviderType.ON_DEVICE, "Fake Nano"),
        cloudProvider: AiProvider = FakeTestProvider(ProviderType.CLOUD, "Fake Cloud"),
        isOnline: Boolean = true
    ): AiOrchestratorImpl {
        val providers = mapOf(
            ProviderType.LOCAL to localProvider,
            ProviderType.ON_DEVICE to onDeviceProvider,
            ProviderType.CLOUD to cloudProvider
        )
        return AiOrchestratorImpl(
            context = null,
            providers = providers,
            networkChecker = { isOnline }
        )
    }

    @Test
    fun test_privacyFirewall_strictlyLocalNeverContainsCloud() {
        val orchestrator = createOrchestrator(isOnline = true)
        val request = AiRequest(
            taskCategory = AiTaskCategory.MESSAGE,
            inputContent = "Password is secret123",
            processingPreference = ProcessingPreference.CLOUD_FIRST, // Even if caller asked for Cloud!
            privacyClassification = PrivacyClassification.STRICTLY_LOCAL
        )

        val chain = orchestrator.resolveRoutingChain(request)

        assertFalse("Cloud provider must NEVER be in candidate chain for StrictlyLocal!", chain.contains(ProviderType.CLOUD))
        assertTrue(chain.contains(ProviderType.LOCAL))
        assertTrue(chain.contains(ProviderType.ON_DEVICE))
    }

    @Test
    fun test_routingChain_cloudFirstOnline() {
        val orchestrator = createOrchestrator(isOnline = true)
        val request = AiRequest(
            taskCategory = AiTaskCategory.LINK,
            inputContent = "https://example.com",
            processingPreference = ProcessingPreference.CLOUD_FIRST,
            privacyClassification = PrivacyClassification.PUBLIC
        )

        val chain = orchestrator.resolveRoutingChain(request)

        assertEquals(listOf(ProviderType.CLOUD, ProviderType.ON_DEVICE, ProviderType.LOCAL), chain)
    }

    @Test
    fun test_routingChain_cloudFirstOffline_omitsCloud() {
        val orchestrator = createOrchestrator(isOnline = false)
        val request = AiRequest(
            taskCategory = AiTaskCategory.LINK,
            inputContent = "https://example.com",
            processingPreference = ProcessingPreference.CLOUD_FIRST,
            privacyClassification = PrivacyClassification.PUBLIC
        )

        val chain = orchestrator.resolveRoutingChain(request)

        assertFalse(chain.contains(ProviderType.CLOUD))
        assertEquals(listOf(ProviderType.ON_DEVICE, ProviderType.LOCAL), chain)
    }

    @Test
    fun test_routingChain_localFirst() {
        val orchestrator = createOrchestrator(isOnline = true)
        val request = AiRequest(
            taskCategory = AiTaskCategory.LINK,
            inputContent = "https://example.com",
            processingPreference = ProcessingPreference.LOCAL_FIRST,
            privacyClassification = PrivacyClassification.PUBLIC
        )

        val chain = orchestrator.resolveRoutingChain(request)

        assertEquals(listOf(ProviderType.LOCAL, ProviderType.ON_DEVICE, ProviderType.CLOUD), chain)
    }

    @Test
    fun test_routingChain_hybridAuto() {
        val orchestrator = createOrchestrator(isOnline = true)

        // Fast triage tasks start with Local
        val linkRequest = AiRequest(taskCategory = AiTaskCategory.LINK, inputContent = "https://test.com")
        assertEquals(listOf(ProviderType.LOCAL, ProviderType.ON_DEVICE, ProviderType.CLOUD), orchestrator.resolveRoutingChain(linkRequest))

        // Complex reasoning tasks start with Cloud
        val assistantRequest = AiRequest(taskCategory = AiTaskCategory.ASSISTANT, inputContent = "Help me")
        assertEquals(listOf(ProviderType.CLOUD, ProviderType.ON_DEVICE, ProviderType.LOCAL), orchestrator.resolveRoutingChain(assistantRequest))
    }

    @Test
    fun test_fallbackExecution_whenCloudUnavailable_fallsBackToNextTier() = runBlocking {
        val cloud = FakeTestProvider(ProviderType.CLOUD, "Unavailable Cloud", currentStatus = ProviderStatus.Unavailable("503"))
        val onDevice = FakeTestProvider(ProviderType.ON_DEVICE, "Working Nano", shouldSucceed = true, resultText = "Nano Verdict")
        val local = LocalIntelligenceProviderImpl()

        val orchestrator = createOrchestrator(localProvider = local, onDeviceProvider = onDevice, cloudProvider = cloud, isOnline = true)

        val request = AiRequest(
            taskCategory = AiTaskCategory.ASSISTANT,
            inputContent = "Analyze attack",
            processingPreference = ProcessingPreference.CLOUD_FIRST,
            privacyClassification = PrivacyClassification.PUBLIC
        )

        val response = orchestrator.process(request)

        assertEquals(AiResponseStatus.SUCCESS, response.status)
        assertEquals(ProviderType.ON_DEVICE, response.provider)
        assertEquals("Nano Verdict", response.resultContent)
        assertTrue(response.fallbackOccurred)
        assertTrue(response.fallbackChain.contains(ProviderType.CLOUD))
    }

    @Test
    fun test_strictlyLocalExecution_alwaysSucceedsLocally() = runBlocking {
        val local = LocalIntelligenceProviderImpl()
        val onDevice = FakeTestProvider(ProviderType.ON_DEVICE, "Unavailable Nano", currentStatus = ProviderStatus.Unsupported("No NPU"))
        val cloud = FakeTestProvider(ProviderType.CLOUD, "Cloud", shouldSucceed = true)

        val orchestrator = createOrchestrator(localProvider = local, onDeviceProvider = onDevice, cloudProvider = cloud, isOnline = true)

        val request = AiRequest(
            taskCategory = AiTaskCategory.LINK,
            inputContent = "https://safe-company.com",
            processingPreference = ProcessingPreference.CLOUD_FIRST, // Even with CLOUD_FIRST
            privacyClassification = PrivacyClassification.STRICTLY_LOCAL
        )

        val response = orchestrator.process(request)

        assertEquals(AiResponseStatus.SUCCESS, response.status)
        assertEquals(ProviderType.LOCAL, response.provider)
        assertFalse("Cloud provider must NEVER be invoked for StrictlyLocal!", response.fallbackChain.contains(ProviderType.CLOUD))
    }

    @Test
    fun test_orchestratorWithRealCloudProviderImpl_successfulCloudFirstExecution() = runBlocking {
        val fakeClient = object : com.cybernexus.ai.data.ai.cloud.FirebaseAiClient {
            override suspend fun generateContent(prompt: String): String =
                "VERDICT: SAFE\nRISK_SCORE: 0\nSUMMARY: Real cloud provider response."
            override suspend fun testConnection(): Boolean = true
        }
        val cloudProvider = com.cybernexus.ai.data.ai.cloud.CloudAiProviderImpl(client = fakeClient)
        val orchestrator = createOrchestrator(cloudProvider = cloudProvider, isOnline = true)

        val request = AiRequest(
            taskCategory = AiTaskCategory.LINK,
            inputContent = "https://example.com",
            processingPreference = ProcessingPreference.CLOUD_FIRST,
            privacyClassification = PrivacyClassification.PUBLIC
        )

        val response = orchestrator.process(request)

        assertEquals(AiResponseStatus.SUCCESS, response.status)
        assertEquals(ProviderType.CLOUD, response.provider)
        assertTrue(response.resultContent!!.contains("Real cloud provider response"))
    }

    @Test
    fun test_routingChain_onDeviceFirstOnline() {
        val orchestrator = createOrchestrator(isOnline = true)
        val request = AiRequest(
            taskCategory = AiTaskCategory.LINK,
            inputContent = "https://example.com",
            processingPreference = ProcessingPreference.ON_DEVICE_FIRST,
            privacyClassification = PrivacyClassification.PUBLIC
        )

        val chain = orchestrator.resolveRoutingChain(request)

        assertEquals(listOf(ProviderType.ON_DEVICE, ProviderType.CLOUD, ProviderType.LOCAL), chain)
    }

    @Test
    fun test_routingChain_onDeviceFirstOffline() {
        val orchestrator = createOrchestrator(isOnline = false)
        val request = AiRequest(
            taskCategory = AiTaskCategory.LINK,
            inputContent = "https://example.com",
            processingPreference = ProcessingPreference.ON_DEVICE_FIRST,
            privacyClassification = PrivacyClassification.PUBLIC
        )

        val chain = orchestrator.resolveRoutingChain(request)

        assertFalse(chain.contains(ProviderType.CLOUD))
        assertEquals(listOf(ProviderType.ON_DEVICE, ProviderType.LOCAL), chain)
    }

    @Test
    fun test_orchestratorWithRealOnDeviceProviderImpl_successfulExecution() = runBlocking {
        val detector = com.cybernexus.ai.data.ai.ondevice.OnDeviceCapabilityDetector(
            sdkIntProvider = { 34 },
            packageQuery = { com.cybernexus.ai.data.ai.ondevice.PackageCheckResult.Installed(true) }
        )
        val fakeClient = object : com.cybernexus.ai.data.ai.ondevice.OnDeviceAiClient {
            override suspend fun generateContent(prompt: String): String =
                "VERDICT: SAFE\nRISK_SCORE: 5\nSUMMARY: Real on-device provider response."
            override suspend fun checkReadiness() = com.cybernexus.ai.domain.ai.provider.OnDeviceModelReadiness.AVAILABLE
            override suspend fun triggerDownload(): Boolean = true
        }
        val onDeviceProvider = com.cybernexus.ai.data.ai.ondevice.OnDeviceAiProviderImpl(
            capabilityDetector = detector,
            client = fakeClient
        )
        val orchestrator = createOrchestrator(onDeviceProvider = onDeviceProvider, isOnline = true)

        val request = AiRequest(
            taskCategory = AiTaskCategory.LINK,
            inputContent = "https://example.com",
            processingPreference = ProcessingPreference.ON_DEVICE_FIRST,
            privacyClassification = PrivacyClassification.STRICTLY_LOCAL
        )

        val response = orchestrator.process(request)

        assertEquals(AiResponseStatus.SUCCESS, response.status)
        assertEquals(ProviderType.ON_DEVICE, response.provider)
        assertTrue(response.resultContent!!.contains("Real on-device provider response"))
        assertFalse("StrictlyLocal must NEVER have Cloud in fallback chain", response.fallbackChain.contains(ProviderType.CLOUD))
    }

    @Test
    fun test_orchestratorWithRealOnDeviceProviderImpl_fallbackToLocalWhenOnDeviceFails() = runBlocking {
        // Device with API 31 (Unsupported)
        val detector = com.cybernexus.ai.data.ai.ondevice.OnDeviceCapabilityDetector(
            sdkIntProvider = { 31 },
            packageQuery = { com.cybernexus.ai.data.ai.ondevice.PackageCheckResult.NotFound }
        )
        val onDeviceProvider = com.cybernexus.ai.data.ai.ondevice.OnDeviceAiProviderImpl(
            capabilityDetector = detector
        )
        val localProvider = LocalIntelligenceProviderImpl()
        val orchestrator = createOrchestrator(
            localProvider = localProvider,
            onDeviceProvider = onDeviceProvider,
            isOnline = false
        )

        val request = AiRequest(
            taskCategory = AiTaskCategory.LINK,
            inputContent = "https://xn--pypal-4ve.com/login",
            processingPreference = ProcessingPreference.ON_DEVICE_FIRST,
            privacyClassification = PrivacyClassification.STRICTLY_LOCAL
        )

        val response = orchestrator.process(request)

        assertEquals(AiResponseStatus.SUCCESS, response.status)
        assertEquals(ProviderType.LOCAL, response.provider)
        assertTrue(response.fallbackOccurred)
        assertTrue(response.fallbackChain.contains(ProviderType.ON_DEVICE))
        assertFalse(response.fallbackChain.contains(ProviderType.CLOUD))
        assertTrue(response.resultContent!!.contains("Punycode / Homograph"))
    }

    private class SpyCloudAiProvider(
        var executeCallCount: Int = 0,
        var getStatusCallCount: Int = 0
    ) : AiProvider {
        override val type: ProviderType = ProviderType.CLOUD
        override val name: String = "Spy Cloud Provider"
        override val capabilities = ProviderCapabilities(
            supportedTaskCategories = AiTaskCategory.entries.toSet(),
            allowedPrivacyTiers = PrivacyClassification.entries.toSet(),
            isOfflineCapable = false
        )

        override suspend fun getStatus(): ProviderStatus {
            getStatusCallCount++
            return ProviderStatus.Available
        }

        override suspend fun execute(request: AiRequest): AiResponse {
            executeCallCount++
            return AiResponse(
                requestId = request.id,
                provider = ProviderType.CLOUD,
                status = AiResponseStatus.SUCCESS,
                resultContent = "Cloud response (should NEVER be reached for STRICTLY_LOCAL!)",
                confidenceScore = 1.0f
            )
        }

        override fun cancel(requestId: String) {}
    }

    @Test
    fun test_strictlyLocalAssistantRequest_withSpyCloudProvider_cloudInvocationCountIsExactlyZero() = runBlocking {
        val spyCloud = SpyCloudAiProvider()
        val onDevice = FakeTestProvider(ProviderType.ON_DEVICE, "Fake Nano", shouldSucceed = true, resultText = "On-device defensive advice")
        val local = LocalIntelligenceProviderImpl()

        val orchestrator = createOrchestrator(
            localProvider = local,
            onDeviceProvider = onDevice,
            cloudProvider = spyCloud,
            isOnline = true
        )

        val request = AiRequest(
            taskCategory = AiTaskCategory.ASSISTANT,
            inputContent = "Help me secure secret password and OTP: 123456",
            processingPreference = ProcessingPreference.CLOUD_FIRST, // Explicitly requesting Cloud
            privacyClassification = PrivacyClassification.STRICTLY_LOCAL
        )

        val response = orchestrator.process(request)

        assertEquals("Cloud provider execute() must NEVER be invoked for StrictlyLocal requests", 0, spyCloud.executeCallCount)
        assertEquals("Cloud provider getStatus() must NEVER be checked for StrictlyLocal requests", 0, spyCloud.getStatusCallCount)
        assertEquals(ProviderType.ON_DEVICE, response.provider)
        assertEquals(AiResponseStatus.SUCCESS, response.status)
        assertEquals("On-device defensive advice", response.resultContent)
        assertFalse("Cloud must not appear in fallback chain", response.fallbackChain.contains(ProviderType.CLOUD))
    }

    @Test
    fun test_strictlyLocalAssistantRequest_whenOnDeviceFails_fallsBackToLocal_cloudInvocationCountIsExactlyZero() = runBlocking {
        val spyCloud = SpyCloudAiProvider()
        val onDevice = FakeTestProvider(ProviderType.ON_DEVICE, "Failing Nano", shouldSucceed = false)
        val local = LocalIntelligenceProviderImpl()

        val orchestrator = createOrchestrator(
            localProvider = local,
            onDeviceProvider = onDevice,
            cloudProvider = spyCloud,
            isOnline = true
        )

        val request = AiRequest(
            taskCategory = AiTaskCategory.ASSISTANT,
            inputContent = "Analyze confidential token ghp_secretToken1234567890",
            processingPreference = ProcessingPreference.CLOUD_FIRST,
            privacyClassification = PrivacyClassification.STRICTLY_LOCAL
        )

        val response = orchestrator.process(request)

        assertEquals("Cloud provider must NEVER be invoked even when On-Device fails", 0, spyCloud.executeCallCount)
        assertEquals(0, spyCloud.getStatusCallCount)
        assertEquals(ProviderType.LOCAL, response.provider)
        assertEquals(AiResponseStatus.SUCCESS, response.status)
        assertTrue("Fallback must have occurred", response.fallbackOccurred)
        assertTrue("Fallback chain must contain ON_DEVICE", response.fallbackChain.contains(ProviderType.ON_DEVICE))
        assertFalse("Cloud must not be in fallback chain", response.fallbackChain.contains(ProviderType.CLOUD))
    }

    @Test
    fun test_strictlyLocalAssistantRequest_whenOnDeviceUnavailable_fallsBackToLocal_cloudInvocationCountIsExactlyZero() = runBlocking {
        val spyCloud = SpyCloudAiProvider()
        val onDevice = FakeTestProvider(ProviderType.ON_DEVICE, "Unavailable Nano", currentStatus = ProviderStatus.Unavailable("NPU offline"))
        val local = LocalIntelligenceProviderImpl()

        val orchestrator = createOrchestrator(
            localProvider = local,
            onDeviceProvider = onDevice,
            cloudProvider = spyCloud,
            isOnline = true
        )

        val request = AiRequest(
            taskCategory = AiTaskCategory.ASSISTANT,
            inputContent = "User credentials and OTP 987654",
            processingPreference = ProcessingPreference.CLOUD_FIRST,
            privacyClassification = PrivacyClassification.STRICTLY_LOCAL
        )

        val response = orchestrator.process(request)

        assertEquals("Cloud provider must NEVER be invoked even when On-Device is unavailable", 0, spyCloud.executeCallCount)
        assertEquals(0, spyCloud.getStatusCallCount)
        assertEquals(ProviderType.LOCAL, response.provider)
        assertEquals(AiResponseStatus.SUCCESS, response.status)
        assertFalse(response.fallbackChain.contains(ProviderType.CLOUD))
    }

    @Test
    fun test_strictlyLocalAssistantRequest_whenOnDeviceThrows_fallsBackToLocal_cloudInvocationCountIsExactlyZero() = runBlocking {
        val spyCloud = SpyCloudAiProvider()
        val crashingOnDevice = object : AiProvider {
            override val type = ProviderType.ON_DEVICE
            override val name = "Crashing Nano"
            override val capabilities = ProviderCapabilities(
                supportedTaskCategories = AiTaskCategory.entries.toSet(),
                allowedPrivacyTiers = PrivacyClassification.entries.toSet(),
                isOfflineCapable = true
            )
            override suspend fun getStatus() = ProviderStatus.Available
            override suspend fun execute(request: AiRequest): AiResponse = throw RuntimeException("Fatal NPU crash")
            override fun cancel(requestId: String) {}
        }
        val local = LocalIntelligenceProviderImpl()

        val orchestrator = createOrchestrator(
            localProvider = local,
            onDeviceProvider = crashingOnDevice,
            cloudProvider = spyCloud,
            isOnline = true
        )

        val request = AiRequest(
            taskCategory = AiTaskCategory.ASSISTANT,
            inputContent = "Banking pin and secret pass 5544",
            processingPreference = ProcessingPreference.CLOUD_FIRST,
            privacyClassification = PrivacyClassification.STRICTLY_LOCAL
        )

        val response = orchestrator.process(request)

        assertEquals("Cloud provider must NEVER be invoked when On-Device throws", 0, spyCloud.executeCallCount)
        assertEquals(0, spyCloud.getStatusCallCount)
        assertEquals(ProviderType.LOCAL, response.provider)
        assertEquals(AiResponseStatus.SUCCESS, response.status)
        assertFalse(response.fallbackChain.contains(ProviderType.CLOUD))
    }

    @Test
    fun test_strictlyLocalAssistantRequest_whenAllLocalProvidersFail_neverDispatchesToCloud_returnsUnavailable() = runBlocking {
        val spyCloud = SpyCloudAiProvider()
        val failingOnDevice = FakeTestProvider(ProviderType.ON_DEVICE, "Failing Nano", shouldSucceed = false)
        val failingLocal = FakeTestProvider(ProviderType.LOCAL, "Failing Local", shouldSucceed = false)

        val orchestrator = createOrchestrator(
            localProvider = failingLocal,
            onDeviceProvider = failingOnDevice,
            cloudProvider = spyCloud,
            isOnline = true
        )

        val request = AiRequest(
            taskCategory = AiTaskCategory.ASSISTANT,
            inputContent = "Highly confidential biometric credentials and passkey",
            processingPreference = ProcessingPreference.CLOUD_FIRST,
            privacyClassification = PrivacyClassification.STRICTLY_LOCAL
        )

        val response = orchestrator.process(request)

        assertEquals("Cloud provider must NEVER be invoked even when ALL local providers fail", 0, spyCloud.executeCallCount)
        assertEquals(0, spyCloud.getStatusCallCount)
        assertEquals(AiResponseStatus.UNAVAILABLE, response.status)
        assertFalse(response.fallbackChain.contains(ProviderType.CLOUD))
    }
}
