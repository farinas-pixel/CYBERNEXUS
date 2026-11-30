package com.cybernexus.ai.data.message.analyzer

import java.util.regex.Pattern

/**
 * Utility responsible for extracting URLs, web links, shortlinks, IP addresses,
 * and obfuscated URLs from unstructured message payloads.
 */
class MessageTextExtractor {

    companion object {
        // Standard HTTP/HTTPS or scheme-less URL patterns
        private val STANDARD_URL_PATTERN = Pattern.compile(
            "\\b((?:https?://|ftp://|www\\.)[a-zA-Z0-9+&@#/%?=~_|!:,.;-]*[a-zA-Z0-9+&@#/%=~_|-]|(?:[a-zA-Z0-9-]+\\.)+(?:com|org|net|edu|gov|io|co|in|xyz|top|biz|info|live|online|shop|club|site|app|me|link|cc|tk|ml|ga|cf|gq|ru|cn|to|is|pw)(?:/[a-zA-Z0-9+&@#/%?=~_|!:,.;-]*)?|bit\\.ly/[a-zA-Z0-9_-]+|tinyurl\\.com/[a-zA-Z0-9_-]+|t\\.co/[a-zA-Z0-9_-]+|cutt\\.ly/[a-zA-Z0-9_-]+|is\\.gd/[a-zA-Z0-9_-]+|rb\\.gy/[a-zA-Z0-9_-]+)",
            Pattern.CASE_INSENSITIVE
        )

        // Direct IP address patterns (e.g. 192.168.1.1, 104.21.5.12:8080/path)
        private val IP_URL_PATTERN = Pattern.compile(
            "(?:https?://)?(?:[0-9]{1,3}\\.){3}[0-9]{1,3}(?::[0-9]{1,5})?(?:/[a-zA-Z0-9+&@#/%?=~_|!:,.;-]*)?",
            Pattern.CASE_INSENSITIVE
        )

        // Obfuscated patterns like hxxp://, hxxps://, [.] or (.) or [dot] with optional surrounding spacing
        private val OBFUSCATED_SCHEME_PATTERN = Pattern.compile("(?i)\\bhxxp(s)?://")
        private val OBFUSCATED_DOT_PATTERN = Pattern.compile("\\s*(\\[\\.\\]|\\(\\.\\)|\\[dot\\]|\\(dot\\))\\s*", Pattern.CASE_INSENSITIVE)
    }

    /**
     * Extracts all unique normalized URLs found within the text.
     */
    fun extractUrls(text: String): List<String> {
        if (text.isBlank()) return emptyList()

        val deobfuscated = deobfuscateUrls(text)
        val extracted = linkedSetOf<String>()

        // 1. Standard URLs and known shorteners
        val standardMatcher = STANDARD_URL_PATTERN.matcher(deobfuscated)
        while (standardMatcher.find()) {
            val candidate = standardMatcher.group().trim()
            val clean = cleanUrlTrailingPunctuation(candidate)
            if (clean.isNotBlank()) {
                extracted.add(ensureScheme(clean))
            }
        }

        // 2. IP-based URLs
        val ipMatcher = IP_URL_PATTERN.matcher(deobfuscated)
        while (ipMatcher.find()) {
            val candidate = ipMatcher.group().trim()
            val clean = cleanUrlTrailingPunctuation(candidate)
            if (clean.isNotBlank() && clean.contains(".")) {
                extracted.add(ensureScheme(clean))
            }
        }

        return extracted.toList()
    }

    /**
     * Replaces common evasion patterns (e.g. hxxps -> https, [.] -> .).
     */
    fun deobfuscateUrls(text: String): String {
        var processed = OBFUSCATED_SCHEME_PATTERN.matcher(text).replaceAll { mr ->
            if (mr.group(1) != null) "https://" else "http://"
        }
        processed = OBFUSCATED_DOT_PATTERN.matcher(processed).replaceAll(".")
        return processed
    }

    private fun cleanUrlTrailingPunctuation(url: String): String {
        var clean = url
        // Strip trailing punctuation often found at end of sentences in SMS
        while (clean.endsWith(".") || clean.endsWith(",") || clean.endsWith("!") ||
            clean.endsWith("?") || clean.endsWith(";") || clean.endsWith(")") ||
            clean.endsWith("]") || clean.endsWith("\"") || clean.endsWith("'")
        ) {
            clean = clean.dropLast(1)
        }
        return clean
    }

    private fun ensureScheme(url: String): String {
        return if (!url.startsWith("http://", ignoreCase = true) &&
            !url.startsWith("https://", ignoreCase = true) &&
            !url.startsWith("ftp://", ignoreCase = true)
        ) {
            "https://$url"
        } else {
            url
        }
    }
}
