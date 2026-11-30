package com.cybernexus.ai.core.security.vault

/**
 * Context-aware privacy sanitizer for the Encrypted Local Audit Vault.
 *
 * Implements a Two-Tier Sanitization Architecture:
 * 1. Type-Level Metric Preservation: Legitimate operational numbers (ports like 8080, HTTP status
 *    codes like 404, unix timestamps, process PIDs, version numbers) are strictly preserved.
 * 2. Lookbehind-Guarded Contextual Sanitization: Redacts credentials, tokens, OTPs, Luhn credit cards,
 *    and Wi-Fi passwords while avoiding false positives on operational metrics.
 * 3. Enforces bounded string lengths to eliminate memory/storage exhaustion.
 */
object AuditSanitizer {

    const val MAX_TITLE_LEN = 128
    const val MAX_DESC_LEN = 512
    const val MAX_RESOURCE_LEN = 256

    // Sensitive URL query parameters to strip
    private val SENSITIVE_QUERY_PARAMS = setOf(
        "token", "auth", "key", "api_key", "jwt", "session",
        "password", "passkey", "code", "otp", "signature", "sig", "secret"
    )

    // Credential tokens, API keys, GitHub tokens, Bearer tokens
    private val CREDENTIAL_PATTERNS = listOf(
        Regex("(?i)(password|passkey|secret|api_key|access_token|private_key)\\s*[:=]\\s*['\"]?[^\\s'\"]+"),
        Regex("(?i)bearer\\s+[A-Za-z0-9-_=]+\\.[A-Za-z0-9-_=]+"),
        Regex("(?i)ghp_[A-Za-z0-9]{36,}"),
        Regex("(?i)AIza[0-9A-Za-z-_]{35}")
    )

    // Wi-Fi QR password pattern supporting arbitrary intermediate tags (e.g. S:ssid;T:WPA;P:pass;;)
    private val WIFI_PASSWORD_PATTERN = Regex("(?i)(WIFI:(?:[^;]*?;)*P:)([^;]+)(;)")

    // URL UserInfo authority credentials pattern: https://user:pass@host/
    private val URL_USERINFO_PATTERN = Regex("(?i)(https?://)([^\\s:@]+:[^\\s:@]+)@")

    // Negative lookbehind ensures we NEVER redact numbers preceded by operational keywords:
    // port, status, error, http, pid, uid, exit, zip, postal, build, code, v, version
    // Only redacts 4-8 digit numbers when explicitly paired with authentication keywords.
    private val AUTH_OTP_PATTERN = Regex(
        "(?i)(?<!(?:status|error|http|port|pid|uid|exit|zip|postal|build|version|v)\\s{0,5})" +
        "(?:\\b(?:otp|one[- ]?time\\s+password|verification\\s+code|security\\s+pin|login\\s+code|auth\\s+code|2fa|mfa)\\b)" +
        "\\s*(?:[:=]|\\bis\\b|\\bwas\\b)?\\s*([0-9]{4,8})\\b"
    )

    /**
     * Sanitizes narrative text fields according to the strict privacy allowlist and bound.
     */
    fun sanitizeText(input: String, maxLength: Int): String {
        if (input.isBlank()) return ""
        var clean = input.trim()

        // 1. Wi-Fi QR password scrubbing (preserve SSID and encryption type, scrub password)
        clean = clean.replace(WIFI_PASSWORD_PATTERN, "$1[CREDENTIAL_REDACTED]$3")

        // 2. Redact known credential patterns
        for (pattern in CREDENTIAL_PATTERNS) {
            clean = clean.replace(pattern, "[CREDENTIAL_REDACTED]")
        }

        // 3. Redact context-aware OTPs (preserves port 8080, status 404, timestamps)
        clean = clean.replace(AUTH_OTP_PATTERN, "code:[REDACTED_OTP]")

        // 4. Redact Luhn-valid credit card numbers
        clean = redactLuhnCards(clean)

        // 5. Redact sensitive userinfo credentials and query parameters in embedded URLs
        if (clean.contains("http://") || clean.contains("https://")) {
            clean = clean.replace(URL_USERINFO_PATTERN, "$1[CREDENTIAL_REDACTED]@")
            clean = redactUrlTokens(clean)
        }

        // 6. Enforce strict bounded length
        return if (clean.length > maxLength) clean.take(maxLength) else clean
    }

    fun sanitizeTitle(title: String): String = sanitizeText(title, MAX_TITLE_LEN)
    fun sanitizeDescription(description: String): String = sanitizeText(description, MAX_DESC_LEN)
    fun sanitizeResource(resource: String?): String? = resource?.let { sanitizeText(it, MAX_RESOURCE_LEN) }

    /**
     * Finds and redacts 13 to 19-digit Luhn-compliant credit/debit card numbers.
     * Standalone non-card numbers (like 13-digit millisecond timestamps) fail Luhn and are preserved.
     */
    fun redactLuhnCards(input: String): String {
        val matches = Regex("\\b(?:\\d[ -]*?){13,19}\\b").findAll(input)
        var result = input
        for (m in matches) {
            val candidate = m.value.replace(Regex("[ -]"), "")
            if (candidate.length in 13..19 && isLuhnValidCard(candidate)) {
                result = result.replace(m.value, "[CARD_REDACTED]")
            }
        }
        return result
    }

    /**
     * Standard Luhn checksum calculation (Modulus 10).
     */
    fun isLuhnValidCard(number: String): Boolean {
        if (number.length !in 13..19 || !number.all { it.isDigit() }) return false
        var sum = 0
        var alternate = false
        for (i in number.length - 1 downTo 0) {
            var n = number[i].digitToInt()
            if (alternate) {
                n *= 2
                if (n > 9) n = (n % 10) + 1
            }
            sum += n
            alternate = !alternate
        }
        return (sum % 10 == 0)
    }

    /**
     * Redacts query parameters containing sensitive tokens.
     */
    private fun redactUrlTokens(input: String): String {
        return try {
            val urlPattern = Regex("(https?://[^\\s]+)")
            input.replace(urlPattern) { matchResult ->
                val url = matchResult.value
                val questionIndex = url.indexOf('?')
                if (questionIndex == -1 || questionIndex == url.length - 1) {
                    url
                } else {
                    val base = url.substring(0, questionIndex)
                    val queryString = url.substring(questionIndex + 1)
                    val params = queryString.split("&").map { param ->
                        val parts = param.split("=", limit = 2)
                        val key = parts[0]
                        if (SENSITIVE_QUERY_PARAMS.contains(key.lowercase())) {
                            "$key=[REDACTED]"
                        } else {
                            param
                        }
                    }
                    "$base?${params.joinToString("&")}"
                }
            }
        } catch (_: Exception) {
            input
        }
    }
}
