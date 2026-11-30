package com.cybernexus.ai.domain.ai.model

/**
 * Detailed operational and readiness status of an AI Provider.
 */
sealed interface ProviderStatus {
    /**
     * Provider is fully initialized, supported, and ready to process requests.
     */
    data object Available : ProviderStatus

    /**
     * Provider is temporarily unavailable (e.g. offline, rate-limited, system busy).
     */
    data class Unavailable(val reason: String) : ProviderStatus

    /**
     * Provider is unsupported on the current device (e.g. API level below 34 for AICore).
     */
    data class Unsupported(val reason: String) : ProviderStatus

    /**
     * Provider is not configured (e.g. missing API key, credentials, or model download).
     */
    data class NotConfigured(val reason: String) : ProviderStatus

    /**
     * Provider has been explicitly disabled by user settings or policy.
     */
    data class Disabled(val reason: String) : ProviderStatus

    /**
     * Provider encountered an unrecoverable initialization or runtime error.
     */
    data class Error(val message: String, val cause: Throwable? = null) : ProviderStatus

    val isReady: Boolean
        get() = this is Available
}
