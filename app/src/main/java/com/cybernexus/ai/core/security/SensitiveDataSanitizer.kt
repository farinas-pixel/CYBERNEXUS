package com.cybernexus.ai.core.security

import com.cybernexus.ai.domain.ai.model.PrivacyClassification
import java.net.URI
import java.util.Locale

/**
 * Metadata evaluated during security and privacy classification.
 */
data class AiSecurityMetadata(
    val privacyClassification: PrivacyClassification,
    val containsCredentials: Boolean = false,
    val containsOtp: Boolean = false,
    val containsFinancialData: Boolean = false,
    val containsIntranetTarget: Boolean = false,
    val isAirGappedModeActive: Boolean = false,
    val sanitizedLength: Int = 0
)

/**
 * Contract for client-side data sanitization and privacy boundary enforcement.
 */
interface SensitiveDataSanitizer {
    fun classifyPrivacyLevel(input: String, isAirGappedActive: Boolean = false): AiSecurityMetadata
    fun sanitizePayload(input: String): String
    fun redactUrlTokens(url: String): String
    fun isLuhnValidCard(candidate: String): Boolean
    fun isIntranetOrLoopback(url: String): Boolean
}

/**
 * Production implementation of [SensitiveDataSanitizer] executing zero-latency,
 * client-side heuristic inspection to guarantee sensitive data is never exposed.
 */
class SensitiveDataSanitizerImpl : SensitiveDataSanitizer {

    companion object {
        private val SENSITIVE_QUERY_PARAMS = setOf(
            "token", "auth", "key", "api_key", "jwt", "session",
            "password", "passkey", "code", "otp", "signature", "sig", "secret"
        )

        private val CREDENTIAL_PATTERNS = listOf(
            Regex("(?i)(password|passkey|secret|api_key|access_token|private_key)\\s*[:=]\\s*['\"]?[^\\s'\"]+"),
            Regex("(?i)bearer\\s+[A-Za-z0-9-_=]+\\.[A-Za-z0-9-_=]+"),
            Regex("(?i)ghp_[A-Za-z0-9]{36}"), // GitHub PAT
            Regex("(?i)AIza[0-9A-Za-z-_]{35}") // Google API key signature
        )

        private val OTP_PATTERN = Regex("\\b(?:otp|code|pin|verification)\\s*[:=]?\\s*([0-9]{4,8})\\b", RegexOption.IGNORE_CASE)
    }

    override fun classifyPrivacyLevel(input: String, isAirGappedActive: Boolean): AiSecurityMetadata {
        if (isAirGappedActive) {
            return AiSecurityMetadata(
                privacyClassification = PrivacyClassification.STRICTLY_LOCAL,
                isAirGappedModeActive = true,
                sanitizedLength = input.length
            )
        }

        val hasCredentials = CREDENTIAL_PATTERNS.any { it.containsMatchIn(input) }
        val hasOtp = OTP_PATTERN.containsMatchIn(input)
        val hasIntranet = isIntranetOrLoopback(input)
        val hasCard = extractCardCandidates(input).any { isLuhnValidCard(it) }

        val classification = when {
            hasCredentials || hasOtp || hasIntranet || hasCard -> PrivacyClassification.STRICTLY_LOCAL
            input.length > 500 || input.contains("@") -> PrivacyClassification.SENSITIVE
            else -> PrivacyClassification.PUBLIC
        }

        return AiSecurityMetadata(
            privacyClassification = classification,
            containsCredentials = hasCredentials,
            containsOtp = hasOtp,
            containsFinancialData = hasCard,
            containsIntranetTarget = hasIntranet,
            isAirGappedModeActive = false,
            sanitizedLength = input.length
        )
    }

    override fun sanitizePayload(input: String): String {
        var result = input

        // Redact detected URLs with query tokens
        if (result.contains("http://") || result.contains("https://")) {
            result = redactUrlTokens(result)
        }

        // Redact credentials
        for (pattern in CREDENTIAL_PATTERNS) {
            result = result.replace(pattern, "[CREDENTIAL_REDACTED]")
        }

        // Redact OTPs
        result = result.replace(OTP_PATTERN, "code:[REDACTED_OTP]")

        // Redact Credit Cards
        val candidates = extractCardCandidates(result)
        for (candidate in candidates) {
            if (isLuhnValidCard(candidate)) {
                result = result.replace(candidate, "[CARD_REDACTED]")
            }
        }

        return result
    }

    override fun redactUrlTokens(url: String): String {
        val urlRegex = Regex("https?://[^\\s]+")
        return urlRegex.replace(url) { match ->
            redactSingleUrl(match.value)
        }
    }

    private fun redactSingleUrl(url: String): String {
        return try {
            val uri = URI(url.trim())
            val rawQuery = uri.rawQuery ?: return url
            val params = rawQuery.split("&")
            val sanitizedParams = params.map { param ->
                val parts = param.split("=", limit = 2)
                val key = parts[0].lowercase(Locale.ROOT)
                if (SENSITIVE_QUERY_PARAMS.contains(key)) {
                    "$key=[REDACTED]"
                } else {
                    param
                }
            }
            val newQuery = sanitizedParams.joinToString("&")
            val queryStart = url.indexOf('?')
            if (queryStart != -1) {
                url.substring(0, queryStart + 1) + newQuery
            } else {
                url
            }
        } catch (_: Exception) {
            var redacted = url
            for (param in SENSITIVE_QUERY_PARAMS) {
                redacted = redacted.replace(Regex("(?i)([?&]$param=)[^&\\s]+"), "$1[REDACTED]")
            }
            redacted
        }
    }

    override fun isLuhnValidCard(candidate: String): Boolean {
        val clean = candidate.replace(Regex("[\\s-]"), "")
        if (clean.length !in 13..19 || !clean.all { it.isDigit() }) return false

        var sum = 0
        var alternate = false
        for (i in clean.length - 1 downTo 0) {
            var n = clean[i] - '0'
            if (alternate) {
                n *= 2
                if (n > 9) n -= 9
            }
            sum += n
            alternate = !alternate
        }
        return sum % 10 == 0
    }

    override fun isIntranetOrLoopback(url: String): Boolean {
        return try {
            val lower = url.trim().lowercase(Locale.ROOT)
            val host = when {
                lower.startsWith("http://") -> URI(lower).host
                lower.startsWith("https://") -> URI(lower).host
                else -> lower.substringBefore("/").substringBefore(":")
            } ?: return false

            when {
                host == "localhost" || host == "127.0.0.1" || host == "::1" -> true
                host.startsWith("10.") -> true
                host.startsWith("192.168.") -> true
                host.startsWith("169.254.") -> true // Link-local
                Regex("^172\\.(1[6-9]|2[0-9]|3[0-1])\\.").containsMatchIn(host) -> true // 172.16.0.0/12
                host.endsWith(".local") || host.endsWith(".internal") || host.endsWith(".lan") -> true
                else -> false
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun extractCardCandidates(input: String): List<String> {
        val matches = Regex("\\b(?:\\d[ -]*?){13,19}\\b").findAll(input)
        return matches.map { it.value.trim() }.toList()
    }
}
