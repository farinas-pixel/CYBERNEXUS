package com.cybernexus.ai.domain.ai.orchestrator

import com.cybernexus.ai.domain.ai.model.AiRequest
import com.cybernexus.ai.domain.ai.model.AiResponse
import com.cybernexus.ai.domain.ai.model.ProviderStatus
import com.cybernexus.ai.domain.ai.model.ProviderType
import com.cybernexus.ai.domain.ai.provider.AiProvider

/**
 * Primary multi-tier AI Orchestrator contract for CYBERNEXUS AI.
 * Coordinates request routing across local heuristics, on-device AI, and cloud intelligence,
 * enforcing privacy boundaries, availability checks, and automatic multi-tier fallback.
 */
interface AiOrchestrator {
    fun getProvider(type: ProviderType): AiProvider?
    fun getAllProviders(): List<AiProvider>
    suspend fun checkProviderStatuses(): Map<ProviderType, ProviderStatus>
    suspend fun process(request: AiRequest): AiResponse
    fun cancelRequest(requestId: String)
}
