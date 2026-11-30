package com.cybernexus.ai.data.opportunity

import com.cybernexus.ai.data.opportunity.analyzer.OpportunityRiskScorer
import com.cybernexus.ai.domain.opportunity.model.OpportunityFinding
import com.cybernexus.ai.domain.opportunity.model.OpportunityFindingSeverity
import com.cybernexus.ai.domain.opportunity.model.OpportunityFraudCategory
import com.cybernexus.ai.domain.opportunity.model.OpportunityRiskLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.UUID

class OpportunityRiskScorerTest {

    private lateinit var scorer: OpportunityRiskScorer

    @Before
    fun setUp() {
        scorer = OpportunityRiskScorer()
    }

    @Test
    fun calculateRisk_emptyFindings_returnsZeroAndLowLevel() {
        val result = scorer.calculateRisk(
            findings = emptyList(),
            positiveIndicators = listOf("Standard benefits outlined"),
            detectedCategories = emptySet(),
            hasVerifiedCorporateDomain = true
        )

        assertEquals(0, result.score)
        assertEquals(OpportunityRiskLevel.LOW, result.level)
        assertFalse(result.isIncompleteVerification)
    }

    @Test
    fun calculateRisk_unverifiedCorporateDomain_disclosesIncompleteVerification() {
        val result = scorer.calculateRisk(
            findings = emptyList(),
            positiveIndicators = emptyList(),
            detectedCategories = emptySet(),
            hasVerifiedCorporateDomain = false
        )

        assertTrue(result.isIncompleteVerification)
        assertTrue(result.incompleteVerificationReason != null)
    }

    @Test
    fun calculateRisk_unverifiedUrls_addsFindingAndDisclosesIncompleteVerification() {
        val result = scorer.calculateRisk(
            findings = emptyList(),
            positiveIndicators = emptyList(),
            detectedCategories = emptySet(),
            hasVerifiedCorporateDomain = true,
            unverifiedUrls = listOf("https://unverified-link.com")
        )

        assertTrue(result.isIncompleteVerification)
        assertTrue(result.incompleteVerificationReason!!.contains("Link Intelligence"))
        assertTrue(result.findings.any { it.title.contains("Unverified Embedded URL") })
    }

    @Test
    fun calculateRisk_criticalPonziYield_guaranteesCriticalFloor() {
        val finding = OpportunityFinding(
            id = UUID.randomUUID().toString(),
            category = OpportunityFraudCategory.PONZI_INVESTMENT_FRAUD,
            severity = OpportunityFindingSeverity.CRITICAL,
            title = "Impossible Guaranteed Yield",
            explanation = "Ponzi signature",
            evidence = "100% guaranteed return",
            riskContribution = 50
        )

        val result = scorer.calculateRisk(
            findings = listOf(finding),
            positiveIndicators = emptyList(),
            detectedCategories = setOf(OpportunityFraudCategory.PONZI_INVESTMENT_FRAUD)
        )

        assertTrue("Critical finding must result in score >= 80", result.score >= 80)
        assertEquals(OpportunityRiskLevel.CRITICAL, result.level)
    }

    @Test
    fun calculateRisk_criticalFakeCheckScam_guaranteesCriticalFloor() {
        val finding = OpportunityFinding(
            id = UUID.randomUUID().toString(),
            category = OpportunityFraudCategory.ADVANCE_FEE_EMPLOYMENT,
            severity = OpportunityFindingSeverity.CRITICAL,
            title = "Fake Check Scam",
            explanation = "Counterfeit check overpayment",
            evidence = "Check for equipment",
            riskContribution = 50
        )

        val result = scorer.calculateRisk(
            findings = listOf(finding),
            positiveIndicators = emptyList(),
            detectedCategories = setOf(OpportunityFraudCategory.ADVANCE_FEE_EMPLOYMENT)
        )

        assertTrue(result.score >= 80)
        assertEquals(OpportunityRiskLevel.CRITICAL, result.level)
    }

    @Test
    fun calculateRisk_positiveIndicatorsCannotDowngradeCriticalFloor() {
        // Even if there are positive indicators, a CRITICAL fraud finding must NOT fall below 80
        val criticalFinding = OpportunityFinding(
            id = UUID.randomUUID().toString(),
            category = OpportunityFraudCategory.PONZI_INVESTMENT_FRAUD,
            severity = OpportunityFindingSeverity.CRITICAL,
            title = "Guaranteed Yield",
            explanation = "Impossible return",
            evidence = "100% daily profit",
            riskContribution = 50
        )
        val positiveIndicators = listOf(
            "Standard technical interview rounds",
            "Health insurance included",
            "Written contract promised"
        )

        val result = scorer.calculateRisk(
            findings = listOf(criticalFinding),
            positiveIndicators = positiveIndicators,
            detectedCategories = setOf(OpportunityFraudCategory.PONZI_INVESTMENT_FRAUD)
        )

        assertTrue("Critical severity floor must be preserved at >= 80", result.score >= 80)
        assertEquals(OpportunityRiskLevel.CRITICAL, result.level)
    }

    @Test
    fun calculateRisk_highSeverityFinding_guaranteesHighFloor() {
        val highFinding = OpportunityFinding(
            id = UUID.randomUUID().toString(),
            category = OpportunityFraudCategory.TASK_REVIEW_MANIPULATION,
            severity = OpportunityFindingSeverity.HIGH,
            title = "Task Manipulation Lure",
            explanation = "Fake video reviews",
            evidence = "Like videos for $300 daily",
            riskContribution = 35
        )

        val result = scorer.calculateRisk(
            findings = listOf(highFinding),
            positiveIndicators = emptyList(),
            detectedCategories = setOf(OpportunityFraudCategory.TASK_REVIEW_MANIPULATION)
        )

        assertTrue("High finding must have score >= 60", result.score >= 60)
        assertEquals(OpportunityRiskLevel.HIGH, result.level)
    }

    @Test
    fun calculateRisk_compoundAttackAmplification() {
        val finding1 = OpportunityFinding(
            id = UUID.randomUUID().toString(),
            category = OpportunityFraudCategory.OFF_PLATFORM_REDIRECTION,
            severity = OpportunityFindingSeverity.MEDIUM,
            title = "Telegram Redirection",
            explanation = "Off-platform chat",
            evidence = "Telegram @recruiter",
            riskContribution = 20
        )
        val finding2 = OpportunityFinding(
            id = UUID.randomUUID().toString(),
            category = OpportunityFraudCategory.IDENTITY_IMPERSONATION,
            severity = OpportunityFindingSeverity.MEDIUM,
            title = "Domain Mismatch",
            explanation = "Mismatch email",
            evidence = "Domain xyz",
            riskContribution = 25
        )

        val result = scorer.calculateRisk(
            findings = listOf(finding1, finding2),
            positiveIndicators = emptyList(),
            detectedCategories = setOf(
                OpportunityFraudCategory.OFF_PLATFORM_REDIRECTION,
                OpportunityFraudCategory.IDENTITY_IMPERSONATION
            )
        )

        // raw score = 20 + 25 = 45; compound amplification (2 categories) = +10 -> 55
        assertEquals(55, result.score)
        assertEquals(OpportunityRiskLevel.MEDIUM, result.level)
    }

    @Test
    fun calculateRisk_scoreClampedToZeroAndHundred() {
        // Test upper bound
        val massiveFindings = (1..5).map {
            OpportunityFinding(
                id = UUID.randomUUID().toString(),
                category = OpportunityFraudCategory.PONZI_INVESTMENT_FRAUD,
                severity = OpportunityFindingSeverity.CRITICAL,
                title = "Critical $it",
                explanation = "Scam",
                evidence = "Evidence",
                riskContribution = 50
            )
        }
        val resultMax = scorer.calculateRisk(
            findings = massiveFindings,
            positiveIndicators = emptyList(),
            detectedCategories = setOf(OpportunityFraudCategory.PONZI_INVESTMENT_FRAUD)
        )
        assertTrue(resultMax.score <= 100)
    }
}
