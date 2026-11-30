package com.cybernexus.ai.domain.message.repository

import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.message.model.MessageAnalysisResult

/**
 * Contract for message inspection, fraud pattern detection, and risk synthesis.
 */
interface MessageIntelligenceRepository {

    /**
     * Executes end-to-end message threat analysis:
     * 1. URL extraction and recursive Link Intelligence evaluation
     * 2. Multilingual detection (English, Tamil, Spanish, French, Mixed)
     * 3. Deterministic pattern matching across 13 threat categories
     * 4. Multi-signal risk scoring and explainable finding synthesis
     * 5. Supplementary Hybrid AI reasoning via [AiOrchestrator]
     *
     * @param message Raw message body text provided by user or share intent
     * @param sender Optional sender ID, phone number, or alphanumeric shortcode
     * @param processingPreference AI orchestration priority
     */
    suspend fun analyzeMessage(
        message: String,
        sender: String? = null,
        processingPreference: ProcessingPreference = ProcessingPreference.HYBRID_AUTO
    ): MessageAnalysisResult
}
