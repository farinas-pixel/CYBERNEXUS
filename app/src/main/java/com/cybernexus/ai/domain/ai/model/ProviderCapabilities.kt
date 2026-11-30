package com.cybernexus.ai.domain.ai.model

/**
 * Static and dynamic capabilities exposed by an AI Provider for orchestrator evaluation.
 */
data class ProviderCapabilities(
    val supportedTaskCategories: Set<AiTaskCategory>,
    val allowedPrivacyTiers: Set<PrivacyClassification>,
    val isOfflineCapable: Boolean,
    val supportsStreaming: Boolean = false,
    val maxInputTokens: Int = 4096,
    val estimatedLatencyMs: Long = 100L
)
