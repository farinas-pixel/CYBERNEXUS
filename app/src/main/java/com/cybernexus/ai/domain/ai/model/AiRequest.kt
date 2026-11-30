package com.cybernexus.ai.domain.ai.model

import java.util.UUID

/**
 * Strongly typed AI execution request contract.
 * Carries all parameters, preferences, and privacy classifications required
 * for secure routing across local, on-device, and cloud engines.
 */
data class AiRequest(
    val id: String = UUID.randomUUID().toString(),
    val taskCategory: AiTaskCategory,
    val inputContent: String,
    val processingPreference: ProcessingPreference = ProcessingPreference.HYBRID_AUTO,
    val privacyClassification: PrivacyClassification = PrivacyClassification.SENSITIVE,
    val context: Map<String, Any> = emptyMap(),
    val metadata: Map<String, String> = emptyMap(),
    val timeoutMs: Long = 15_000L
)
