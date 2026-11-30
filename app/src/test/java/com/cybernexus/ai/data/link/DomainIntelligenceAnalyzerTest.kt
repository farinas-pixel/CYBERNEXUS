package com.cybernexus.ai.data.link

import com.cybernexus.ai.data.link.analyzer.DomainIntelligenceAnalyzer
import com.cybernexus.ai.data.link.analyzer.UrlNormalizer
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainIntelligenceAnalyzerTest {

    @Test
    fun test_extractRegistrableDomain() {
        val analyzer = DomainIntelligenceAnalyzer()
        assertEquals("example.com", analyzer.extractRegistrableDomain("example.com"))
        assertEquals("example.com", analyzer.extractRegistrableDomain("sub.example.com"))
        assertEquals("example.com", analyzer.extractRegistrableDomain("a.b.c.example.com"))
        assertEquals("bbc.co.uk", analyzer.extractRegistrableDomain("news.bbc.co.uk"))
        assertEquals("amazon.co.jp", analyzer.extractRegistrableDomain("checkout.amazon.co.jp"))
    }

    @Test
    fun test_dnsResolution_success() = runBlocking {
        val analyzer = DomainIntelligenceAnalyzer(
            dnsResolver = { listOf("93.184.216.34") },
            tlsCertProvider = {
                DomainIntelligenceAnalyzer.TlsCertInfo(
                    isValid = true,
                    issuer = "CN=DigiCert Global Root G2",
                    subject = "CN=example.com",
                    expiry = "2027-01-01",
                    isHostnameMismatch = false
                )
            }
        )
        val url = UrlNormalizer.normalize("https://example.com")
        val result = analyzer.analyze(url)

        assertTrue(result.isDnsResolved)
        assertEquals(listOf("93.184.216.34"), result.resolvedIps)
        assertEquals(true, result.isTlsValid)
        assertFalse(result.isHostnameMismatch)
        assertNull(result.unverifiedReason)
    }

    @Test
    fun test_dnsResolution_failure() = runBlocking {
        val analyzer = DomainIntelligenceAnalyzer(
            dnsResolver = { emptyList() }
        )
        val url = UrlNormalizer.normalize("https://non-existent-domain-xyz999.org")
        val result = analyzer.analyze(url)

        assertFalse(result.isDnsResolved)
        assertTrue(result.resolvedIps.isEmpty())
    }

    @Test
    fun test_tlsHostnameMismatch_flagged() = runBlocking {
        val analyzer = DomainIntelligenceAnalyzer(
            dnsResolver = { listOf("198.51.100.1") },
            tlsCertProvider = {
                DomainIntelligenceAnalyzer.TlsCertInfo(
                    isValid = false,
                    issuer = "CN=Untrusted Root",
                    subject = "CN=wrong-domain.com",
                    expiry = "2025-01-01",
                    isHostnameMismatch = true
                )
            }
        )
        val url = UrlNormalizer.normalize("https://target-portal.com")
        val result = analyzer.analyze(url)

        assertTrue(result.isHostnameMismatch)
        assertEquals(false, result.isTlsValid)
    }
}
