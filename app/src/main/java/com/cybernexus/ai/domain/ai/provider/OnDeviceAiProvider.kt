package com.cybernexus.ai.domain.ai.provider

/**
 * Readiness states for On-Device system AI models.
 */
enum class OnDeviceModelReadiness {
    AVAILABLE,       // Gemini Nano / AICore is resident in memory and ready
    DOWNLOADING,     // Model package is actively downloading via system service
    DOWNLOADABLE,    // Hardware SoC supports model, but requires system trigger
    NOT_SUPPORTED    // Hardware SoC, NPU, or Android version is incompatible
}

/**
 * Specialized contract for On-Device AI Providers (e.g. Gemini Nano via Android AICore).
 */
interface OnDeviceAiProvider : AiProvider {
    suspend fun checkModelReadiness(): OnDeviceModelReadiness
    suspend fun triggerModelDownload(): Boolean
}
