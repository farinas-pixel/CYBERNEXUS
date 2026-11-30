package com.cybernexus.ai.domain.ai.provider

import com.cybernexus.ai.domain.ai.model.AiRequest
import com.cybernexus.ai.domain.ai.model.AiResponse
import com.cybernexus.ai.domain.ai.model.ProviderCapabilities
import com.cybernexus.ai.domain.ai.model.ProviderStatus
import com.cybernexus.ai.domain.ai.model.ProviderType

/**
 * Unified provider contract for all CYBERNEXUS AI Execution Engines.
 * Decouples core business logic from specific AI SDKs and native runtimes.
 */
interface AiProvider {
    val type: ProviderType
    val name: String
    val capabilities: ProviderCapabilities

    suspend fun getStatus(): ProviderStatus
    suspend fun execute(request: AiRequest): AiResponse
    fun cancel(requestId: String)
}
