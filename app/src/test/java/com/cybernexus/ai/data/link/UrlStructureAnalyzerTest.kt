package com.cybernexus.ai.data.link

import com.cybernexus.ai.data.link.analyzer.UrlNormalizer
import com.cybernexus.ai.data.link.analyzer.UrlStructureAnalyzer
import com.cybernexus.ai.domain.link.model.FindingSeverity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlStructureAnalyzerTest {

    @Test
    fun test_brandImpersonation_flaggedAsCritical() {
        val url = UrlNormalizer.normalize("https://paypal-security-verification.com/login")
        val findings = UrlStructureAnalyzer.analyze(url)

        val brandFinding = findings.firstOrNull { it.id == "BRAND_IMPERSONATION" }
        assertTrue("Brand impersonation must be detected", brandFinding != null)
        assertEquals(FindingSeverity.CRITICAL, brandFinding!!.severity)
        assertTrue(brandFinding.evidence.contains("paypal"))
    }

    @Test
    fun test_authenticBrandDomain_isNotFlaggedAsImpersonation() {
        val url = UrlNormalizer.normalize("https://www.paypal.com/signin")
        val findings = UrlStructureAnalyzer.analyze(url)

        assertFalse(
            "Authentic paypal.com must NOT be flagged as impersonation",
            findings.any { it.id == "BRAND_IMPERSONATION" }
        )
    }

    @Test
    fun test_directIpAddress_flaggedAsHigh() {
        val url = UrlNormalizer.normalize("http://198.51.100.22/verify.php")
        val findings = UrlStructureAnalyzer.analyze(url)

        assertTrue(findings.any { it.id == "IP_RAW_HOSTNAME" && it.severity == FindingSeverity.HIGH })
    }

    @Test
    fun test_userInfoSpoofing_flaggedAsCritical() {
        val url = UrlNormalizer.normalize("https://apple.com@evil-phishing.com/icloud")
        val findings = UrlStructureAnalyzer.analyze(url)

        assertTrue(findings.any { it.id == "USERINFO_SPOOFING" && it.severity == FindingSeverity.CRITICAL })
    }

    @Test
    fun test_executableDownload_flaggedAsCritical() {
        val url = UrlNormalizer.normalize("https://secure-update-patch.net/files/update_2026.apk")
        val findings = UrlStructureAnalyzer.analyze(url)

        assertTrue(findings.any { it.id == "DIRECT_EXECUTABLE_DOWNLOAD" && it.severity == FindingSeverity.CRITICAL })
    }

    @Test
    fun test_urlShortener_flaggedAsLowRisk() {
        val url = UrlNormalizer.normalize("https://bit.ly/3xY7z9")
        val findings = UrlStructureAnalyzer.analyze(url)

        val shortenerFinding = findings.firstOrNull { it.id == "URL_SHORTENER" }
        assertTrue(shortenerFinding != null)
        assertEquals(FindingSeverity.LOW, shortenerFinding!!.severity)
    }

    @Test
    fun test_cleanLegitimateUrl_hasNoHighOrCriticalFindings() {
        val url = UrlNormalizer.normalize("https://github.com/torvalds/linux/blob/master/README.md")
        val findings = UrlStructureAnalyzer.analyze(url)

        assertFalse("Clean URL should have no critical findings", findings.any { it.severity == FindingSeverity.CRITICAL })
        assertFalse("Clean URL should have no high findings", findings.any { it.severity == FindingSeverity.HIGH })
    }
}
