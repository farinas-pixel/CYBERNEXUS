package com.cybernexus.ai.data.link.analyzer

import com.cybernexus.ai.domain.link.model.FindingSeverity
import com.cybernexus.ai.domain.link.model.NormalizedUrl
import com.cybernexus.ai.domain.link.model.UrlFinding
import com.cybernexus.ai.domain.link.model.UrlFindingCategory
import java.util.Locale

/**
 * Deterministic URL structure and phishing indicator inspection engine.
 */
object UrlStructureAnalyzer {

    private val KNOWN_SHORTENERS = setOf(
        "bit.ly", "tinyurl.com", "t.co", "goo.gl", "is.gd", "ow.ly",
        "buff.ly", "cutt.ly", "rebrand.ly", "qr.ae", "adf.ly", "bc.vc", "rb.gy"
    )

    private val PROTECTED_BRANDS = mapOf(
        "paypal" to listOf("paypal.com", "paypal.me"),
        "apple" to listOf("apple.com", "icloud.com"),
        "google" to listOf("google.com", "google.co", "gmail.com"),
        "microsoft" to listOf("microsoft.com", "live.com", "office.com", "outlook.com"),
        "netflix" to listOf("netflix.com"),
        "amazon" to listOf("amazon.com", "amazon.co.uk", "amazon.de"),
        "chase" to listOf("chase.com"),
        "wellsfargo" to listOf("wellsfargo.com"),
        "bankofamerica" to listOf("bankofamerica.com"),
        "binance" to listOf("binance.com"),
        "coinbase" to listOf("coinbase.com"),
        "facebook" to listOf("facebook.com", "fb.com"),
        "instagram" to listOf("instagram.com"),
        "whatsapp" to listOf("whatsapp.com")
    )

    private val SUSPICIOUS_PATH_PATTERNS = listOf(
        "login", "signin", "verify", "verification", "authenticate", "banking",
        "account-update", "password-reset", "webscr", "cmd=_login-run", "update-billing"
    )

    private val EXECUTABLE_EXTENSIONS = setOf(
        ".exe", ".apk", ".scr", ".bat", ".cmd", ".ps1", ".vbs", ".iso", ".dmg", ".sh"
    )

    private val SUSPICIOUS_QUERY_PARAMS = setOf(
        "redirect_uri", "redirect_url", "return_to", "next_url", "dest", "forward"
    )

    /**
     * Executes deterministic inspection on [normalizedUrl] and returns categorized [UrlFinding] list.
     */
    fun analyze(normalizedUrl: NormalizedUrl): List<UrlFinding> {
        val findings = mutableListOf<UrlFinding>()

        // 1. IP Address Hostname Checks
        if (normalizedUrl.isPrivateOrLoopback) {
            findings.add(
                UrlFinding(
                    id = "IP_PRIVATE_DESTINATION",
                    category = UrlFindingCategory.HOSTNAME,
                    severity = FindingSeverity.CRITICAL,
                    title = "Private / Intranet Destination",
                    explanation = "Target URL addresses a local network or internal loopback IP address, presenting SSRF or intranet targeting risks.",
                    evidence = "Host: ${normalizedUrl.host}",
                    riskContribution = 50
                )
            )
        } else if (normalizedUrl.isIpAddress) {
            findings.add(
                UrlFinding(
                    id = "IP_RAW_HOSTNAME",
                    category = UrlFindingCategory.HOSTNAME,
                    severity = FindingSeverity.HIGH,
                    title = "Raw IP Address Hostname",
                    explanation = "Target relies on a direct numeric IP address instead of a registered domain name, a hallmark of malicious or evasive infrastructure.",
                    evidence = "Host: ${normalizedUrl.host}",
                    riskContribution = 35
                )
            )
        }

        // 2. User Info Spoofing Trick
        if (normalizedUrl.hasUserInfo) {
            findings.add(
                UrlFinding(
                    id = "USERINFO_SPOOFING",
                    category = UrlFindingCategory.STRUCTURE,
                    severity = FindingSeverity.CRITICAL,
                    title = "Deceptive User-Info Credential Trick",
                    explanation = "URL contains an '@' symbol in the authority component to deceive victims into believing they are visiting '${normalizedUrl.userInfoText}', when the true destination is '${normalizedUrl.host}'.",
                    evidence = "Displayed prefix: ${normalizedUrl.userInfoText} | True destination: ${normalizedUrl.host}",
                    riskContribution = 50
                )
            )
        }

        // 3. Punycode / Internationalized Domain Lookalikes
        if (normalizedUrl.hasPunycode) {
            findings.add(
                UrlFinding(
                    id = "HOMOGRAPH_PUNYCODE",
                    category = UrlFindingCategory.HOSTNAME,
                    severity = FindingSeverity.HIGH,
                    title = "Punycode / Homograph Lookalike Domain",
                    explanation = "Domain employs punycode ('xn--') encoding which can render visually identical Cyrillic or Greek characters to impersonate legitimate domains.",
                    evidence = "Punycode: ${normalizedUrl.host} | Decoded: ${normalizedUrl.punycodeDecodedHost ?: "N/A"}",
                    riskContribution = 35
                )
            )
        }

        // 4. Brand Impersonation & Masquerading
        val impersonationFinding = checkBrandImpersonation(normalizedUrl.host)
        if (impersonationFinding != null) {
            findings.add(impersonationFinding)
        }

        // 5. URL Shortener Detection
        if (KNOWN_SHORTENERS.contains(normalizedUrl.host)) {
            findings.add(
                UrlFinding(
                    id = "URL_SHORTENER",
                    category = UrlFindingCategory.HOSTNAME,
                    severity = FindingSeverity.LOW,
                    title = "URL Shortener Service Detected",
                    explanation = "The link uses a known URL shortening provider (${normalizedUrl.host}) which conceals the ultimate landing destination.",
                    evidence = "Shortener host: ${normalizedUrl.host}",
                    riskContribution = 10
                )
            )
        }

        // 6. Excessive Subdomains
        if (normalizedUrl.subdomainCount >= 3) {
            findings.add(
                UrlFinding(
                    id = "EXCESSIVE_SUBDOMAINS",
                    category = UrlFindingCategory.HOSTNAME,
                    severity = FindingSeverity.MEDIUM,
                    title = "Deep Subdomain Hierarchy",
                    explanation = "Domain features ${normalizedUrl.subdomainCount} subdomain levels. Attackers frequently use multi-level subdomains on free DNS providers to bypass domain reputation filters.",
                    evidence = "Subdomain count: ${normalizedUrl.subdomainCount} in '${normalizedUrl.host}'",
                    riskContribution = 20
                )
            )
        }

        // 7. Scheme Security
        if (normalizedUrl.scheme == "http") {
            findings.add(
                UrlFinding(
                    id = "SCHEME_UNENCRYPTED_HTTP",
                    category = UrlFindingCategory.SCHEME,
                    severity = FindingSeverity.LOW,
                    title = "Unencrypted HTTP Scheme",
                    explanation = "Communication uses plain HTTP without TLS encryption, vulnerable to on-path interception or tampering.",
                    evidence = "Scheme: http://",
                    riskContribution = 8
                )
            )
        }

        // 8. Unusual Port
        if (normalizedUrl.isUnusualPort) {
            findings.add(
                UrlFinding(
                    id = "UNUSUAL_PORT",
                    category = UrlFindingCategory.STRUCTURE,
                    severity = FindingSeverity.MEDIUM,
                    title = "Non-Standard Network Port",
                    explanation = "Target connects via port ${normalizedUrl.port} rather than standard web ports (80/443), frequently associated with rogue proxying or non-standard listeners.",
                    evidence = "Port: ${normalizedUrl.port}",
                    riskContribution = 15
                )
            )
        }

        // 9. Path Suspicious Patterns & Executable Downloads
        val lowerPath = normalizedUrl.path.lowercase(Locale.ROOT)
        for (ext in EXECUTABLE_EXTENSIONS) {
            if (lowerPath.endsWith(ext) || lowerPath.contains("$ext?")) {
                findings.add(
                    UrlFinding(
                        id = "DIRECT_EXECUTABLE_DOWNLOAD",
                        category = UrlFindingCategory.PATH,
                        severity = FindingSeverity.CRITICAL,
                        title = "Direct Executable / Binary Download",
                        explanation = "URL targets a direct binary executable or script file ('$ext') which may lead to malware installation if executed.",
                        evidence = "Path: ${normalizedUrl.path}",
                        riskContribution = 45
                    )
                )
                break
            }
        }

        for (pattern in SUSPICIOUS_PATH_PATTERNS) {
            if (lowerPath.contains(pattern)) {
                // If not an official brand domain, flag credential harvest lure
                if (impersonationFinding != null || normalizedUrl.isIpAddress || normalizedUrl.subdomainCount >= 2) {
                    findings.add(
                        UrlFinding(
                            id = "SUSPICIOUS_AUTH_PATH",
                            category = UrlFindingCategory.PATH,
                            severity = FindingSeverity.HIGH,
                            title = "Authentication / Credential Lure in Path",
                            explanation = "URL path contains sensitive authentication lure keyword ('$pattern') on an unverified or multi-level domain structure.",
                            evidence = "Matched keyword: '$pattern' in '${normalizedUrl.path}'",
                            riskContribution = 25
                        )
                    )
                    break
                }
            }
        }

        // 10. Query Parameter Inspection
        val query = normalizedUrl.query
        if (!query.isNullOrBlank()) {
            val lowerQuery = query.lowercase(Locale.ROOT)
            for (param in SUSPICIOUS_QUERY_PARAMS) {
                if (lowerQuery.contains("$param=")) {
                    findings.add(
                        UrlFinding(
                            id = "OPEN_REDIRECT_PARAMETER",
                            category = UrlFindingCategory.QUERY,
                            severity = FindingSeverity.MEDIUM,
                            title = "Potential Open Redirect Parameter",
                            explanation = "Query string contains redirection parameter ('$param') commonly abused in open-redirect phishing chains.",
                            evidence = "Query snippet: $param=...",
                            riskContribution = 15
                        )
                    )
                    break
                }
            }

            // Suspicious URL Encodings (Double encoding, null bytes, directory traversal)
            if (lowerQuery.contains("%25") || lowerQuery.contains("%00") || lowerQuery.contains("%2e%2e") || lowerQuery.contains("..")) {
                findings.add(
                    UrlFinding(
                        id = "SUSPICIOUS_ENCODING",
                        category = UrlFindingCategory.QUERY,
                        severity = FindingSeverity.HIGH,
                        title = "Suspicious Obfuscated Query Encoding",
                        explanation = "URL query contains double-encoding (%25), null bytes (%00), or directory traversal patterns commonly used to bypass web application firewalls.",
                        evidence = "Query: $query",
                        riskContribution = 25
                    )
                )
            }
        }

        // 11. Extreme Length
        if (normalizedUrl.fullUrl.length > 250) {
            findings.add(
                UrlFinding(
                    id = "EXCESSIVE_URL_LENGTH",
                    category = UrlFindingCategory.STRUCTURE,
                    severity = FindingSeverity.LOW,
                    title = "Abnormally Long URL Structure",
                    explanation = "URL length exceeds 250 characters (${normalizedUrl.fullUrl.length} chars). Long URLs are frequently used to obscure malicious parameters or push the real destination off-screen on mobile devices.",
                    evidence = "Length: ${normalizedUrl.fullUrl.length} characters",
                    riskContribution = 8
                )
            )
        }

        return findings
    }

    private fun checkBrandImpersonation(host: String): UrlFinding? {
        val lowerHost = host.lowercase(Locale.ROOT)
        for ((brand, officialDomains) in PROTECTED_BRANDS) {
            if (lowerHost.contains(brand)) {
                val isOfficial = officialDomains.any { lowerHost == it || lowerHost.endsWith(".$it") }
                if (!isOfficial) {
                    return UrlFinding(
                        id = "BRAND_IMPERSONATION",
                        category = UrlFindingCategory.BRAND_IMPERSONATION,
                        severity = FindingSeverity.CRITICAL,
                        title = "Brand Impersonation / Domain Masquerading",
                        explanation = "The domain contains the brand trademark '$brand' but does not resolve to the genuine domain (${officialDomains.first()}). This is a definitive phishing signal.",
                        evidence = "Host '$host' masquerades as '$brand'",
                        riskContribution = 50
                    )
                }
            }
        }
        return null
    }
}
