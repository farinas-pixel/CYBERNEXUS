package com.cybernexus.ai.domain.ai.model

/**
 * High-level outcome status for AI processing.
 */
enum class AiResponseStatus {
    /**
     * Processing completed successfully.
     */
    SUCCESS,

    /**
     * Selected provider or all candidate providers were unavailable.
     */
    UNAVAILABLE,

    /**
     * Request rejected by privacy firewall (e.g. cloud egress attempted on StrictlyLocal payload).
     */
    PRIVACY_RESTRICTED,

    /**
     * Processing failed during model inference or rule execution.
     */
    FAILED,

    /**
     * Processing was cancelled before completion.
     */
    CANCELLED
}

/**
 * Strongly typed AI execution response contract.
 */
data class AiResponse(
    val requestId: String,
    val provider: ProviderType,
    val status: AiResponseStatus,
    val resultContent: String?,
    val confidenceScore: Float = 1.0f,
    val executionLatencyMs: Long = 0L,
    val fallbackOccurred: Boolean = false,
    val fallbackChain: List<ProviderType> = emptyList(),
    val error: AiError? = null,
    val metadata: Map<String, String> = emptyMap()
)
