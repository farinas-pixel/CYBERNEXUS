package com.cybernexus.ai.domain.link.usecase

import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult
import com.cybernexus.ai.domain.link.repository.LinkIntelligenceRepository

/**
 * Use case coordinating link analysis for presentation and background inspection.
 */
class AnalyzeLinkUseCase(
    private val repository: LinkIntelligenceRepository
) {
    suspend operator fun invoke(
        rawUrl: String,
        deepScanEnabled: Boolean = true,
        sslValidationEnabled: Boolean = true,
        redirectUnpackingEnabled: Boolean = true,
        processingPreference: ProcessingPreference = ProcessingPreference.HYBRID_AUTO
    ): LinkAnalysisResult {
        return repository.analyzeLink(
            rawUrl = rawUrl,
            deepScanEnabled = deepScanEnabled,
            sslValidationEnabled = sslValidationEnabled,
            redirectUnpackingEnabled = redirectUnpackingEnabled,
            processingPreference = processingPreference
        )
    }
}
