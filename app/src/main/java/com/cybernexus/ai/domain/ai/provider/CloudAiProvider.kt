package com.cybernexus.ai.domain.ai.provider

/**
 * Specialized contract for Cloud AI Providers (e.g. Google Gemini Cloud models).
 */
interface CloudAiProvider : AiProvider {
    val modelName: String
    val isAppCheckVerified: Boolean
    suspend fun testConnection(): Boolean

    /**
     * Minimal live-inference verification path that sends a harmless test prompt
     * and receives an actual model response over the network.
     */
    suspend fun verifyLiveInference(testPrompt: String = "CYBERNEXUS security ping. Respond with PONG."): Result<String>
}
