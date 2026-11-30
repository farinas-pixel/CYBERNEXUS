package com.cybernexus.ai.data.qr

import com.cybernexus.ai.data.qr.analyzer.QrRiskScorer
import com.cybernexus.ai.domain.qr.model.QrFinding
import com.cybernexus.ai.domain.qr.model.QrFindingSeverity
import com.cybernexus.ai.domain.qr.model.QrRiskLevel
import com.cybernexus.ai.domain.qr.model.QrThreatCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.UUID

class QrRiskScorerTest {

    private lateinit var scorer: QrRiskScorer

    @Before
    fun setUp() {
        scorer = QrRiskScorer()
    }

    @Test
    fun `empty findings yields score 0 and LOW tier`() {
        val assessment = scorer.calculateRisk(
            findings = emptyList(),
            positiveIndicators = listOf("Verified benign payload"),
            threatCategories = emptySet()
        )

        assertEquals(0, assessment.score)
        assertEquals(QrRiskLevel.LOW, assessment.level)
    }

    @Test
    fun `critical finding enforces CRITICAL tier (80-100)`() {
        val criticalFinding = QrFinding(
            id = UUID.randomUUID().toString(),
            category = QrThreatCategory.PREMIUM_CALL_EXPLOIT,
            severity = QrFindingSeverity.CRITICAL,
            title = "Call Forwarding Exploit",
            explanation = "Hijacks calls",
            evidence = "*21*",
            riskContribution = 50
        )

        val assessment = scorer.calculateRisk(
            findings = listOf(criticalFinding),
            positiveIndicators = emptyList(),
            threatCategories = setOf(QrThreatCategory.PREMIUM_CALL_EXPLOIT)
        )

        assertTrue(assessment.score in 80..100)
        assertEquals(QrRiskLevel.CRITICAL, assessment.level)
        assertTrue(assessment.recommendedAction.contains("DO NOT DIAL"))
    }

    @Test
    fun `high severity finding enforces HIGH tier (60-79)`() {
        val highFinding = QrFinding(
            id = UUID.randomUUID().toString(),
            category = QrThreatCategory.QUISHING,
            severity = QrFindingSeverity.HIGH,
            title = "Raw IP Host Address",
            explanation = "Suspicious IP host",
            evidence = "http://1.2.3.4",
            riskContribution = 35
        )

        val assessment = scorer.calculateRisk(
            findings = listOf(highFinding),
            positiveIndicators = emptyList(),
            threatCategories = setOf(QrThreatCategory.QUISHING)
        )

        assertTrue(assessment.score in 60..79)
        assertEquals(QrRiskLevel.HIGH, assessment.level)
    }

    @Test
    fun `medium severity finding enforces MEDIUM tier (40-59)`() {
        val mediumFinding = QrFinding(
            id = UUID.randomUUID().toString(),
            category = QrThreatCategory.SUSPICIOUS_REDIRECT,
            severity = QrFindingSeverity.MEDIUM,
            title = "URL Shortener Masking Real Destination",
            explanation = "Obscured host",
            evidence = "bit.ly",
            riskContribution = 20
        )

        val assessment = scorer.calculateRisk(
            findings = listOf(mediumFinding),
            positiveIndicators = emptyList(),
            threatCategories = setOf(QrThreatCategory.SUSPICIOUS_REDIRECT)
        )

        assertTrue(assessment.score in 40..59)
        assertEquals(QrRiskLevel.MEDIUM, assessment.level)
    }

    @Test
    fun `low severity finding enforces GUARDED tier (20-39)`() {
        val lowFinding = QrFinding(
            id = UUID.randomUUID().toString(),
            category = QrThreatCategory.CONTACT_EXPLOITATION,
            severity = QrFindingSeverity.LOW,
            title = "Embedded Web Link in Contact Card",
            explanation = "External hyperlink present",
            evidence = "https://example.com",
            riskContribution = 10
        )

        val assessment = scorer.calculateRisk(
            findings = listOf(lowFinding),
            positiveIndicators = emptyList(),
            threatCategories = setOf(QrThreatCategory.CONTACT_EXPLOITATION)
        )

        assertTrue(assessment.score in 20..39)
        assertEquals(QrRiskLevel.GUARDED, assessment.level)
    }

    @Test
    fun `positive indicators mitigate score but never violate tier minimums`() {
        val criticalFinding = QrFinding(
            id = UUID.randomUUID().toString(),
            category = QrThreatCategory.MALICIOUS_INTENT,
            severity = QrFindingSeverity.CRITICAL,
            title = "Privileged Android Intent",
            explanation = "Administrative action requested",
            evidence = "android.intent.action.INSTALL_PACKAGE",
            riskContribution = 50
        )

        val positiveIndicators = listOf(
            "Indicator 1", "Indicator 2", "Indicator 3", "Indicator 4"
        )

        val assessment = scorer.calculateRisk(
            findings = listOf(criticalFinding),
            positiveIndicators = positiveIndicators,
            threatCategories = setOf(QrThreatCategory.MALICIOUS_INTENT)
        )

        // Tier floor invariant: CRITICAL must stay >= 80 regardless of positive signals
        assertTrue(assessment.score >= 80)
        assertEquals(QrRiskLevel.CRITICAL, assessment.level)
        assertTrue(assessment.recommendedAction.contains("DO NOT EXECUTE"))
    }

    @Test
    fun `preserves incomplete analysis flag and explanation`() {
        val assessment = scorer.calculateRisk(
            findings = emptyList(),
            positiveIndicators = emptyList(),
            threatCategories = emptySet(),
            isIncomplete = true,
            incompleteReason = "Network timeout during redirect unpacking"
        )

        assertTrue(assessment.isIncomplete)
        assertEquals("Network timeout during redirect unpacking", assessment.incompleteReason)
    }

    @Test
    fun `deduplicates identical findings`() {
        val finding1 = QrFinding(
            id = "1",
            category = QrThreatCategory.QUISHING,
            severity = QrFindingSeverity.HIGH,
            title = "IP Host",
            explanation = "numeric host",
            evidence = "1.2.3.4",
            riskContribution = 35
        )
        val finding2 = QrFinding(
            id = "2",
            category = QrThreatCategory.QUISHING,
            severity = QrFindingSeverity.HIGH,
            title = "IP Host",
            explanation = "numeric host",
            evidence = "1.2.3.4",
            riskContribution = 35
        )

        val assessment = scorer.calculateRisk(
            findings = listOf(finding1, finding2),
            positiveIndicators = emptyList(),
            threatCategories = setOf(QrThreatCategory.QUISHING)
        )

        assertEquals(1, assessment.findings.size)
    }

    @Test
    fun `multiple high severity findings escalate to CRITICAL tier without artificial ceiling`() {
        val highFinding1 = QrFinding(
            id = UUID.randomUUID().toString(),
            category = QrThreatCategory.QUISHING,
            severity = QrFindingSeverity.HIGH,
            title = "Homoglyph Impersonation",
            explanation = "Deceptive domain",
            evidence = "xn--",
            riskContribution = 40
        )
        val highFinding2 = QrFinding(
            id = UUID.randomUUID().toString(),
            category = QrThreatCategory.UNAUTHORIZED_SIDELOADING,
            severity = QrFindingSeverity.HIGH,
            title = "Executable Payload Download",
            explanation = "Direct APK download",
            evidence = ".apk",
            riskContribution = 45
        )

        val assessment = scorer.calculateRisk(
            findings = listOf(highFinding1, highFinding2),
            positiveIndicators = emptyList(),
            threatCategories = setOf(QrThreatCategory.QUISHING, QrThreatCategory.UNAUTHORIZED_SIDELOADING)
        )

        // Compounding multi-vector threats must reach CRITICAL tier (80-100)
        assertTrue(assessment.score in 80..100)
        assertEquals(QrRiskLevel.CRITICAL, assessment.level)
    }
}
