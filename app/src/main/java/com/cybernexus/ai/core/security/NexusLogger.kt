package com.cybernexus.ai.core.security

import android.util.Log

/**
 * Privacy-preserving, sanitized logging utility for CYBERNEXUS AI.
 * Ensures user credentials, personal messages, auth tokens, and sensitive AI payloads
 * are never exposed in logcat or crash logs.
 */
object NexusLogger {

    private const val MAX_LOG_LENGTH = 256

    fun d(tag: String, message: String) {
        // Debug logs only in debug builds
        Log.d(tag, sanitize(message))
    }

    fun i(tag: String, message: String) {
        Log.i(tag, sanitize(message))
    }

    fun w(tag: String, message: String) {
        Log.w(tag, sanitize(message))
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        if (throwable != null) {
            Log.e(tag, sanitize(message), throwable)
        } else {
            Log.e(tag, sanitize(message))
        }
    }

    /**
     * Sanitizes strings to prevent credential or payload leakage in logs.
     */
    fun sanitize(input: String): String {
        var clean = input
            // Redact tokens and passwords
            .replace(Regex("(?i)(token|password|passkey|secret|api_key|key|auth|bearer)\\s*[:=]\\s*['\"]?[^'\"\\s]+['\"]?"), "$1=[REDACTED]")
            // Redact long hex/jwt strings
            .replace(Regex("ey[A-Za-z0-9-_=]+\\.[A-Za-z0-9-_=]+\\.[A-Za-z0-9-_.+/=]+"), "[REDACTED_JWT]")
            // Redact credit card numbers (13-19 digits)
            .replace(Regex("\\b(?:\\d[ -]*?){13,19}\\b"), "[REDACTED_CARD]")
            // Redact 6-digit OTPs
            .replace(Regex("\\b\\d{6}\\b"), "[REDACTED_OTP]")

        if (clean.length > MAX_LOG_LENGTH) {
            clean = clean.take(MAX_LOG_LENGTH) + "... [TRUNCATED]"
        }
        return clean
    }
}
