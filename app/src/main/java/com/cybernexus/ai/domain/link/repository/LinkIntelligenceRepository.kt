package com.cybernexus.ai.domain.link.repository

import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult

/**
 * Repository interface for link intelligence and threat analysis.
 */
interface LinkIntelligenceRepository {

    /**
     * Executes end-to-end link analysis:
     * 1. URL parsing & normalization
     * 2. Deterministic structure & phishing heuristics
     * 3. Safe redirect trajectory inspection
     * 4. Domain intelligence & certificate scrutiny
     * 5. Supplementary Hybrid AI synthesis via [AiOrchestrator]
     */
    suspend fun analyzeLink(
        rawUrl: String,
        deepScanEnabled: Boolean = true,
        sslValidationEnabled: Boolean = true,
        redirectUnpackingEnabled: Boolean = true,
        processingPreference: ProcessingPreference = ProcessingPreference.HYBRID_AUTO
    ): LinkAnalysisResult
}
