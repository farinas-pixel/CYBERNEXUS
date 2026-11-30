package com.cybernexus.ai.data.link.analyzer

import com.cybernexus.ai.domain.link.model.NormalizedUrl
import java.net.IDN
import java.net.URI
import java.util.Locale
import java.util.regex.Pattern

/**
 * Robust URL parsing, scheme validation, and IDN normalization engine.
 */
object UrlNormalizer {

    private val UNSUPPORTED_SCHEMES = setOf(
        "file", "javascript", "data", "content", "intent", "market", "blob", "about"
    )

    private val STANDARD_PORTS = setOf(80, 443, 8080)

    private val IPV4_PATTERN = Pattern.compile("^([0-9]{1,3}\\.){3}[0-9]{1,3}$")

    /**
     * Normalizes and parses raw input string into structured [NormalizedUrl].
     * Throws [IllegalArgumentException] for malformed or unsupported URLs.
     */
    fun normalize(rawInput: String): NormalizedUrl {
        val trimmed = rawInput.trim()
        require(trimmed.isNotBlank()) { "Target URL cannot be blank." }

        // Scheme extraction and validation
        val schemeDelimiterIdx = trimmed.indexOf("://")
        val effectiveUrl: String
        val scheme: String

        if (schemeDelimiterIdx != -1) {
            scheme = trimmed.substring(0, schemeDelimiterIdx).lowercase(Locale.ROOT)
            require(scheme == "http" || scheme == "https") {
                if (UNSUPPORTED_SCHEMES.contains(scheme)) {
                    "Unsupported or dangerous URL scheme '$scheme://'. Link Intelligence inspects web URLs only."
                } else {
                    "Invalid URL scheme '$scheme://'. Only HTTP and HTTPS are supported."
                }
            }
            effectiveUrl = trimmed
        } else {
            // Check if user provided an unsupported scheme without :// (e.g. javascript:alert(1))
            val colonIdx = trimmed.indexOf(':')
            if (colonIdx != -1 && !trimmed.substring(0, colonIdx).contains("/")) {
                val candidateScheme = trimmed.substring(0, colonIdx).lowercase(Locale.ROOT)
                if (UNSUPPORTED_SCHEMES.contains(candidateScheme)) {
                    throw IllegalArgumentException("Unsupported URL scheme '$candidateScheme:'. Link Intelligence inspects web URLs only.")
                }
            }
            // Default to https:// when no scheme is supplied
            scheme = "https"
            effectiveUrl = "https://$trimmed"
        }

        val uri = try {
            URI(effectiveUrl)
        } catch (_: Exception) {
            // Attempt secondary sanitation if query/path contains special characters
            val sanitized = effectiveUrl.replace(" ", "%20")
            try {
                URI(sanitized)
            } catch (e: Exception) {
                throw IllegalArgumentException("Malformed URL structure: ${e.message}")
            }
        }

        // Host validation
        val rawHost = uri.host ?: run {
            // Check for user-info tricks that confuse URI parser (e.g., http://google.com@evil.com)
            val withoutScheme = effectiveUrl.substringAfter("://")
            val hostPart = withoutScheme.substringBefore('/').substringBefore('?').substringBefore('#')
            val atIndex = hostPart.lastIndexOf('@')
            if (atIndex != -1) {
                hostPart.substring(atIndex + 1).substringBefore(':')
            } else {
                hostPart.substringBefore(':')
            }
        }

        require(rawHost.isNotBlank()) { "URL must include a valid hostname or IP address." }

        // User info detection (e.g. https://paypal.com@attacker.com)
        val userInfoText = uri.userInfo ?: run {
            val withoutScheme = effectiveUrl.substringAfter("://")
            val hostPortion = withoutScheme.substringBefore('/').substringBefore('?').substringBefore('#')
            if (hostPortion.contains("@")) {
                hostPortion.substringBeforeLast("@")
            } else null
        }
        val hasUserInfo = !userInfoText.isNullOrBlank()

        // Normalize Host with IDN
        val lowerHost = rawHost.lowercase(Locale.ROOT).trimEnd('.')
        val hasPunycode = lowerHost.contains("xn--")
        val punycodeDecodedHost = try {
            IDN.toUnicode(lowerHost)
        } catch (_: Exception) {
            null
        }

        // IP Address & Port Checks
        val isIpv6 = lowerHost.startsWith("[") || (lowerHost.contains(":") && lowerHost.count { it == ':' } >= 2)
        val isIpv4 = IPV4_PATTERN.matcher(lowerHost).matches()
        val isIpAddress = isIpv4 || isIpv6

        val isPrivateOrLoopback = isPrivateOrLoopbackAddress(lowerHost)

        val port = when {
            uri.port != -1 -> uri.port
            scheme == "http" -> 80
            else -> 443
        }
        val isUnusualPort = !STANDARD_PORTS.contains(port)

        // Path, Query, Fragment
        val path = if (uri.path.isNullOrBlank()) "/" else uri.path
        val query = uri.query
        val fragment = uri.fragment

        // Subdomain count
        val subdomainCount = calculateSubdomainCount(lowerHost, isIpAddress)

        val reconstructedFullUrl = buildString {
            append(scheme).append("://")
            if (hasUserInfo) {
                append(userInfoText).append("@")
            }
            append(lowerHost)
            if ((scheme == "http" && port != 80) || (scheme == "https" && port != 443)) {
                append(":").append(port)
            }
            append(path)
            if (!query.isNullOrBlank()) {
                append("?").append(query)
            }
            if (!fragment.isNullOrBlank()) {
                append("#").append(fragment)
            }
        }

        return NormalizedUrl(
            rawInput = rawInput,
            scheme = scheme,
            host = lowerHost,
            port = port,
            path = path,
            query = query,
            fragment = fragment,
            isIpAddress = isIpAddress,
            isIpv6 = isIpv6,
            isPrivateOrLoopback = isPrivateOrLoopback,
            isUnusualPort = isUnusualPort,
            hasUserInfo = hasUserInfo,
            userInfoText = userInfoText,
            hasPunycode = hasPunycode,
            punycodeDecodedHost = punycodeDecodedHost,
            subdomainCount = subdomainCount,
            fullUrl = reconstructedFullUrl
        )
    }

    /**
     * Checks if a hostname or IP represents a private, loopback, link-local, multicast,
     * reserved, or cloud metadata address (comprehensive SSRF firewall).
     */
    fun isPrivateOrLoopbackAddress(host: String): Boolean {
        val cleanHost = host.trim().lowercase(Locale.ROOT).trim('[', ']').substringBefore(':')
        if (cleanHost == "localhost" || cleanHost == "127.0.0.1" || cleanHost == "::1" || cleanHost == "0.0.0.0" || cleanHost == "::") {
            return true
        }
        if (cleanHost == "metadata.google.internal" || cleanHost == "instance-data" || cleanHost == "metadata.aws") {
            return true
        }
        if (cleanHost.endsWith(".local") || cleanHost.endsWith(".internal") || cleanHost.endsWith(".lan") ||
            cleanHost.endsWith(".corp") || cleanHost.endsWith(".home") || cleanHost.endsWith(".onion")) {
            return true
        }

        if (IPV4_PATTERN.matcher(cleanHost).matches()) {
            val parts = cleanHost.split(".").mapNotNull { it.toIntOrNull() }
            if (parts.size == 4) {
                val p0 = parts[0]
                val p1 = parts[1]
                if (p0 == 127) return true // Loopback (127.0.0.0/8)
                if (p0 == 10) return true // RFC 1918 Class A (10.0.0.0/8)
                if (p0 == 172 && p1 in 16..31) return true // RFC 1918 Class B (172.16.0.0/12)
                if (p0 == 192 && p1 == 168) return true // RFC 1918 Class C (192.168.0.0/16)
                if (p0 == 169 && p1 == 254) return true // Link-Local / Cloud Metadata (169.254.0.0/16)
                if (p0 == 0) return true // Current network (0.0.0.0/8)
                if (p0 in 224..239) return true // Multicast (224.0.0.0/4)
                if (p0 in 240..255) return true // Reserved / Broadcast (240.0.0.0/4)
            }
        }

        if (cleanHost.contains(":")) {
            val lower = cleanHost.lowercase(Locale.ROOT)
            if (lower == "::1" || lower == "::") return true
            // Unique local fc00::/7 (starts with fc or fd)
            if (lower.startsWith("fc") || lower.startsWith("fd")) return true
            // Link-local fe80::/10
            if (lower.startsWith("fe8") || lower.startsWith("fe9") || lower.startsWith("fea") || lower.startsWith("feb")) return true
            // Multicast ff00::/8
            if (lower.startsWith("ff")) return true
            // IPv4-mapped IPv6 (::ffff:127.0.0.1 etc.)
            if (lower.startsWith("::ffff:") || lower.contains(":ffff:")) {
                val ipv4Candidate = lower.substringAfterLast(":")
                if (IPV4_PATTERN.matcher(ipv4Candidate).matches()) {
                    return isPrivateOrLoopbackAddress(ipv4Candidate)
                }
            }
        }

        return false
    }

    private fun calculateSubdomainCount(host: String, isIpAddress: Boolean): Int {
        if (isIpAddress) return 0
        val parts = host.split(".")
        return if (parts.size > 2) parts.size - 2 else 0
    }
}
