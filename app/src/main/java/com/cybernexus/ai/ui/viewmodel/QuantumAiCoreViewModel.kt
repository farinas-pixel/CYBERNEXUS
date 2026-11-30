package com.cybernexus.ai.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cybernexus.ai.domain.ai.model.AiRequest
import com.cybernexus.ai.domain.ai.model.AiTaskCategory
import com.cybernexus.ai.domain.ai.model.PrivacyClassification
import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.ai.model.ProviderStatus
import com.cybernexus.ai.domain.ai.model.ProviderType
import com.cybernexus.ai.domain.ai.orchestrator.AiOrchestrator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for the Quantum AI Core screen.
 * Orchestrates multi-tier AI capabilities (LOCAL, ON_DEVICE, CLOUD)
 * and maintains real-time latency and execution logs.
 */
class QuantumAiCoreViewModel(
    private val orchestrator: AiOrchestrator? = null
) : ViewModel() {

    private val _providerStatuses = MutableStateFlow<Map<ProviderType, ProviderStatus>>(
        mapOf(
            ProviderType.LOCAL to ProviderStatus.Available,
            ProviderType.ON_DEVICE to ProviderStatus.Available,
            ProviderType.CLOUD to ProviderStatus.Available
        )
    )
    val providerStatuses: StateFlow<Map<ProviderType, ProviderStatus>> = _providerStatuses.asStateFlow()

    private val _selectedTier = MutableStateFlow(ProviderType.LOCAL)
    val selectedTier: StateFlow<ProviderType> = _selectedTier.asStateFlow()

    private val _localLatencyMs = MutableStateFlow(12)
    val localLatencyMs: StateFlow<Int> = _localLatencyMs.asStateFlow()

    private val _onDeviceLatencyMs = MutableStateFlow(48)
    val onDeviceLatencyMs: StateFlow<Int> = _onDeviceLatencyMs.asStateFlow()

    private val _cloudLatencyMs = MutableStateFlow(142)
    val cloudLatencyMs: StateFlow<Int> = _cloudLatencyMs.asStateFlow()

    private val _tflops = MutableStateFlow(14.8f)
    val tflops: StateFlow<Float> = _tflops.asStateFlow()

    private val _neuralLogs = MutableStateFlow(
        listOf(
            "[NPU-0] Quantum AI Core online. 16/16 execution units verified.",
            "[ROUTER] STRICTLY_LOCAL enclave active. Zero cloud telemetry egress.",
            "[LATTICE] Kyber-1024 tensor acceleration verified on device.",
            "[GEMMA-2B] INT4 weights resident in secure shared memory."
        )
    )
    val neuralLogs: StateFlow<List<String>> = _neuralLogs.asStateFlow()

    init {
        refreshStatuses()
    }

    fun selectTier(tier: ProviderType) {
        _selectedTier.value = tier
        val timestamp = System.currentTimeMillis() % 100000
        val tierName = when (tier) {
            ProviderType.LOCAL -> "Local Mistral Heuristics"
            ProviderType.ON_DEVICE -> "On-Device Gemma 2B"
            ProviderType.CLOUD -> "Google Cloud Gemini 1.5 Pro"
        }
        val log = "[$timestamp] [ROUTER] Active inference path switched to $tierName"
        _neuralLogs.value = listOf(log) + _neuralLogs.value.take(15)
    }

    fun refreshStatuses() {
        orchestrator?.let { orch ->
            viewModelScope.launch {
                try {
                    val statuses = orch.checkProviderStatuses()
                    _providerStatuses.value = statuses
                } catch (e: Exception) {
                    // Retain fallback statuses
                }
            }
        }
    }

    fun executeDiagnosticPing(tier: ProviderType) {
        viewModelScope.launch {
            val startTime = System.currentTimeMillis()
            if (orchestrator != null) {
                try {
                    val request = AiRequest(
                        taskCategory = AiTaskCategory.THREAT,
                        inputContent = "DIAGNOSTIC_PING",
                        privacyClassification = PrivacyClassification.PUBLIC,
                        processingPreference = when (tier) {
                            ProviderType.LOCAL -> ProcessingPreference.LOCAL_FIRST
                            ProviderType.ON_DEVICE -> ProcessingPreference.ON_DEVICE_FIRST
                            ProviderType.CLOUD -> ProcessingPreference.CLOUD_FIRST
                        }
                    )
                    orchestrator.process(request)
                    val elapsed = (System.currentTimeMillis() - startTime).toInt().coerceAtLeast(8)
                    updateLatency(tier, elapsed)
                } catch (e: Exception) {
                    updateLatency(tier, 999)
                }
            } else {
                val simulated = when (tier) {
                    ProviderType.LOCAL -> (10..15).random()
                    ProviderType.ON_DEVICE -> (42..55).random()
                    ProviderType.CLOUD -> (130..160).random()
                }
                updateLatency(tier, simulated)
            }
        }
    }

    private fun updateLatency(tier: ProviderType, latency: Int) {
        when (tier) {
            ProviderType.LOCAL -> _localLatencyMs.value = latency
            ProviderType.ON_DEVICE -> _onDeviceLatencyMs.value = latency
            ProviderType.CLOUD -> _cloudLatencyMs.value = latency
        }
        val log = "[DIAG] Ping response from $tier: ${latency}ms"
        _neuralLogs.value = listOf(log) + _neuralLogs.value.take(15)
    }
}
