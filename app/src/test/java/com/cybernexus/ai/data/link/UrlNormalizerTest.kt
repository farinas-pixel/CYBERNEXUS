package com.cybernexus.ai.data.link

import com.cybernexus.ai.data.link.analyzer.UrlNormalizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class UrlNormalizerTest {

    @Test
    fun test_normalizesStandardHttpsUrl() {
        val result = UrlNormalizer.normalize("https://example.com/path/resource?query=1#section")
        assertEquals("https", result.scheme)
        assertEquals("example.com", result.host)
        assertEquals(443, result.port)
        assertEquals("/path/resource", result.path)
        assertEquals("query=1", result.query)
        assertEquals("section", result.fragment)
        assertFalse(result.isIpAddress)
        assertFalse(result.isUnusualPort)
        assertFalse(result.hasUserInfo)
    }

    @Test
    fun test_missingSchemeDefaultsToHttps() {
        val result = UrlNormalizer.normalize("mybank-security.com/login")
        assertEquals("https", result.scheme)
        assertEquals("mybank-security.com", result.host)
        assertEquals(443, result.port)
        assertEquals("/login", result.path)
        assertEquals("https://mybank-security.com/login", result.fullUrl)
    }

    @Test
    fun test_rejectsUnsupportedSchemes() {
        val dangerousSchemes = listOf(
            "file:///etc/passwd",
            "javascript:alert(1)",
            "data:text/html,<script>alert(1)</script>",
            "intent://host#Intent;scheme=http;package=com.evil;end"
        )

        for (url in dangerousSchemes) {
            try {
                UrlNormalizer.normalize(url)
                fail("Expected IllegalArgumentException for unsupported scheme: $url")
            } catch (e: IllegalArgumentException) {
                assertTrue(e.message!!.contains("Unsupported") || e.message!!.contains("Invalid"))
            }
        }
    }

    @Test
    fun test_detectsUserInfoSpoofing() {
        val result = UrlNormalizer.normalize("https://paypal.com@evil-attacker.com/signin")
        assertTrue(result.hasUserInfo)
        assertEquals("paypal.com", result.userInfoText)
        assertEquals("evil-attacker.com", result.host)
    }

    @Test
    fun test_detectsPunycodeAndHomograph() {
        val result = UrlNormalizer.normalize("https://xn--pypal-4ve.com/auth")
        assertTrue(result.hasPunycode)
        assertEquals("xn--pypal-4ve.com", result.host)
        assertNotNull(result.punycodeDecodedHost)
    }

    @Test
    fun test_detectsIpv4AndIpv6() {
        val ipv4Result = UrlNormalizer.normalize("http://198.51.100.22/index.html")
        assertTrue(ipv4Result.isIpAddress)
        assertFalse(ipv4Result.isIpv6)
        assertFalse(ipv4Result.isPrivateOrLoopback)
        assertEquals("198.51.100.22", ipv4Result.host)

        val loopbackResult = UrlNormalizer.normalize("http://127.0.0.1:8080/admin")
        assertTrue(loopbackResult.isIpAddress)
        assertTrue(loopbackResult.isPrivateOrLoopback)
    }

    @Test
    fun test_detectsPrivateRfc1918Addresses() {
        assertTrue(UrlNormalizer.isPrivateOrLoopbackAddress("10.0.0.1"))
        assertTrue(UrlNormalizer.isPrivateOrLoopbackAddress("172.16.5.10"))
        assertTrue(UrlNormalizer.isPrivateOrLoopbackAddress("192.168.1.1"))
        assertTrue(UrlNormalizer.isPrivateOrLoopbackAddress("localhost"))
        assertTrue(UrlNormalizer.isPrivateOrLoopbackAddress("service.local"))
        assertFalse(UrlNormalizer.isPrivateOrLoopbackAddress("8.8.8.8"))
        assertFalse(UrlNormalizer.isPrivateOrLoopbackAddress("google.com"))
    }

    @Test
    fun test_detectsUnusualPorts() {
        val unusualResult = UrlNormalizer.normalize("https://example.com:8443/api")
        assertEquals(8443, unusualResult.port)
        assertTrue(unusualResult.isUnusualPort)

        val standardResult = UrlNormalizer.normalize("https://example.com:443/api")
        assertFalse(standardResult.isUnusualPort)
    }

    @Test
    fun test_rejectsBlankOrEmptyUrl() {
        try {
            UrlNormalizer.normalize("   ")
            fail("Expected exception on blank input")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("blank"))
        }
    }
}
