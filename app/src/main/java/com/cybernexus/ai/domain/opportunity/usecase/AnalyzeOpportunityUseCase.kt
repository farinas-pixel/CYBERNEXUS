package com.cybernexus.ai.domain.opportunity.usecase

import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.opportunity.model.OpportunityAnalysisResult
import com.cybernexus.ai.domain.opportunity.repository.OpportunityXRayRepository

/**
 * Android UI-independent UseCase for auditing opportunities, job postings, and investment offers.
 * Designed for headless execution by both presentation ViewModels and future AI Assistant agents.
 */
class AnalyzeOpportunityUseCase(
    private val repository: OpportunityXRayRepository
) {

    /**
     * Executes forensic audit on the provided opportunity pitch and claimed company name.
     */
    suspend operator fun invoke(
        content: String,
        companyName: String? = null,
        processingPreference: ProcessingPreference = ProcessingPreference.HYBRID_AUTO
    ): OpportunityAnalysisResult {
        val trimmedContent = content.trim()
        val trimmedCompany = companyName?.trim()?.ifBlank { null }

        require(trimmedContent.isNotBlank() || trimmedCompany != null) {
            "Opportunity content or company name must be provided for forensic analysis."
        }

        return repository.analyzeOpportunity(
            content = trimmedContent,
            companyName = trimmedCompany,
            processingPreference = processingPreference
        )
    }
}
