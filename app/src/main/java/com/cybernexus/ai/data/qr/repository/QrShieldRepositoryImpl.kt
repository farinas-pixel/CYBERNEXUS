package com.cybernexus.ai.data.qr.repository

import com.cybernexus.ai.core.security.SensitiveDataSanitizer
import com.cybernexus.ai.core.security.SensitiveDataSanitizerImpl
import com.cybernexus.ai.data.qr.analyzer.QrPayloadParser
import com.cybernexus.ai.data.qr.analyzer.QrRiskScorer
import com.cybernexus.ai.data.qr.analyzer.QrThreatPatternMatcher
import com.cybernexus.ai.domain.ai.model.AiRequest
import com.cybernexus.ai.domain.ai.model.AiResponseStatus
import com.cybernexus.ai.domain.ai.model.AiTaskCategory
import com.cybernexus.ai.domain.ai.model.PrivacyClassification
import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.ai.orchestrator.AiOrchestrator
import com.cybernexus.ai.domain.link.model.AiSupplementaryAssessment
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult
import com.cybernexus.ai.domain.link.repository.LinkIntelligenceRepository
import com.cybernexus.ai.domain.qr.model.ParsedQrPayload
import com.cybernexus.ai.domain.qr.model.QrAnalysisResult
import com.cybernexus.ai.domain.qr.model.QrFinding
import com.cybernexus.ai.domain.qr.model.QrFindingSeverity
import com.cybernexus.ai.domain.qr.model.QrPayloadType
import com.cybernexus.ai.domain.qr.model.QrRiskAssessment
import com.cybernexus.ai.domain.qr.model.QrThreatCategory
import com.cybernexus.ai.domain.qr.repository.QrShieldRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Production implementation of [QrShieldRepository].
 * Coordinates zero-execution parsing, recursive Link Intelligence, deterministic heuristic threat pattern
 * matching across 12 threat categories, 0-100 risk scoring, strictly-local privacy quarantine,
 * and supplementary Hybrid AI synthesis.
 */
class QrShieldRepositoryImpl(
    private val orchestrator: AiOrchestrator,
    private val linkRepository: LinkIntelligenceRepository? = null,
    private val payloadParser: QrPayloadParser = QrPayloadParser(),
    private val threatMatcher: QrThreatPatternMatcher = QrThreatPatternMatcher(),
    private val riskScorer: QrRiskScorer = QrRiskScorer(),
    private val sanitizer: SensitiveDataSanitizer = SensitiveDataSanitizerImpl()
) : QrShieldRepository {

    override suspend fun analyzeQrPayload(
        payload: String,
        processingPreference: ProcessingPreference
    ): QrAnalysisResult = withContext(Dispatchers.Default) {
        val trimmed = payload.trim()
        require(trimmed.isNotBlank()) { "Target QR payload cannot be blank." }

        val analysisId = UUID.randomUUID().toString()

        // 1. Safe parsing & scheme normalization (guaranteed zero execution)
        val parsedPayload = payloadParser.parse(trimmed)

        // 2. Recursive Link Intelligence analysis on embedded HTTP/HTTPS URLs
        val urlAnalyses = mutableListOf<LinkAnalysisResult>()
        val failedUrls = mutableListOf<String>()

        if (linkRepository != null && parsedPayload.extractedUrls.isNotEmpty()) {
            for (url in parsedPayload.extractedUrls.take(5)) {
                try {
                    val isShortenerOrRedirect = parsedPayload.payloadType == QrPayloadType.URL_SHORTENER ||
                            url.contains("redirect") || url.contains("link") || url.contains("out")
                    val linkResult = linkRepository.analyzeLink(
                        rawUrl = url,
                        deepScanEnabled = true,
                        sslValidationEnabled = false,
                        redirectUnpackingEnabled = isShortenerOrRedirect,
                        processingPreference = processingPreference
                    )
                    urlAnalyses.add(linkResult)
                } catch (_: Exception) {
                    failedUrls.add(url)
                }
            }
        }

        // 3. Deterministic threat pattern matching across 12 QR threat categories
        val matcherResult = threatMatcher.evaluateThreats(
            parsedPayload = parsedPayload,
            urlAnalyses = urlAnalyses
        )

        val finalFindings = matcherResult.findings.toMutableList()
        val detectedCategories = matcherResult.detectedCategories.toMutableSet()
        val hasUrlFailures = failedUrls.isNotEmpty()

        // Never silently mark an unverified URL as safe
        if (hasUrlFailures) {
            detectedCategories.add(QrThreatCategory.QUISHING)
            finalFindings.add(
                QrFinding(
                    id = UUID.randomUUID().toString(),
                    category = QrThreatCategory.QUISHING,
                    severity = QrFindingSeverity.MEDIUM,
                    title = "Incomplete Link Verification",
                    explanation = "One or more embedded links could not be fully verified by Link Intelligence. Do not assume unverified destinations are safe.",
                    evidence = "Unverified URLs: ${failedUrls.joinToString(", ")}",
                    riskContribution = 20
                )
            )
        }

        // 4. Deterministic multi-signal risk calculation (0-100) with tier bounds
        val deterministicAssessment = riskScorer.calculateRisk(
            findings = finalFindings,
            positiveIndicators = matcherResult.positiveIndicators,
            threatCategories = detectedCategories,
            isIncomplete = hasUrlFailures,
            incompleteReason = if (hasUrlFailures) "URL analysis failed or timed out for: ${failedUrls.joinToString(", ")}" else null
        )

        // 5. Strict privacy quarantine enforcement
        // Wi-Fi passwords, contact information, and payment parameters MUST remain STRICTLY_LOCAL
        val isStrictlyLocalPayloadType = when (parsedPayload.payloadType) {
            QrPayloadType.WIFI,
            QrPayloadType.CONTACT,
            QrPayloadType.UPI_PAYMENT,
            QrPayloadType.CRYPTO -> true
            else -> false
        }

        val securityMeta = sanitizer.classifyPrivacyLevel(trimmed)
        val effectivePrivacy = if (isStrictlyLocalPayloadType ||
            securityMeta.privacyClassification == PrivacyClassification.STRICTLY_LOCAL ||
            securityMeta.containsCredentials ||
            securityMeta.containsFinancialData ||
            securityMeta.containsOtp
        ) {
            PrivacyClassification.STRICTLY_LOCAL
        } else {
            securityMeta.privacyClassification
        }

        // 6. Supplementary Hybrid AI synthesis via AiOrchestrator
        // AI provides explanatory context only; deterministic findings remain authoritative
        val aiAssessment = synthesizeAiVerdict(
            analysisId = analysisId,
            parsedPayload = parsedPayload,
            deterministicAssessment = deterministicAssessment,
            effectivePrivacy = effectivePrivacy,
            processingPreference = processingPreference
        )

        // 7. Assemble immutable result
        QrAnalysisResult(
            id = analysisId,
            parsedPayload = parsedPayload,
            urlAnalyses = urlAnalyses,
            findings = deterministicAssessment.findings,
            riskAssessment = deterministicAssessment,
            aiAssessment = aiAssessment,
            analyzedAtMs = System.currentTimeMillis()
        )
    }

    private suspend fun synthesizeAiVerdict(
        analysisId: String,
        parsedPayload: ParsedQrPayload,
        deterministicAssessment: QrRiskAssessment,
        effectivePrivacy: PrivacyClassification,
        processingPreference: ProcessingPreference
    ): AiSupplementaryAssessment? {
        val sanitizedContent = buildSanitizedPayloadSummary(parsedPayload)
        val topFindings = deterministicAssessment.findings.take(3).joinToString("; ") { "${it.category.title}: ${it.title}" }

        val promptPayload = """
            QR Payload Type: ${parsedPayload.payloadType.displayName}
            Deterministic Score: ${deterministicAssessment.score}/100 (${deterministicAssessment.level.displayName})
            Summary: ${deterministicAssessment.summary}
            Identified Threat Vectors: ${if (topFindings.isBlank()) "None" else topFindings}
            Payload Details: $sanitizedContent
        """.trimIndent()

        val aiRequest = AiRequest(
            id = analysisId,
            taskCategory = AiTaskCategory.QR,
            inputContent = promptPayload,
            processingPreference = processingPreference,
            privacyClassification = effectivePrivacy,
            context = mapOf(
                "score" to deterministicAssessment.score.toString(),
                "level" to deterministicAssessment.level.name,
                "payloadType" to parsedPayload.payloadType.name,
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

    private fun buildSanitizedPayloadSummary(parsed: ParsedQrPayload): String {
        return when (parsed.payloadType) {
            QrPayloadType.WIFI -> {
                val wifi = parsed.wifiDetails
                "Wi-Fi SSID: ${wifi?.ssid ?: "N/A"}, Security: ${wifi?.encryptionType ?: "N/A"}, Password: [REDACTED_LOCAL_CREDENTIAL]"
            }
            QrPayloadType.CONTACT -> {
                val contact = parsed.contactDetails
                "Contact Name: ${contact?.name ?: "N/A"}, Organization: ${contact?.organization ?: "N/A"}, Phone/Email: [REDACTED_PII], URLs: ${contact?.urls?.joinToString(", ") ?: "None"}"
            }
            QrPayloadType.UPI_PAYMENT -> {
                val upi = parsed.upiDetails
                "UPI Payee VPA: [REDACTED_FINANCIAL_VPA], Amount: ${upi?.amount ?: 0.0} ${upi?.currency ?: "INR"}, Note: ${sanitizer.sanitizePayload(upi?.transactionNote ?: "N/A")}"
            }
            QrPayloadType.CRYPTO -> {
                val crypto = parsed.cryptoDetails
                "Cryptocurrency: ${crypto?.cryptocurrency ?: "N/A"}, Address: [REDACTED_CRYPTO_ADDRESS], Amount: ${crypto?.amount ?: "N/A"}"
            }
            QrPayloadType.SMS -> {
                val sms = parsed.smsDetails
                "SMS Recipient: ${sanitizer.sanitizePayload(sms?.recipient ?: "")}, Body: ${sanitizer.sanitizePayload(sms?.body ?: "N/A")}"
            }
            QrPayloadType.TELEPHONY -> {
                val tel = parsed.telephonyDetails
                "Telephony Dial Target: ${sanitizer.sanitizePayload(tel?.phoneNumber ?: "")}"
            }
            else -> sanitizer.sanitizePayload(parsed.normalizedContent)
        }
    }
}
