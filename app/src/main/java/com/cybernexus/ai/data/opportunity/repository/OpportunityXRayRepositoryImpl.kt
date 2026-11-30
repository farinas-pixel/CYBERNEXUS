package com.cybernexus.ai.data.opportunity.repository

import com.cybernexus.ai.core.security.NexusLogger
import com.cybernexus.ai.core.security.SensitiveDataSanitizer
import com.cybernexus.ai.core.security.SensitiveDataSanitizerImpl
import com.cybernexus.ai.data.opportunity.analyzer.OpportunityFraudPatternMatcher
import com.cybernexus.ai.data.opportunity.analyzer.OpportunityRiskScorer
import com.cybernexus.ai.data.opportunity.analyzer.OpportunityTextExtractor
import com.cybernexus.ai.domain.ai.model.AiRequest
import com.cybernexus.ai.domain.ai.model.AiResponseStatus
import com.cybernexus.ai.domain.ai.model.AiTaskCategory
import com.cybernexus.ai.domain.ai.model.PrivacyClassification
import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.ai.model.ProviderType
import com.cybernexus.ai.domain.ai.orchestrator.AiOrchestrator
import com.cybernexus.ai.domain.link.model.AiSupplementaryAssessment
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult
import com.cybernexus.ai.domain.link.repository.LinkIntelligenceRepository
import com.cybernexus.ai.domain.opportunity.model.OpportunityAnalysisResult
import com.cybernexus.ai.domain.opportunity.model.OpportunityPaymentType
import com.cybernexus.ai.domain.opportunity.model.OpportunityRiskAssessment
import com.cybernexus.ai.domain.opportunity.model.OpportunityRiskLevel
import com.cybernexus.ai.domain.opportunity.repository.OpportunityXRayRepository
import com.cybernexus.ai.domain.qr.model.QrAnalysisResult
import com.cybernexus.ai.domain.qr.repository.QrShieldRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Production implementation of [OpportunityXRayRepository].
 * Coordinates text extraction, recursive Link Intelligence, payment/QR analysis,
 * deterministic fraud pattern recognition, explainable 0-100 risk scoring,
 * strict privacy quarantine, and supplementary Hybrid AI synthesis.
 */
class OpportunityXRayRepositoryImpl(
    private val orchestrator: AiOrchestrator,
    private val linkRepository: LinkIntelligenceRepository? = null,
    private val qrRepository: QrShieldRepository? = null,
    private val textExtractor: OpportunityTextExtractor = OpportunityTextExtractor(),
    private val patternMatcher: OpportunityFraudPatternMatcher = OpportunityFraudPatternMatcher(),
    private val riskScorer: OpportunityRiskScorer = OpportunityRiskScorer(),
    private val sanitizer: SensitiveDataSanitizer = SensitiveDataSanitizerImpl()
) : OpportunityXRayRepository {

    companion object {
        private const val TAG = "OpportunityXRayRepo"
    }

    override suspend fun analyzeOpportunity(
        content: String,
        companyName: String?,
        processingPreference: ProcessingPreference
    ): OpportunityAnalysisResult = withContext(Dispatchers.Default) {
        val analysisId = UUID.randomUUID().toString()
        NexusLogger.i(TAG, "Starting Opportunity X-Ray analysis [${analysisId.take(8)}]...")

        // 1. Structured Text & Entity Extraction
        val extractedData = textExtractor.extract(content, companyName)

        // 2. Recursive Link Intelligence Analysis on extracted URLs (safe, non-opening, bounded)
        val urlAnalyses = mutableListOf<LinkAnalysisResult>()
        val unverifiedUrls = mutableListOf<String>()
        if (linkRepository != null && extractedData.extractedUrls.isNotEmpty()) {
            for (url in extractedData.extractedUrls.take(5)) {
                try {
                    val linkResult = linkRepository.analyzeLink(
                        rawUrl = url,
                        deepScanEnabled = true,
                        sslValidationEnabled = false,
                        redirectUnpackingEnabled = true,
                        processingPreference = processingPreference
                    )
                    urlAnalyses.add(linkResult)
                } catch (e: Exception) {
                    NexusLogger.w(TAG, "Link Intelligence failed or timed out for embedded URL: ${NexusLogger.sanitize(url)}")
                    unverifiedUrls.add(url)
                }
            }
        }

        // 3. Payment & QR Intelligence Analysis (zero execution)
        val qrAnalyses = mutableListOf<QrAnalysisResult>()
        if (qrRepository != null && extractedData.qrOrPaymentPayloads.isNotEmpty()) {
            for (payload in extractedData.qrOrPaymentPayloads.take(3)) {
                try {
                    val qrResult = qrRepository.analyzeQrPayload(
                        payload = payload,
                        processingPreference = processingPreference
                    )
                    qrAnalyses.add(qrResult)
                } catch (e: Exception) {
                    NexusLogger.w(TAG, "QR Shield failed for embedded payload: ${NexusLogger.sanitize(payload)}")
                }
            }
        }

        // 4. Deterministic Fraud Pattern Matching across 6 Deception Vectors
        val matcherResult = patternMatcher.evaluate(
            content = content,
            explicitCompany = companyName,
            extractedData = extractedData,
            urlAnalyses = urlAnalyses,
            qrAnalyses = qrAnalyses
        )

        // 5. Evaluate corporate domain verification status for disclosure
        val hasVerifiedCorporateDomain = extractedData.companyNames.isNotEmpty() &&
                extractedData.recruiterDomains.isNotEmpty() &&
                extractedData.recruiterDomains.any { domain ->
                    OpportunityFraudPatternMatcher.isCorporateDomainCorroborated(
                        extractedData.companyNames.first(),
                        domain
                    )
                }

        // 6. Deterministic 0-100 Multi-Signal Risk Scoring with Inviolable Severity Floors
        val deterministicAssessment = riskScorer.calculateRisk(
            findings = matcherResult.findings,
            positiveIndicators = matcherResult.positiveIndicators,
            detectedCategories = matcherResult.detectedCategories,
            hasVerifiedCorporateDomain = hasVerifiedCorporateDomain,
            unverifiedUrls = unverifiedUrls
        )

        // 7. Strict Privacy Quarantine: Personal candidate credentials, bank details, or crypto private keys
        val securityMeta = sanitizer.classifyPrivacyLevel(content)
        val hasStrictlyLocalPayment = extractedData.paymentDetails.any { it.isQuarantinedAsStrictlyLocal }
        val containsStrictlyLocal = securityMeta.privacyClassification == PrivacyClassification.STRICTLY_LOCAL ||
                hasStrictlyLocalPayment ||
                securityMeta.containsCredentials ||
                securityMeta.containsFinancialData

        val effectivePrivacy = if (containsStrictlyLocal) {
            PrivacyClassification.STRICTLY_LOCAL
        } else {
            securityMeta.privacyClassification
        }

        // 8. Supplementary Hybrid AI Synthesis (Non-blocking, deterministic critical findings never downgraded)
        val aiAssessment = synthesizeAiAssessment(
            analysisId = analysisId,
            content = content,
            companyName = companyName,
            deterministicAssessment = deterministicAssessment,
            effectivePrivacy = effectivePrivacy,
            processingPreference = processingPreference
        )

        NexusLogger.i(
            TAG,
            "Opportunity X-Ray [${analysisId.take(8)}] completed. Score: ${deterministicAssessment.score} (${deterministicAssessment.level.displayName})."
        )

        OpportunityAnalysisResult(
            id = analysisId,
            companyInput = companyName,
            rawContent = content,
            extractedData = extractedData,
            urlAnalyses = urlAnalyses,
            qrAnalyses = qrAnalyses,
            findings = deterministicAssessment.findings,
            riskAssessment = deterministicAssessment,
            aiAssessment = aiAssessment,
            analyzedAtMs = System.currentTimeMillis()
        )
    }

    private suspend fun synthesizeAiAssessment(
        analysisId: String,
        content: String,
        companyName: String?,
        deterministicAssessment: OpportunityRiskAssessment,
        effectivePrivacy: PrivacyClassification,
        processingPreference: ProcessingPreference
    ): AiSupplementaryAssessment? {
        val sanitizedContent = sanitizer.sanitizePayload(content)
        val topFindings = deterministicAssessment.findings.take(3).joinToString("; ") {
            "${it.category.title}: ${it.title}"
        }

        val promptPayload = """
            Claimed Entity: ${companyName ?: "Not Specified / Extracted from Text"}
            Deterministic Score: ${deterministicAssessment.score}/100 (${deterministicAssessment.level.displayName})
            Identified Threat Vectors: ${if (topFindings.isBlank()) "None Detected" else topFindings}
            Opportunity Text: $sanitizedContent
        """.trimIndent()

        val aiRequest = AiRequest(
            id = analysisId,
            taskCategory = AiTaskCategory.OPPORTUNITY,
            inputContent = promptPayload,
            processingPreference = processingPreference,
            privacyClassification = effectivePrivacy,
            context = mapOf(
                "score" to deterministicAssessment.score.toString(),
                "level" to deterministicAssessment.level.name,
                "findingCount" to deterministicAssessment.findings.size.toString(),
                "isCritical" to (deterministicAssessment.level == OpportunityRiskLevel.CRITICAL).toString()
            )
        )

        return try {
            val response = orchestrator.process(aiRequest)
            val providerLabel = when (response.provider) {
                ProviderType.LOCAL -> "Local Heuristics"
                ProviderType.ON_DEVICE -> "Gemini Nano (On-Device)"
                ProviderType.CLOUD -> "Gemini Cloud"
            }

            AiSupplementaryAssessment(
                provider = providerLabel,
                status = if (response.status == AiResponseStatus.SUCCESS) "Verified" else "Fallback / Partial",
                content = response.resultContent,
                confidenceScore = response.confidenceScore,
                latencyMs = response.executionLatencyMs
            )
        } catch (e: Exception) {
            NexusLogger.w(TAG, "Hybrid AI synthesis skipped or failed: ${e.message}. Deterministic findings preserved.")
            null
        }
    }
}
