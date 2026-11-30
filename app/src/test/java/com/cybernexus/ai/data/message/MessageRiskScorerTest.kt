package com.cybernexus.ai.data.message

import com.cybernexus.ai.data.message.analyzer.MessageRiskScorer
import com.cybernexus.ai.domain.message.model.MessageFinding
import com.cybernexus.ai.domain.message.model.MessageFindingSeverity
import com.cybernexus.ai.domain.message.model.MessageRiskLevel
import com.cybernexus.ai.domain.message.model.MessageThreatCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class MessageRiskScorerTest {

    private val scorer = MessageRiskScorer()

    @Test
    fun test_emptyFindings_yieldsZeroScoreLowRisk() {
        val assessment = scorer.calculateRisk(
            findings = emptyList(),
            positiveIndicators = emptyList(),
            threatCategories = emptySet()
        )
        assertEquals(0, assessment.score)
        assertEquals(MessageRiskLevel.LOW, assessment.level)
    }

    @Test
    fun test_criticalFinding_guaranteesCriticalFloor() {
        val criticalFinding = MessageFinding(
            id = UUID.randomUUID().toString(),
            category = MessageThreatCategory.FAKE_OTP,
            severity = MessageFindingSeverity.CRITICAL,
            title = "Fake OTP Request",
            explanation = "Soliciting verification codes",
            evidence = "share otp",
            riskContribution = 45
        )

        val assessment = scorer.calculateRisk(
            findings = listOf(criticalFinding),
            positiveIndicators = emptyList(),
            threatCategories = setOf(MessageThreatCategory.FAKE_OTP)
        )

        assertTrue(assessment.score >= 80)
        assertEquals(MessageRiskLevel.CRITICAL, assessment.level)
    }

    @Test
    fun test_highFinding_guaranteesHighFloor() {
        val highFinding = MessageFinding(
            id = UUID.randomUUID().toString(),
            category = MessageThreatCategory.ACCOUNT_SUSPENSION_KYC,
            severity = MessageFindingSeverity.HIGH,
            title = "Fake Suspension",
            explanation = "Account closure threat",
            evidence = "account will be suspended",
            riskContribution = 35
        )

        val assessment = scorer.calculateRisk(
            findings = listOf(highFinding),
            positiveIndicators = emptyList(),
            threatCategories = setOf(MessageThreatCategory.ACCOUNT_SUSPENSION_KYC)
        )

        assertTrue(assessment.score >= 60)
        assertEquals(MessageRiskLevel.HIGH, assessment.level)
    }

    @Test
    fun test_positiveIndicatorsReduceScore_forFalsePositiveResistance() {
        val mediumFinding = MessageFinding(
            id = UUID.randomUUID().toString(),
            category = MessageThreatCategory.URGENT_DEMAND,
            severity = MessageFindingSeverity.MEDIUM,
            title = "Urgency marker",
            explanation = "Prompt action text",
            evidence = "immediately",
            riskContribution = 20
        )

        val assessmentWithIndicators = scorer.calculateRisk(
            findings = listOf(mediumFinding),
            positiveIndicators = listOf("Authentic ledger format", "Legitimate anti-fraud advisory"),
            threatCategories = setOf(MessageThreatCategory.URGENT_DEMAND)
        )

        // Positive indicators deduct points (2 * 25 = 50 deduction), bringing score down to 0
        assertEquals(0, assessmentWithIndicators.score)
        assertEquals(MessageRiskLevel.LOW, assessmentWithIndicators.level)
    }

    @Test
    fun test_scoreCappedAt100() {
        val findings = (1..5).map {
            MessageFinding(
                id = UUID.randomUUID().toString(),
                category = MessageThreatCategory.BANK_IMPERSONATION,
                severity = MessageFindingSeverity.CRITICAL,
                title = "Threat $it",
                explanation = "Exploit $it",
                evidence = "ev",
                riskContribution = 45
            )
        }

        val assessment = scorer.calculateRisk(
            findings = findings,
            positiveIndicators = emptyList(),
            threatCategories = setOf(MessageThreatCategory.BANK_IMPERSONATION)
        )

        assertEquals(100, assessment.score)
        assertEquals(MessageRiskLevel.CRITICAL, assessment.level)
    }
}
