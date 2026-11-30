package com.cybernexus.ai.domain.ai.model

/**
 * Routing policy preference specified by the caller or configured globally.
 */
enum class ProcessingPreference {
    /**
     * Prefer deep cloud reasoning; fallback to on-device, then local heuristics.
     */
    CLOUD_FIRST,

    /**
     * Prefer on-device Gemini Nano; fallback to cloud (if privacy allows), then local heuristics.
     */
    ON_DEVICE_FIRST,

    /**
     * Prefer deterministic instant local rules; escalate if ambiguous or requested.
     */
    LOCAL_FIRST,

    /**
     * Dynamic decision based on task complexity, privacy tier, network, and device hardware.
     */
    HYBRID_AUTO
}
