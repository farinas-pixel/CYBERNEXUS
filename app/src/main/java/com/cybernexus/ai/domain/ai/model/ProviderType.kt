package com.cybernexus.ai.domain.ai.model

/**
 * Categorization of AI execution provider tiers in the CYBERNEXUS Hybrid Architecture.
 */
enum class ProviderType {
    /**
     * Deterministic rule-based offline heuristics (100% offline, API 26+).
     */
    LOCAL,

    /**
     * Gemini Nano / Android AICore system service (on-device NPU/GPU, API 34+).
     */
    ON_DEVICE,

    /**
     * Google Cloud Gemini models (requires network connectivity and App Check).
     */
    CLOUD
}
