package com.cybernexus.ai.data.link.repository

import com.cybernexus.ai.core.security.NexusLogger
import com.cybernexus.ai.core.security.SensitiveDataSanitizer
import com.cybernexus.ai.core.security.SensitiveDataSanitizerImpl
import com.cybernexus.ai.data.link.analyzer.DomainIntelligenceAnalyzer
import com.cybernexus.ai.data.link.analyzer.PhishingScorer
import com.cybernexus.ai.data.link.analyzer.SafeRedirectAnalyzer
import com.cybernexus.ai.data.link.analyzer.UrlNormalizer
import com.cybernexus.ai.data.link.analyzer.UrlStructureAnalyzer
import com.cybernexus.ai.domain.ai.model.AiRequest
import com.cybernexus.ai.domain.ai.model.AiResponseStatus
import com.cybernexus.ai.domain.ai.model.AiTaskCategory
import com.cybernexus.ai.domain.ai.model.PrivacyClassification
import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.ai.orchestrator.AiOrchestrator
import com.cybernexus.ai.domain.link.model.AiSupplementaryAssessment
import com.cybernexus.ai.domain.link.model.DomainIntelligenceResult
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult
import com.cybernexus.ai.domain.link.model.NormalizedUrl
import com.cybernexus.ai.domain.link.model.RedirectAnalysisResult
import com.cybernexus.ai.domain.link.model.UrlFinding
import com.cybernexus.ai.domain.link.repository.LinkIntelligenceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Production implementation of [LinkIntelligenceRepository].
 * Fuses deterministic heuristic analysis, safe redirect evaluation, domain telemetry,
 * and Hybrid AI Orchestrator synthesis with strict privacy and security boundaries.
 */
class LinkIntelligenceRepositoryImpl(
    private val orchestrator: AiOrchestrator,
    private val sanitizer: SensitiveDataSanitizer = SensitiveDataSanitizerImpl(),
    private val redirectAnalyzer: SafeRedirectAnalyzer = SafeRedirectAnalyzer(),
    private val domainAnalyzer: DomainIntelligenceAnalyzer = DomainIntelligenceAnalyzer()
) : LinkIntelligenceRepository {

    companion object {
        private const val TAG = "LinkIntelRepo"
    }

    override suspend fun analyzeLink(
        rawUrl: String,
        deepScanEnabled: Boolean,
        sslValidationEnabled: Boolean,
        redirectUnpackingEnabled: Boolean,
        processingPreference: ProcessingPreference
    ): LinkAnalysisResult = withContext(Dispatchers.Default) {
        val analysisId = UUID.randomUUID().toString()
        val startTime = System.currentTimeMillis()

        NexusLogger.i(TAG, "Initiating link analysis [${analysisId}] for URL input")

        // 1. Parsing & Normalization
        val normalizedUrl = UrlNormalizer.normalize(rawUrl)

        // 2. Deterministic Structure & Phishing Inspection
        val structureFindings: List<UrlFinding> = if (deepScanEnabled) {
            UrlStructureAnalyzer.analyze(normalizedUrl)
        } else {
            emptyList()
        }

        // 3. Safe Redirect Trajectory Inspection
        val redirectAnalysis: RedirectAnalysisResult? = if (redirectUnpackingEnabled) {
            redirectAnalyzer.analyze(normalizedUrl)
        } else {
            null
        }

        // 4. Domain Intelligence & TLS Scrutiny
        val domainIntelligence: DomainIntelligenceResult? = if (sslValidationEnabled) {
            domainAnalyzer.analyze(normalizedUrl)
        } else {
            null
        }

        // 5. Deterministic Phishing Risk Scoring
        val riskAssessment = PhishingScorer.evaluate(
            normalizedUrl = normalizedUrl,
            structureFindings = structureFindings,
            redirectAnalysis = redirectAnalysis,
            domainIntelligence = domainIntelligence
        )

        // 6. Hybrid AI Orchestrator Supplementary Assessment
        val aiAssessment = synthesizeAiVerdict(
            analysisId = analysisId,
            normalizedUrl = normalizedUrl,
            riskScore = riskAssessment.score,
            findings = riskAssessment.findings,
            processingPreference = processingPreference
        )

        NexusLogger.i(
            TAG,
            "Completed link analysis [$analysisId] in ${System.currentTimeMillis() - startTime}ms. Verdict: ${riskAssessment.level.displayName} (${riskAssessment.score}/100)"
        )

        LinkAnalysisResult(
            id = analysisId,
            targetUrl = normalizedUrl.fullUrl,
            normalizedUrl = normalizedUrl,
            structureFindings = structureFindings,
            redirectAnalysis = redirectAnalysis,
            domainIntelligence = domainIntelligence,
            riskAssessment = riskAssessment,
            aiAssessment = aiAssessment,
            analyzedAtMs = System.currentTimeMillis()
        )
    }

    private suspend fun synthesizeAiVerdict(
        analysisId: String,
        normalizedUrl: NormalizedUrl,
        riskScore: Int,
        findings: List<UrlFinding>,
        processingPreference: ProcessingPreference
    ): AiSupplementaryAssessment? {
        // Redact any query tokens from URL before passing to AI
        val sanitizedUrl = sanitizer.redactUrlTokens(normalizedUrl.fullUrl)

        // Classify privacy level
        val privacyClassification = if (normalizedUrl.isPrivateOrLoopback || normalizedUrl.hasUserInfo) {
            PrivacyClassification.STRICTLY_LOCAL
        } else {
            sanitizer.classifyPrivacyLevel(normalizedUrl.fullUrl).privacyClassification
        }

        val topFindingsSummary = findings.take(4).joinToString("; ") { "${it.category.title}: ${it.title}" }
        val promptPayload = """
            URL: $sanitizedUrl
            Deterministic Risk Score: $riskScore/100
            Identified Threat Vectors: ${if (topFindingsSummary.isBlank()) "None" else topFindingsSummary}
            IP Host: ${normalizedUrl.isIpAddress}
            Punycode Detected: ${normalizedUrl.hasPunycode}
        """.trimIndent()

        val aiRequest = AiRequest(
            id = analysisId,
            taskCategory = AiTaskCategory.LINK,
            inputContent = promptPayload,
            processingPreference = processingPreference,
            privacyClassification = privacyClassification,
            context = mapOf(
                "riskScore" to riskScore.toString(),
                "findingCount" to findings.size.toString()
            )
        )

        return try {
            val response = orchestrator.process(aiRequest)
            val providerLabel = when (response.provider) {
                com.cybernexus.ai.domain.ai.model.ProviderType.LOCAL -> "Local Heuristics"
                com.cybernexus.ai.domain.ai.model.ProviderType.ON_DEVICE -> "Gemini Nano (On-Device)"
                com.cybernexus.ai.domain.ai.model.ProviderType.CLOUD -> "Gemini Cloud"
            }

            if (response.status == AiResponseStatus.SUCCESS) {
                AiSupplementaryAssessment(
                    provider = providerLabel,
                    status = "SUCCESS",
                    content = response.resultContent,
                    confidenceScore = response.confidenceScore,
                    latencyMs = response.executionLatencyMs
                )
            } else {
                AiSupplementaryAssessment(
                    provider = providerLabel,
                    status = response.status.name,
                    content = response.resultContent ?: response.error?.message,
                    confidenceScore = null,
                    latencyMs = response.executionLatencyMs
                )
            }
        } catch (e: Exception) {
            NexusLogger.w(TAG, "Hybrid AI supplementary interpretation skipped or failed: ${e.message}")
            null
        }
    }
}
