package com.cybernexus.ai.data.link

import com.cybernexus.ai.data.link.analyzer.PhishingScorer
import com.cybernexus.ai.data.link.analyzer.UrlNormalizer
import com.cybernexus.ai.data.link.analyzer.UrlStructureAnalyzer
import com.cybernexus.ai.domain.link.model.DomainIntelligenceResult
import com.cybernexus.ai.domain.link.model.LinkRiskLevel
import com.cybernexus.ai.domain.link.model.RedirectAnalysisResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhishingScorerTest {

    @Test
    fun test_cleanLegitimateUrl_scoresLowRisk() {
        val url = UrlNormalizer.normalize("https://developer.android.com/reference")
        val findings = UrlStructureAnalyzer.analyze(url)
        val domain = DomainIntelligenceResult(
            host = url.host,
            registrableDomain = "android.com",
            resolvedIps = listOf("142.250.190.46"),
            isDnsResolved = true,
            isTlsValid = true
        )

        val assessment = PhishingScorer.evaluate(
            normalizedUrl = url,
            structureFindings = findings,
            redirectAnalysis = null,
            domainIntelligence = domain
        )

        assertEquals(LinkRiskLevel.LOW, assessment.level)
        assertTrue(assessment.score in 0..19)
        assertTrue(assessment.positiveIndicators.isNotEmpty())
        assertTrue(assessment.recommendedAction.contains("Safe to proceed"))
    }

    @Test
    fun test_singleShortener_doesNotTriggerHighOrCriticalRisk() {
        val url = UrlNormalizer.normalize("https://bit.ly/news")
        val findings = UrlStructureAnalyzer.analyze(url)

        val assessment = PhishingScorer.evaluate(
            normalizedUrl = url,
            structureFindings = findings,
            redirectAnalysis = null,
            domainIntelligence = null
        )

        // Verifies false-positive resistance: shortener alone is NOT classified as High or Critical!
        assertFalse(assessment.level == LinkRiskLevel.HIGH)
        assertFalse(assessment.level == LinkRiskLevel.CRITICAL)
        assertTrue(assessment.score <= 39)
    }

    @Test
    fun test_brandImpersonation_guaranteesCriticalRisk() {
        val url = UrlNormalizer.normalize("https://paypal-update-account.com/auth")
        val findings = UrlStructureAnalyzer.analyze(url)

        val assessment = PhishingScorer.evaluate(
            normalizedUrl = url,
            structureFindings = findings,
            redirectAnalysis = null,
            domainIntelligence = null
        )

        assertEquals(LinkRiskLevel.CRITICAL, assessment.level)
        assertTrue(assessment.score >= 80)
        assertTrue(assessment.recommendedAction.contains("DO NOT OPEN"))
    }

    @Test
    fun test_httpsDowngradePlusIp_scoresHighOrCritical() {
        val url = UrlNormalizer.normalize("http://198.51.100.22/login")
        val findings = UrlStructureAnalyzer.analyze(url)
        val redirects = RedirectAnalysisResult(
            originalUrl = "https://legit-look.com/link",
            finalUrl = "http://198.51.100.22/login",
            hops = emptyList(),
            totalHops = 1,
            isLoopDetected = false,
            isDepthExceeded = false,
            isHttpsDowngraded = true,
            isCrossDomainRedirect = true,
            isSafelyInspected = true
        )

        val assessment = PhishingScorer.evaluate(
            normalizedUrl = url,
            structureFindings = findings,
            redirectAnalysis = redirects,
            domainIntelligence = null
        )

        assertTrue(assessment.score >= 60)
        assertTrue(assessment.level == LinkRiskLevel.HIGH || assessment.level == LinkRiskLevel.CRITICAL)
    }
}
