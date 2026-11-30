package com.cybernexus.ai.domain.opportunity.repository

import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.opportunity.model.OpportunityAnalysisResult

/**
 * Repository interface governing autonomous recruitment and investment opportunity fraud auditing.
 */
interface OpportunityXRayRepository {

    /**
     * Executes end-to-end Opportunity X-Ray forensic audit:
     * 1. Entity extraction and normalization (company, recruiter, compensation, fees, channels)
     * 2. Recursive Link Intelligence analysis on embedded HTTP/HTTPS URLs
     * 3. Payment and QR Intelligence inspection on UPI, crypto, and payment schemes
     * 4. Multidimensional deterministic fraud pattern matching across 6 deception vectors
     * 5. Multi-signal risk scoring (0-100) with tier bounds and false-positive guardrails
     * 6. Strict privacy boundary enforcement (STRICTLY_LOCAL quarantine for sensitive credentials)
     * 7. Supplementary Hybrid AI synthesis via [com.cybernexus.ai.domain.ai.orchestrator.AiOrchestrator]
     */
    suspend fun analyzeOpportunity(
        content: String,
        companyName: String? = null,
        processingPreference: ProcessingPreference = ProcessingPreference.HYBRID_AUTO
    ): OpportunityAnalysisResult
}
