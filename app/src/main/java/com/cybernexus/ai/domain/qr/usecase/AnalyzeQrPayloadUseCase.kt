package com.cybernexus.ai.domain.qr.usecase

import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.qr.model.QrAnalysisResult
import com.cybernexus.ai.domain.qr.repository.QrShieldRepository

/**
 * UseCase encapsulating QR payload inspection and quishing defense.
 * Decoupled from Android UI and suitable for background triggers or future voice assistant integration.
 */
class AnalyzeQrPayloadUseCase(
    private val repository: QrShieldRepository
) {
    suspend operator fun invoke(
        payload: String,
        processingPreference: ProcessingPreference = ProcessingPreference.HYBRID_AUTO
    ): QrAnalysisResult {
        return repository.analyzeQrPayload(payload, processingPreference)
    }
}
