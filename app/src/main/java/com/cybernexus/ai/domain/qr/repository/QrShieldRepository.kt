package com.cybernexus.ai.domain.qr.repository

import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.qr.model.QrAnalysisResult

/**
 * Repository interface for QR Shield quishing detection and embedded payload defense.
 */
interface QrShieldRepository {

    /**
     * Executes end-to-end QR payload inspection:
     * 1. Safe parsing & scheme normalization (zero auto-execution)
     * 2. Recursive Link Intelligence analysis on embedded HTTP/HTTPS URLs
     * 3. Deterministic heuristic threat evaluation across 12 QR threat categories
     * 4. Multi-signal risk scoring (0-100) with tier bounds
     * 5. Strict privacy quarantine for Wi-Fi credentials, private contacts, and payments
     * 6. Supplementary Hybrid AI synthesis via [AiOrchestrator]
     */
    suspend fun analyzeQrPayload(
        payload: String,
        processingPreference: ProcessingPreference = ProcessingPreference.HYBRID_AUTO
    ): QrAnalysisResult
}
