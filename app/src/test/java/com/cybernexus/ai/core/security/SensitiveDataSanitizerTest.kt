package com.cybernexus.ai.core.security

import com.cybernexus.ai.domain.ai.model.PrivacyClassification
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SensitiveDataSanitizerTest {

    private val sanitizer: SensitiveDataSanitizer = SensitiveDataSanitizerImpl()

    @Test
    fun test_redactUrlTokens_removesSensitiveParameters() {
        val input = "https://bank.com/reset?token=secret123&user=admin&session=abc456"
        val output = sanitizer.redactUrlTokens(input)

        assertTrue(output.contains("token=[REDACTED]"))
        assertTrue(output.contains("session=[REDACTED]"))
        assertTrue(output.contains("user=admin"))
        assertFalse(output.contains("secret123"))
    }

    @Test
    fun test_isLuhnValidCard_validAndInvalidCases() {
        // Valid Luhn test numbers
        assertTrue(sanitizer.isLuhnValidCard("4532015112830366"))
        assertTrue(sanitizer.isLuhnValidCard("4532-0151-1283-0366"))

        // Invalid Luhn
        assertFalse(sanitizer.isLuhnValidCard("4532015112830367"))
        assertFalse(sanitizer.isLuhnValidCard("12345"))
        assertFalse(sanitizer.isLuhnValidCard("non-numeric-string"))
    }

    @Test
    fun test_isIntranetOrLoopback_detectsPrivateNetworks() {
        assertTrue(sanitizer.isIntranetOrLoopback("http://localhost:8080/admin"))
        assertTrue(sanitizer.isIntranetOrLoopback("http://127.0.0.1/status"))
        assertTrue(sanitizer.isIntranetOrLoopback("https://192.168.1.1/setup"))
        assertTrue(sanitizer.isIntranetOrLoopback("http://10.0.0.1/dashboard"))
        assertTrue(sanitizer.isIntranetOrLoopback("http://172.16.5.1/api"))
        assertTrue(sanitizer.isIntranetOrLoopback("http://router.local"))

        // Public URLs
        assertFalse(sanitizer.isIntranetOrLoopback("https://google.com"))
        assertFalse(sanitizer.isIntranetOrLoopback("https://cybernexus.ai"))
        assertFalse(sanitizer.isIntranetOrLoopback("https://github.com"))
    }

    @Test
    fun test_classifyPrivacyLevel_airGappedForcesStrictlyLocal() {
        val meta = sanitizer.classifyPrivacyLevel("https://example.com", isAirGappedActive = true)
        assertEquals(PrivacyClassification.STRICTLY_LOCAL, meta.privacyClassification)
        assertTrue(meta.isAirGappedModeActive)
    }

    @Test
    fun test_classifyPrivacyLevel_credentialsEscalateToStrictlyLocal() {
        val input = "Here is my secret password = SuperSecret123! for the server"
        val meta = sanitizer.classifyPrivacyLevel(input, isAirGappedActive = false)
        assertEquals(PrivacyClassification.STRICTLY_LOCAL, meta.privacyClassification)
        assertTrue(meta.containsCredentials)
    }

    @Test
    fun test_classifyPrivacyLevel_intranetUrlEscalatesToStrictlyLocal() {
        val meta = sanitizer.classifyPrivacyLevel("http://192.168.1.1/api/login", isAirGappedActive = false)
        assertEquals(PrivacyClassification.STRICTLY_LOCAL, meta.privacyClassification)
        assertTrue(meta.containsIntranetTarget)
    }

    @Test
    fun test_sanitizePayload_masksCredentialsAndTokens() {
        val raw = "Visit https://test.com?token=xyz123 with password: mySecretPassword123"
        val sanitized = sanitizer.sanitizePayload(raw)

        assertFalse(sanitized.contains("xyz123"))
        assertFalse(sanitized.contains("mySecretPassword123"))
        assertTrue(sanitized.contains("[REDACTED]"))
    }
}
