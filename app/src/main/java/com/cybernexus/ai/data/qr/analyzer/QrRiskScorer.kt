package com.cybernexus.ai.data.qr.analyzer

import com.cybernexus.ai.domain.qr.model.QrFinding
import com.cybernexus.ai.domain.qr.model.QrFindingSeverity
import com.cybernexus.ai.domain.qr.model.QrRiskAssessment
import com.cybernexus.ai.domain.qr.model.QrRiskLevel
import com.cybernexus.ai.domain.qr.model.QrThreatCategory

/**
 * Deterministic multi-signal risk scorer for QR Shield payloads.
 * Maps identified threat patterns and positive indicators to an authoritative 0-100 risk score and tier.
 */
class QrRiskScorer {

    /**
     * Calculates an explainable [QrRiskAssessment].
     */
    fun calculateRisk(
        findings: List<QrFinding>,
        positiveIndicators: List<String>,
        threatCategories: Set<QrThreatCategory>,
        isIncomplete: Boolean = false,
        incompleteReason: String? = null
    ): QrRiskAssessment {
        if (findings.isEmpty()) {
            val summary = if (positiveIndicators.isNotEmpty()) {
                "Verified authentic and benign payload. No threat signatures detected."
            } else {
                "Standard QR payload with zero identified security risks."
            }

            return QrRiskAssessment(
                score = 0,
                level = QrRiskLevel.LOW,
                summary = summary,
                recommendedAction = "Safe to view or copy. Verify external context before granting credentials.",
                findings = emptyList(),
                positiveIndicators = positiveIndicators,
                threatCategoriesDetected = threatCategories,
                isIncomplete = isIncomplete,
                incompleteReason = incompleteReason
            )
        }

        // Deduplicate findings
        val uniqueFindings = findings.distinctBy { "${it.category.name}:${it.title}" }

        // Raw risk accumulation from findings
        var rawScore = uniqueFindings.sumOf { it.riskContribution }

        // Mitigate based on positive indicators (up to 15 points discount, but never below tier floors)
        val mitigation = (positiveIndicators.size * 5).coerceAtMost(15)
        rawScore = (rawScore - mitigation).coerceAtLeast(0)

        val hasCritical = uniqueFindings.any { it.severity == QrFindingSeverity.CRITICAL }
        val hasHigh = uniqueFindings.any { it.severity == QrFindingSeverity.HIGH }
        val hasMedium = uniqueFindings.any { it.severity == QrFindingSeverity.MEDIUM }
        val hasLow = uniqueFindings.any { it.severity == QrFindingSeverity.LOW }

        // Tier enforcement invariants: enforce minimum floor based on highest severity finding,
        // allowing compounding multi-vector threats to escalate appropriately without artificial ceilings.
        val minFloor = when {
            hasCritical -> 80
            hasHigh -> 60
            hasMedium -> 40
            hasLow -> 20
            else -> 0
        }

        val finalScore = rawScore.coerceIn(minFloor, 100)

        val level = QrRiskLevel.fromScore(finalScore)

        val summary = synthesizeSummary(level, uniqueFindings, threatCategories)
        val recommendedAction = synthesizeRecommendedAction(level, threatCategories)

        return QrRiskAssessment(
            score = finalScore,
            level = level,
            summary = summary,
            recommendedAction = recommendedAction,
            findings = uniqueFindings,
            positiveIndicators = positiveIndicators,
            threatCategoriesDetected = threatCategories,
            isIncomplete = isIncomplete,
            incompleteReason = incompleteReason
        )
    }

    private fun synthesizeSummary(
        level: QrRiskLevel,
        findings: List<QrFinding>,
        categories: Set<QrThreatCategory>
    ): String {
        val topCategory = findings.maxByOrNull { it.riskContribution }?.category?.title
            ?: categories.firstOrNull()?.title ?: "Threat Signature"

        return when (level) {
            QrRiskLevel.CRITICAL -> "CRITICAL THREAT: $topCategory detected. High probability of malicious intent, credential theft, or unauthorized device execution."
            QrRiskLevel.HIGH -> "HIGH RISK: Severe security anomalies identified ($topCategory). Payload attempts potentially dangerous external actions."
            QrRiskLevel.MEDIUM -> "MEDIUM RISK: Deceptive or unverified parameters discovered ($topCategory). Caution required."
            QrRiskLevel.GUARDED -> "GUARDED: Minor irregularities identified. Payload should be inspected before dispatch."
            QrRiskLevel.LOW -> "LOW RISK: Payload structure aligns with benign usage. No critical exploits identified."
        }
    }

    private fun synthesizeRecommendedAction(
        level: QrRiskLevel,
        categories: Set<QrThreatCategory>
    ): String {
        return when (level) {
            QrRiskLevel.CRITICAL -> {
                when {
                    categories.contains(QrThreatCategory.MALICIOUS_INTENT) ->
                        "DO NOT EXECUTE. Block intent dispatch immediately. This action attempts to compromise device settings or install unverified packages."
                    categories.contains(QrThreatCategory.PREMIUM_CALL_EXPLOIT) ->
                        "DO NOT DIAL. Malicious USSD or call-forwarding sequence detected (*21*). Dialing will compromise phone lines and SMS 2FA."
                    categories.contains(QrThreatCategory.PAYMENT_HIJACK) ->
                        "DO NOT AUTHORIZE. Reverse payment fraud lure detected. Entering your UPI PIN will transfer funds to the attacker."
                    else ->
                        "DO NOT OPEN OR EXECUTE. Delete or discard this QR code. Destination presents an active cyber threat."
                }
            }
            QrRiskLevel.HIGH ->
                "DO NOT DISPATCH. Confirm the legitimacy of the sender and verify the raw text payload before taking any action."
            QrRiskLevel.MEDIUM ->
                "Inspect details carefully. Avoid entering sensitive passwords, personal tokens, or authorizing unverified payments."
            QrRiskLevel.GUARDED ->
                "Review the parsed payload parameters. Confirm expected destination matches your intended action."
            QrRiskLevel.LOW ->
                "Safe to copy or inspect. Follow standard mobile hygiene when accessing external web services."
        }
    }
}
