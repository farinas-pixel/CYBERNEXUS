package com.cybernexus.ai.domain.audit

import com.cybernexus.ai.core.security.vault.AuditSanitizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comprehensive Unit Tests for [AuditSanitizer] and Privacy Guarantees.
 *
 * Verifies the Two-Tier Sanitization Architecture:
 * - Legitimate operational metrics (port 8080, HTTP 404, timestamps, PIDs, versions) are preserved.
 * - Credentials, tokens, OTPs, Luhn credit cards, and Wi-Fi passwords are redacted.
 * - Bounded lengths (128, 512, 256) are strictly enforced.
 */
class AuditSanitizerTest {

    @Test
    fun ordinaryNumbers_likePortsStatusCodesTimestampsPids_areStrictlyPreserved() {
        val input = "Server listening on port 8080 returned HTTP status code 404 for pid 15232 at timestamp 1718000000000 with version 1.0.8443"
        val sanitized = AuditSanitizer.sanitizeDescription(input)

        assertTrue(sanitized.contains("port 8080"))
        assertTrue(sanitized.contains("status code 404"))
        assertTrue(sanitized.contains("pid 15232"))
        assertTrue(sanitized.contains("1718000000000"))
        assertTrue(sanitized.contains("version 1.0.8443"))
        assertFalse(sanitized.contains("[REDACTED_OTP]"))
        assertFalse(sanitized.contains("[CARD_REDACTED]"))
    }

    @Test
    fun standardNetworkPorts_443_80_8080_arePreserved() {
        val input = "Connected to host gateway.internal on port: 443 and fallback port: 8080"
        val sanitized = AuditSanitizer.sanitizeDescription(input)

        assertTrue(sanitized.contains("port: 443"))
        assertTrue(sanitized.contains("port: 8080"))
    }

    @Test
    fun authenticationOtps_withAuthKeywords_areRedacted() {
        val input1 = "Your bank verification code: 948210 is valid for 5 minutes"
        val sanitized1 = AuditSanitizer.sanitizeDescription(input1)
        assertTrue(sanitized1.contains("code:[REDACTED_OTP]"))
        assertFalse(sanitized1.contains("948210"))

        val input2 = "Enter login OTP: 839211 to approve transaction"
        val sanitized2 = AuditSanitizer.sanitizeDescription(input2)
        assertTrue(sanitized2.contains("code:[REDACTED_OTP]"))
        assertFalse(sanitized2.contains("839211"))

        val input3 = "Two-factor auth code 123456 received via SMS"
        val sanitized3 = AuditSanitizer.sanitizeDescription(input3)
        assertTrue(sanitized3.contains("code:[REDACTED_OTP]"))
        assertFalse(sanitized3.contains("123456"))
    }

    @Test
    fun credentialTokens_andApiKeys_areRedacted() {
        val input = "User config password = 'SuperSecret123!' and token bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIn0 with ghp_ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        val sanitized = AuditSanitizer.sanitizeDescription(input)

        assertFalse(sanitized.contains("SuperSecret123!"))
        assertFalse(sanitized.contains("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9"))
        assertFalse(sanitized.contains("ghp_ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"))
        assertTrue(sanitized.contains("[CREDENTIAL_REDACTED]"))
    }

    @Test
    fun googleApiKeyPattern_isRedacted() {
        val input = "AI service request failed with key AIzaSyD1234567890abcdefghijklmnopqrstuv"
        val sanitized = AuditSanitizer.sanitizeDescription(input)

        assertFalse(sanitized.contains("AIzaSyD1234567890abcdefghijklmnopqrstuv"))
        assertTrue(sanitized.contains("[CREDENTIAL_REDACTED]"))
    }

    @Test
    fun luhnValidCreditCards_areRedacted_andInvalidCards_arePreserved() {
        // Valid Visa card according to Luhn
        val validVisa = "Charged 4532-0151-1283-0366 at checkout"
        val sanitizedVisa = AuditSanitizer.sanitizeDescription(validVisa)
        assertTrue(sanitizedVisa.contains("[CARD_REDACTED]"))
        assertFalse(sanitizedVisa.contains("4532-0151-1283-0366"))

        // Invalid Luhn number (should NOT be redacted as card)
        val invalidLuhn = "Tracking parcel 4532015112830367 from dispatch"
        val sanitizedInvalid = AuditSanitizer.sanitizeDescription(invalidLuhn)
        assertFalse(sanitizedInvalid.contains("[CARD_REDACTED]"))
        assertTrue(sanitizedInvalid.contains("4532015112830367"))
    }

    @Test
    fun wifiQrPassword_isScrubbed_whileSsidIsPreserved() {
        // Standard multi-field QR Wi-Fi
        val qrPayload = "WIFI:S:GuestOffice_5G;T:WPA;P:OfficePassword123;;' scanned"
        val sanitized = AuditSanitizer.sanitizeDescription(qrPayload)

        assertTrue(sanitized.contains("WIFI:S:GuestOffice_5G;T:WPA;P:[CREDENTIAL_REDACTED];;"))
        assertFalse(sanitized.contains("OfficePassword123"))

        // P-first QR Wi-Fi payload
        val pFirst = "WIFI:P:SecretPass123;S:MyHomeNetwork;T:WPA;;"
        val sanitizedPFirst = AuditSanitizer.sanitizeDescription(pFirst)
        assertTrue(sanitizedPFirst.contains("WIFI:P:[CREDENTIAL_REDACTED];S:MyHomeNetwork;T:WPA;;"))
        assertFalse(sanitizedPFirst.contains("SecretPass123"))
    }

    @Test
    fun authenticationOtps_withLinkingVerbs_areRedacted() {
        val input = "Your OTP is 948210 for verification"
        val sanitized = AuditSanitizer.sanitizeDescription(input)
        assertTrue(sanitized.contains("[REDACTED_OTP]"))
        assertFalse(sanitized.contains("948210"))
    }

    @Test
    fun urlUserInfo_basicAuth_isRedacted() {
        val input = "Connecting to https://admin:SuperSecretPass123@gateway.internal:8080/api"
        val sanitized = AuditSanitizer.sanitizeDescription(input)
        assertTrue(sanitized.contains("https://[CREDENTIAL_REDACTED]@gateway.internal:8080/api"))
        assertFalse(sanitized.contains("SuperSecretPass123"))
    }

    @Test
    fun githubToken_with40Characters_isFullyRedacted() {
        val input = "Exported token ghp_1234567890123456789012345678901234567890 into environment"
        val sanitized = AuditSanitizer.sanitizeDescription(input)
        assertFalse(sanitized.contains("1234567890123456789012345678901234567890"))
        assertTrue(sanitized.contains("[CREDENTIAL_REDACTED]"))
    }

    @Test
    fun urlTokens_inQueryParams_areRedacted() {
        val url = "Redirected to https://phish.example.com/login?token=abc123secret&session=xyz987&host=legit.com"
        val sanitized = AuditSanitizer.sanitizeDescription(url)

        assertTrue(sanitized.contains("token=[REDACTED]"))
        assertTrue(sanitized.contains("session=[REDACTED]"))
        assertTrue(sanitized.contains("host=legit.com"))
        assertFalse(sanitized.contains("abc123secret"))
        assertFalse(sanitized.contains("xyz987"))
    }

    @Test
    fun boundedLengthLimits_areStrictlyEnforced() {
        val longString = "A".repeat(1000)

        val sanitizedTitle = AuditSanitizer.sanitizeTitle(longString)
        assertEquals(128, sanitizedTitle.length)

        val sanitizedDesc = AuditSanitizer.sanitizeDescription(longString)
        assertEquals(512, sanitizedDesc.length)

        val sanitizedRes = AuditSanitizer.sanitizeResource(longString)
        assertEquals(256, sanitizedRes?.length)

        assertNull(AuditSanitizer.sanitizeResource(null))
    }

    @Test
    fun luhnAlgorithmValidation_matchesKnownVectors() {
        // Known valid cards
        assertTrue(AuditSanitizer.isLuhnValidCard("4532015112830366")) // Visa
        assertTrue(AuditSanitizer.isLuhnValidCard("5424180123456789")) // Mastercard

        // Known invalid
        assertFalse(AuditSanitizer.isLuhnValidCard("4532015112830367"))
        assertFalse(AuditSanitizer.isLuhnValidCard("12345678")) // Too short
        assertFalse(AuditSanitizer.isLuhnValidCard("1718000000000")) // Millis timestamp
    }
}
