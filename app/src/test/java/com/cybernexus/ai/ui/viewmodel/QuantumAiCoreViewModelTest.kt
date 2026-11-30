package com.cybernexus.ai.ui.viewmodel

import com.cybernexus.ai.domain.ai.model.AiRequest
import com.cybernexus.ai.domain.ai.model.AiResponse
import com.cybernexus.ai.domain.ai.model.AiResponseStatus
import com.cybernexus.ai.domain.ai.model.ProviderStatus
import com.cybernexus.ai.domain.ai.model.ProviderType
import com.cybernexus.ai.domain.ai.orchestrator.AiOrchestrator
import com.cybernexus.ai.domain.ai.provider.AiProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QuantumAiCoreViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeAiOrchestrator(
        var statusesToReturn: Map<ProviderType, ProviderStatus> = mapOf(
            ProviderType.LOCAL to ProviderStatus.Available,
            ProviderType.ON_DEVICE to ProviderStatus.Available,
            ProviderType.CLOUD to ProviderStatus.Available
        ),
        var shouldThrowOnCheck: Boolean = false,
        var shouldThrowOnProcess: Boolean = false
    ) : AiOrchestrator {
        var lastRequest: AiRequest? = null

        override fun getProvider(type: ProviderType): AiProvider? = null
        override fun getAllProviders(): List<AiProvider> = emptyList()

        override suspend fun checkProviderStatuses(): Map<ProviderType, ProviderStatus> {
            if (shouldThrowOnCheck) throw RuntimeException("Orchestrator connection failure")
            return statusesToReturn
        }

        override suspend fun process(request: AiRequest): AiResponse {
            lastRequest = request
            if (shouldThrowOnProcess) throw RuntimeException("Processing timeout")
            return AiResponse(
                requestId = "diag-test",
                provider = ProviderType.LOCAL,
                status = AiResponseStatus.SUCCESS,
                resultContent = "DIAGNOSTIC_ACK",
                executionLatencyMs = 15L
            )
        }

        override fun cancelRequest(requestId: String) {}
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun test_initialState_hasExpectedDefaults() {
        val viewModel = QuantumAiCoreViewModel()

        assertEquals(ProviderType.LOCAL, viewModel.selectedTier.value)
        assertEquals(12, viewModel.localLatencyMs.value)
        assertEquals(48, viewModel.onDeviceLatencyMs.value)
        assertEquals(142, viewModel.cloudLatencyMs.value)
        assertEquals(14.8f, viewModel.tflops.value, 0.01f)
        assertEquals(3, viewModel.providerStatuses.value.size)
        assertEquals(ProviderStatus.Available, viewModel.providerStatuses.value[ProviderType.LOCAL])
        assertEquals(ProviderStatus.Available, viewModel.providerStatuses.value[ProviderType.ON_DEVICE])
        assertEquals(ProviderStatus.Available, viewModel.providerStatuses.value[ProviderType.CLOUD])
        assertTrue("Initial neural logs must not be empty", viewModel.neuralLogs.value.isNotEmpty())
    }

    @Test
    fun test_selectTier_updatesSelectedTierAndAppendsLog() {
        val viewModel = QuantumAiCoreViewModel()

        viewModel.selectTier(ProviderType.ON_DEVICE)
        assertEquals(ProviderType.ON_DEVICE, viewModel.selectedTier.value)
        assertTrue(viewModel.neuralLogs.value.first().contains("On-Device Gemma 2B"))

        viewModel.selectTier(ProviderType.CLOUD)
        assertEquals(ProviderType.CLOUD, viewModel.selectedTier.value)
        assertTrue(viewModel.neuralLogs.value.first().contains("Google Cloud Gemini 1.5 Pro"))

        viewModel.selectTier(ProviderType.LOCAL)
        assertEquals(ProviderType.LOCAL, viewModel.selectedTier.value)
        assertTrue(viewModel.neuralLogs.value.first().contains("Local Mistral Heuristics"))
    }

    @Test
    fun test_refreshStatuses_withOrchestrator_updatesProviderStatuses() = runTest(testDispatcher) {
        val fakeOrch = FakeAiOrchestrator(
            statusesToReturn = mapOf(
                ProviderType.LOCAL to ProviderStatus.Available,
                ProviderType.ON_DEVICE to ProviderStatus.Disabled("Thermal limit exceeded"),
                ProviderType.CLOUD to ProviderStatus.Unavailable("No internet")
            )
        )
        val viewModel = QuantumAiCoreViewModel(orchestrator = fakeOrch)
        testDispatcher.scheduler.advanceUntilIdle()

        val statuses = viewModel.providerStatuses.value
        assertEquals(ProviderStatus.Available, statuses[ProviderType.LOCAL])
        assertTrue(statuses[ProviderType.ON_DEVICE] is ProviderStatus.Disabled)
        assertTrue(statuses[ProviderType.CLOUD] is ProviderStatus.Unavailable)
    }

    @Test
    fun test_refreshStatuses_handlesOrchestratorExceptionGracefully() = runTest(testDispatcher) {
        val fakeOrch = FakeAiOrchestrator(shouldThrowOnCheck = true)
        val viewModel = QuantumAiCoreViewModel(orchestrator = fakeOrch)
        testDispatcher.scheduler.advanceUntilIdle()

        // Verify fallback statuses are preserved and no uncaught crash occurs
        assertNotNull(viewModel.providerStatuses.value)
        assertEquals(3, viewModel.providerStatuses.value.size)
    }

    @Test
    fun test_executeDiagnosticPing_withoutOrchestrator_updatesLatencyAndLogs() = runTest(testDispatcher) {
        val viewModel = QuantumAiCoreViewModel()

        viewModel.executeDiagnosticPing(ProviderType.LOCAL)
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue("Local latency should be in range [10, 15]", viewModel.localLatencyMs.value in 10..15)
        assertTrue(viewModel.neuralLogs.value.first().contains("[DIAG] Ping response from LOCAL"))

        viewModel.executeDiagnosticPing(ProviderType.ON_DEVICE)
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue("On-device latency should be in range [42, 55]", viewModel.onDeviceLatencyMs.value in 42..55)
        assertTrue(viewModel.neuralLogs.value.first().contains("[DIAG] Ping response from ON_DEVICE"))

        viewModel.executeDiagnosticPing(ProviderType.CLOUD)
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue("Cloud latency should be in range [130, 160]", viewModel.cloudLatencyMs.value in 130..160)
        assertTrue(viewModel.neuralLogs.value.first().contains("[DIAG] Ping response from CLOUD"))
    }

    @Test
    fun test_executeDiagnosticPing_withOrchestrator_measuresLatency() = runTest(testDispatcher) {
        val fakeOrch = FakeAiOrchestrator()
        val viewModel = QuantumAiCoreViewModel(orchestrator = fakeOrch)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.executeDiagnosticPing(ProviderType.LOCAL)
        testDispatcher.scheduler.advanceUntilIdle()

        assertNotNull(fakeOrch.lastRequest)
        assertEquals("DIAGNOSTIC_PING", fakeOrch.lastRequest!!.inputContent)
        assertTrue("Local latency should be >= 8ms", viewModel.localLatencyMs.value >= 8)
        assertTrue(viewModel.neuralLogs.value.first().contains("[DIAG] Ping response from LOCAL"))
    }

    @Test
    fun test_executeDiagnosticPing_withOrchestratorFailure_updatesToFallbackErrorLatency() = runTest(testDispatcher) {
        val fakeOrch = FakeAiOrchestrator(shouldThrowOnProcess = true)
        val viewModel = QuantumAiCoreViewModel(orchestrator = fakeOrch)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.executeDiagnosticPing(ProviderType.CLOUD)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(999, viewModel.cloudLatencyMs.value)
        assertTrue(viewModel.neuralLogs.value.first().contains("[DIAG] Ping response from CLOUD: 999ms"))
    }
}
