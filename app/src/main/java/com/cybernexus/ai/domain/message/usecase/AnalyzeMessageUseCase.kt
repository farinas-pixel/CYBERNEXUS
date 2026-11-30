package com.cybernexus.ai.domain.message.usecase

import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.message.model.MessageAnalysisResult
import com.cybernexus.ai.domain.message.repository.MessageIntelligenceRepository

/**
 * Clean, decoupled domain use case coordinating message intelligence analysis.
 * Callable by UI ViewModels as well as future voice assistants (e.g. JARVIS Voice Assistant).
 */
class AnalyzeMessageUseCase(
    private val repository: MessageIntelligenceRepository
) {
    suspend operator fun invoke(
        message: String,
        sender: String? = null,
        processingPreference: ProcessingPreference = ProcessingPreference.HYBRID_AUTO
    ): MessageAnalysisResult {
        return repository.analyzeMessage(
            message = message,
            sender = sender,
            processingPreference = processingPreference
        )
    }
}
