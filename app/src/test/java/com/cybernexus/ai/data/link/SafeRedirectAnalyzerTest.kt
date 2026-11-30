package com.cybernexus.ai.data.link

import com.cybernexus.ai.data.link.analyzer.SafeRedirectAnalyzer
import com.cybernexus.ai.data.link.analyzer.UrlNormalizer
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SafeRedirectAnalyzerTest {

    @Test
    fun test_directUrl_zeroHops() = runBlocking {
        val analyzer = SafeRedirectAnalyzer(
            httpConnectionProvider = { Pair(200, null) }
        )
        val url = UrlNormalizer.normalize("https://example.com/index.html")
        val result = analyzer.analyze(url)

        assertEquals(0, result.totalHops)
        assertEquals("https://example.com/index.html", result.finalUrl)
        assertFalse(result.isLoopDetected)
        assertFalse(result.isHttpsDowngraded)
    }

    @Test
    fun test_singleRedirect_successfulTrace() = runBlocking {
        val analyzer = SafeRedirectAnalyzer(
            httpConnectionProvider = { target ->
                if (target == "https://bit.ly/sample") {
                    Pair(301, "https://destination-store.com/item")
                } else {
                    Pair(200, null)
                }
            }
        )
        val url = UrlNormalizer.normalize("https://bit.ly/sample")
        val result = analyzer.analyze(url)

        assertEquals(1, result.totalHops)
        assertEquals("https://destination-store.com/item", result.finalUrl)
        assertTrue(result.isCrossDomainRedirect)
        assertFalse(result.isHttpsDowngraded)
        assertTrue(result.isSafelyInspected)
    }

    @Test
    fun test_httpsDowngrade_flagged() = runBlocking {
        val analyzer = SafeRedirectAnalyzer(
            httpConnectionProvider = { target ->
                if (target == "https://secure-gate.com/portal") {
                    Pair(302, "http://plain-unencrypted.com/login")
                } else {
                    Pair(200, null)
                }
            }
        )
        val url = UrlNormalizer.normalize("https://secure-gate.com/portal")
        val result = analyzer.analyze(url)

        assertTrue(result.isHttpsDowngraded)
        assertEquals("http://plain-unencrypted.com/login", result.finalUrl)
    }

    @Test
    fun test_redirectLoop_detected() = runBlocking {
        val analyzer = SafeRedirectAnalyzer(
            httpConnectionProvider = { target ->
                if (target == "https://site-a.com/") {
                    Pair(302, "https://site-b.com/")
                } else if (target == "https://site-b.com/") {
                    Pair(302, "https://site-a.com/")
                } else {
                    Pair(200, null)
                }
            }
        )
        val url = UrlNormalizer.normalize("https://site-a.com/")
        val result = analyzer.analyze(url)

        assertTrue(result.isLoopDetected)
    }

    @Test
    fun test_ssrfPrivateNetworkRedirect_haltedAndFlagged() = runBlocking {
        val analyzer = SafeRedirectAnalyzer(
            httpConnectionProvider = { target ->
                if (target == "https://public-proxy.com/fetch") {
                    Pair(302, "http://192.168.1.1/internal/config")
                } else {
                    Pair(200, null)
                }
            }
        )
        val url = UrlNormalizer.normalize("https://public-proxy.com/fetch")
        val result = analyzer.analyze(url)

        assertFalse(result.isSafelyInspected)
        assertTrue(result.hops.any { it.isPrivateDestination })
        assertTrue(result.unverifiedReason!!.contains("private/intranet"))
    }

    @Test
    fun test_ssrf_initialPrivateDestination_abortsImmediately() = runBlocking {
        var networkAttempted = false
        val analyzer = SafeRedirectAnalyzer(
            httpConnectionProvider = {
                networkAttempted = true
                Pair(200, null)
            }
        )
        val url = UrlNormalizer.normalize("http://127.0.0.1:8080/admin/secrets")
        val result = analyzer.analyze(url)

        assertFalse(networkAttempted)
        assertFalse(result.isSafelyInspected)
        assertTrue(result.hops.any { it.isPrivateDestination })
        assertTrue(result.unverifiedReason!!.contains("private or intranet"))
    }

    @Test
    fun test_ssrf_dnsRebindingToPrivateIp_blocked() = runBlocking {
        val analyzer = SafeRedirectAnalyzer(
            httpConnectionProvider = { target ->
                if (target == "https://legit-site.com/proxy") {
                    Pair(302, "https://rebind.attacker.com/data")
                } else {
                    Pair(200, null)
                }
            },
            dnsResolver = { host ->
                if (host == "rebind.attacker.com") {
                    listOf("10.0.0.13") // Resolves to RFC1918 private IP
                } else {
                    listOf("93.184.216.34")
                }
            }
        )
        val url = UrlNormalizer.normalize("https://legit-site.com/proxy")
        val result = analyzer.analyze(url)

        assertFalse(result.isSafelyInspected)
        assertTrue(result.hops.any { it.isPrivateDestination })
        assertTrue(result.unverifiedReason!!.contains("private/intranet"))
    }

    @Test
    fun test_ssrf_cloudMetadataHostname_blocked() = runBlocking {
        val analyzer = SafeRedirectAnalyzer(
            httpConnectionProvider = { target ->
                if (target == "https://safe-url.com/bounce") {
                    Pair(302, "http://metadata.google.internal/computeMetadata/v1/")
                } else {
                    Pair(200, null)
                }
            }
        )
        val url = UrlNormalizer.normalize("https://safe-url.com/bounce")
        val result = analyzer.analyze(url)

        assertFalse(result.isSafelyInspected)
        assertTrue(result.hops.any { it.isPrivateDestination })
    }
}
