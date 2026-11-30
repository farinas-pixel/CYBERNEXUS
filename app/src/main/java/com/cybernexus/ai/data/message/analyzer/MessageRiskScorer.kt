package com.cybernexus.ai.data.message.analyzer

import com.cybernexus.ai.domain.message.model.MessageFinding
import com.cybernexus.ai.domain.message.model.MessageFindingSeverity
import com.cybernexus.ai.domain.message.model.MessageRiskAssessment
import com.cybernexus.ai.domain.message.model.MessageRiskLevel
import com.cybernexus.ai.domain.message.model.MessageThreatCategory

/**
 * Deterministic multi-signal risk scorer for message intelligence.
 * Enforces false-positive resistance for authentic transactional/OTP communications,
 * while guaranteeing critical threat detection floors.
 */
class MessageRiskScorer {

    fun calculateRisk(
        findings: List<MessageFinding>,
        positiveIndicators: List<String>,
        threatCategories: Set<MessageThreatCategory>
    ): MessageRiskAssessment {
        if (findings.isEmpty()) {
            return MessageRiskAssessment(
                score = 0,
                level = MessageRiskLevel.LOW,
                summary = "Safe communication. No suspicious threat vectors, smishing pretexts, or credential extraction patterns identified.",
                recommendedAction = "Standard message. No defensive action required.",
                findings = emptyList(),
                positiveIndicators = positiveIndicators,
                threatCategoriesDetected = emptySet()
            )
        }

        // 1. Calculate raw score from findings
        var rawScore = findings.sumOf { it.riskContribution }

        // 2. Multi-finding amplification (compound attacks are significantly riskier)
        if (findings.size >= 3) {
            rawScore += 15
        } else if (findings.size >= 2) {
            rawScore += 10
        }

        // 3. Apply positive indicator deductions (false positive resistance)
        if (positiveIndicators.isNotEmpty()) {
            val deduction = positiveIndicators.size * 25
            rawScore = (rawScore - deduction).coerceAtLeast(0)
        }

        // 4. Floor guarantee for high-severity threats:
        // Critical threats (e.g. OTP harvesting, UPI PIN scams) MUST remain in Critical tier (>= 80)
        // High threats MUST remain in High tier (>= 60)
        val hasCritical = findings.any { it.severity == MessageFindingSeverity.CRITICAL }
        val hasHigh = findings.any { it.severity == MessageFindingSeverity.HIGH }

        val finalScore = when {
            hasCritical -> rawScore.coerceIn(80, 100)
            hasHigh -> rawScore.coerceIn(60, 100)
            else -> rawScore.coerceIn(0, 100)
        }

        val level = MessageRiskLevel.fromScore(finalScore)

        // 5. Synthesize explainable summary and recommended action
        val summary = generateSummary(level, threatCategories, findings)
        val recommendedAction = generateRecommendedAction(level, threatCategories)

        return MessageRiskAssessment(
            score = finalScore,
            level = level,
            summary = summary,
            recommendedAction = recommendedAction,
            findings = findings,
            positiveIndicators = positiveIndicators,
            threatCategoriesDetected = threatCategories
        )
    }

    private fun generateSummary(
        level: MessageRiskLevel,
        categories: Set<MessageThreatCategory>,
        findings: List<MessageFinding>
    ): String {
        return when (level) {
            MessageRiskLevel.CRITICAL -> {
                val primaryThreat = categories.firstOrNull()?.title ?: "Critical Exploit"
                "CRITICAL THREAT DETECTED: High-confidence fraud attempt identified ($primaryThreat). Immediate exploitation risk."
            }
            MessageRiskLevel.HIGH -> {
                val categoryTitles = categories.take(2).joinToString(" and ") { it.title }
                "HIGH RISK DETECTED: Deceptive patterns identified ($categoryTitles). Strong smishing indicators."
            }
            MessageRiskLevel.MEDIUM -> {
                "SUSPICIOUS MESSAGE: Coercive urgency or unverified links detected. Exercise caution before responding or clicking."
            }
            MessageRiskLevel.GUARDED -> {
                "GUARDED: Minor anomalies detected, though no active exploitation triggers found."
            }
            MessageRiskLevel.LOW -> {
                "LOW RISK: Standard message structure. Authentic verification indicators recognized."
            }
        }
    }

    private fun generateRecommendedAction(
        level: MessageRiskLevel,
        categories: Set<MessageThreatCategory>
    ): String {
        return when (level) {
            MessageRiskLevel.CRITICAL -> {
                if (categories.contains(MessageThreatCategory.FAKE_OTP) || categories.contains(MessageThreatCategory.UPI_FRAUD)) {
                    "DO NOT share any OTP, do NOT enter your UPI PIN, and do NOT click any links. Block and report this sender immediately."
                } else {
                    "DO NOT interact with this message, click links, or send funds. Delete the message and block the sender."
                }
            }
            MessageRiskLevel.HIGH -> {
                "Do not click embedded links or call provided numbers. Independently verify with the organization via official contacts."
            }
            MessageRiskLevel.MEDIUM -> {
                "Proceed with caution. Do not forward credentials or download attachments from this source."
            }
            MessageRiskLevel.GUARDED -> {
                "Review message details carefully before taking any requested actions."
            }
            MessageRiskLevel.LOW -> {
                "No defensive action required. Communication aligns with authentic standards."
            }
        }
    }
}
