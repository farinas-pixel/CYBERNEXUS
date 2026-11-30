package com.cybernexus.ai.data.message.repository

import com.cybernexus.ai.core.security.SensitiveDataSanitizer
import com.cybernexus.ai.core.security.SensitiveDataSanitizerImpl
import com.cybernexus.ai.data.message.analyzer.LanguageDetector
import com.cybernexus.ai.data.message.analyzer.MessageRiskScorer
import com.cybernexus.ai.data.message.analyzer.MessageTextExtractor
import com.cybernexus.ai.data.message.analyzer.MessageThreatPatternMatcher
import com.cybernexus.ai.domain.ai.model.AiRequest
import com.cybernexus.ai.domain.ai.model.AiResponseStatus
import com.cybernexus.ai.domain.ai.model.AiTaskCategory
import com.cybernexus.ai.domain.ai.model.PrivacyClassification
import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.ai.orchestrator.AiOrchestrator
import com.cybernexus.ai.domain.link.model.AiSupplementaryAssessment
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult
import com.cybernexus.ai.domain.link.repository.LinkIntelligenceRepository
import com.cybernexus.ai.domain.message.model.MessageAnalysisResult
import com.cybernexus.ai.domain.message.model.MessageFinding
import com.cybernexus.ai.domain.message.model.MessageFindingSeverity
import com.cybernexus.ai.domain.message.model.MessageRiskAssessment
import com.cybernexus.ai.domain.message.model.MessageThreatCategory
import com.cybernexus.ai.domain.message.repository.MessageIntelligenceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Production implementation of [MessageIntelligenceRepository].
 * Coordinates text extraction, recursive Link Intelligence, multilingual heuristics,
 * deterministic risk scoring, and privacy-governed Hybrid AI synthesis.
 */
class MessageIntelligenceRepositoryImpl(
    private val orchestrator: AiOrchestrator,
    private val linkRepository: LinkIntelligenceRepository? = null,
    private val textExtractor: MessageTextExtractor = MessageTextExtractor(),
    private val languageDetector: LanguageDetector = LanguageDetector(),
    private val patternMatcher: MessageThreatPatternMatcher = MessageThreatPatternMatcher(),
    private val riskScorer: MessageRiskScorer = MessageRiskScorer(),
    private val sanitizer: SensitiveDataSanitizer = SensitiveDataSanitizerImpl()
) : MessageIntelligenceRepository {

    override suspend fun analyzeMessage(
        message: String,
        sender: String?,
        processingPreference: ProcessingPreference
    ): MessageAnalysisResult = withContext(Dispatchers.Default) {
        val analysisId = UUID.randomUUID().toString()

        // 1. Extract embedded URLs from message body
        val extractedUrls = textExtractor.extractUrls(message)

        // 2. Perform Link Intelligence inspection on extracted URLs (safely bounded)
        val urlAnalyses = mutableListOf<LinkAnalysisResult>()
        if (linkRepository != null && extractedUrls.isNotEmpty()) {
            for (url in extractedUrls.take(3)) {
                try {
                    val linkResult = linkRepository.analyzeLink(
                        rawUrl = url,
                        deepScanEnabled = false,
                        sslValidationEnabled = false,
                        redirectUnpackingEnabled = false,
                        processingPreference = processingPreference
                    )
                    urlAnalyses.add(linkResult)
                } catch (_: Exception) {
                    // Failures in network link inspection do not halt message analysis
                }
            }
        }

        // 3. Multilingual detection (English, Tamil script & Tanglish, Spanish, French, Mixed)
        val (detectedLanguage, languageConfidence) = languageDetector.detectLanguage(message)

        // 4. Deterministic threat pattern matching across 13 threat categories
        val matcherResult = patternMatcher.evaluateThreats(
            message = message,
            sender = sender,
            detectedLanguage = detectedLanguage,
            extractedUrls = extractedUrls,
            urlAnalyses = urlAnalyses
        )

        // 5. Deterministic multi-signal risk calculation (with false-positive resistance)
        val deterministicAssessment = riskScorer.calculateRisk(
            findings = matcherResult.findings,
            positiveIndicators = matcherResult.positiveIndicators,
            threatCategories = matcherResult.detectedCategories
        )

        // 6. Privacy boundary evaluation
        val securityMeta = sanitizer.classifyPrivacyLevel(message)
        val containsOtpThreat = matcherResult.detectedCategories.contains(MessageThreatCategory.FAKE_OTP)
        val containsCredentials = securityMeta.containsCredentials || securityMeta.containsOtp

        val effectivePrivacy = if (containsOtpThreat || containsCredentials) {
            PrivacyClassification.STRICTLY_LOCAL
        } else {
            securityMeta.privacyClassification
        }

        // 7. Hybrid AI Supplementary Synthesis (Optional, Non-Blocking, Never overrides Critical Findings)
        val aiAssessment = synthesizeAiVerdict(
            analysisId = analysisId,
            message = message,
            sender = sender,
            deterministicAssessment = deterministicAssessment,
            effectivePrivacy = effectivePrivacy,
            processingPreference = processingPreference
        )

        // 8. Assemble immutable result
        MessageAnalysisResult(
            id = analysisId,
            rawMessage = message,
            sender = sender,
            detectedLanguage = detectedLanguage,
            languageConfidence = languageConfidence,
            extractedUrls = extractedUrls,
            urlAnalyses = urlAnalyses,
            findings = matcherResult.findings,
            riskAssessment = deterministicAssessment,
            aiAssessment = aiAssessment,
            analyzedAtMs = System.currentTimeMillis()
        )
    }

    private suspend fun synthesizeAiVerdict(
        analysisId: String,
        message: String,
        sender: String?,
        deterministicAssessment: MessageRiskAssessment,
        effectivePrivacy: PrivacyClassification,
        processingPreference: ProcessingPreference
    ): AiSupplementaryAssessment? {
        val sanitizedMessage = sanitizer.sanitizePayload(message)
        val topFindings = deterministicAssessment.findings.take(3).joinToString("; ") { "${it.category.title}: ${it.title}" }

        val promptPayload = """
            Sender: ${sender ?: "Unknown / Not Provided"}
            Deterministic Score: ${deterministicAssessment.score}/100 (${deterministicAssessment.level.displayName})
            Identified Vectors: ${if (topFindings.isBlank()) "None" else topFindings}
            Message Text: $sanitizedMessage
        """.trimIndent()

        val aiRequest = AiRequest(
            id = analysisId,
            taskCategory = AiTaskCategory.MESSAGE,
            inputContent = promptPayload,
            processingPreference = processingPreference,
            privacyClassification = effectivePrivacy,
            context = mapOf(
                "score" to deterministicAssessment.score.toString(),
                "level" to deterministicAssessment.level.name,
                "findingCount" to deterministicAssessment.findings.size.toString()
            )
        )

        return try {
            val response = orchestrator.process(aiRequest)
            val providerLabel = when (response.provider) {
                com.cybernexus.ai.domain.ai.model.ProviderType.LOCAL -> "Local Heuristics"
                com.cybernexus.ai.domain.ai.model.ProviderType.ON_DEVICE -> "Gemini Nano (On-Device)"
                com.cybernexus.ai.domain.ai.model.ProviderType.CLOUD -> "Gemini Cloud"
            }

            AiSupplementaryAssessment(
                provider = providerLabel,
                status = if (response.status == AiResponseStatus.SUCCESS) "Verified" else "Fallback / Partial",
                content = response.resultContent,
                confidenceScore = response.confidenceScore,
                latencyMs = response.executionLatencyMs
            )
        } catch (_: Exception) {
            // AI degradation gracefully preserves deterministic security findings
            null
        }
    }
}
