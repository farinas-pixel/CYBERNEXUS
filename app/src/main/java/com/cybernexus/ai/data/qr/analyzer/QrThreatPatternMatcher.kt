package com.cybernexus.ai.data.qr.analyzer

import com.cybernexus.ai.domain.link.model.FindingSeverity
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult
import com.cybernexus.ai.domain.link.model.LinkRiskLevel
import com.cybernexus.ai.domain.qr.model.ParsedQrPayload
import com.cybernexus.ai.domain.qr.model.QrFinding
import com.cybernexus.ai.domain.qr.model.QrFindingSeverity
import com.cybernexus.ai.domain.qr.model.QrPayloadType
import com.cybernexus.ai.domain.qr.model.QrThreatCategory
import java.util.Locale
import java.util.UUID

/**
 * Result bundle emitted by [QrThreatPatternMatcher].
 */
data class QrThreatEvaluationResult(
    val findings: List<QrFinding>,
    val positiveIndicators: List<String>,
    val detectedCategories: Set<QrThreatCategory>
)

/**
 * Deterministic threat pattern analyzer inspecting parsed QR payloads across 12 threat categories.
 * Primary security authority for QR Shield.
 */
class QrThreatPatternMatcher {

    companion object {
        private val SUSPICIOUS_LOGIN_KEYWORDS = listOf(
            "login", "signin", "verify", "account", "security", "update",
            "wallet", "banking", "authenticate", "credential", "recover", "passcode"
        )

        private val REVERSE_PAYMENT_LURES = listOf(
            "refund", "cashback", "claim", "prize", "winner", "lottery",
            "receive money", "credited to account", "received rs", "reward",
            "enter pin", "enter upi pin", "bonus", "gift", "kyc", "electricity bill",
            "bill unpaid", "account blocked"
        )

        private val HONEYPOT_SSID_KEYWORDS = listOf(
            "free_wifi", "public_wifi", "guest_wifi", "airport_free",
            "hotel_wifi", "starbucks_free", "open_wifi"
        )
    }

    /**
     * Evaluates security threats for the given [parsedPayload] and any [urlAnalyses].
     */
    fun evaluateThreats(
        parsedPayload: ParsedQrPayload,
        urlAnalyses: List<LinkAnalysisResult> = emptyList()
    ): QrThreatEvaluationResult {
        val findings = mutableListOf<QrFinding>()
        val positiveIndicators = mutableListOf<String>()
        val detectedCategories = mutableSetOf<QrThreatCategory>()

        val rawLower = parsedPayload.rawPayload.lowercase(Locale.ROOT)

        // 1. Evaluate Malformed / Dangerous Schemes
        if (parsedPayload.payloadType == QrPayloadType.MALFORMED_UNSUPPORTED) {
            evaluateMalformedThreats(parsedPayload, rawLower, findings, detectedCategories)
        }

        // 2. Evaluate URL and Quishing Threats
        evaluateUrlThreats(parsedPayload, urlAnalyses, findings, positiveIndicators, detectedCategories)

        // 3. Evaluate Android Intent Threats
        if (parsedPayload.payloadType == QrPayloadType.ANDROID_INTENT) {
            evaluateIntentThreats(parsedPayload, findings, detectedCategories)
        }

        // 4. Evaluate App Sideloading / Market Threats
        if (parsedPayload.payloadType == QrPayloadType.MARKET_APP || containsApkDownload(parsedPayload)) {
            evaluateSideloadingThreats(parsedPayload, findings, detectedCategories)
        }

        // 5. Evaluate Telephony & USSD Exploits
        if (parsedPayload.payloadType == QrPayloadType.TELEPHONY) {
            evaluateTelephonyThreats(parsedPayload, findings, positiveIndicators, detectedCategories)
        }

        // 6. Evaluate SMS Scam Triggers
        if (parsedPayload.payloadType == QrPayloadType.SMS) {
            evaluateSmsThreats(parsedPayload, findings, positiveIndicators, detectedCategories)
        }

        // 7. Evaluate Wi-Fi Configurations
        if (parsedPayload.payloadType == QrPayloadType.WIFI) {
            evaluateWifiThreats(parsedPayload, findings, positiveIndicators, detectedCategories)
        }

        // 8. Evaluate UPI Payment Requests
        if (parsedPayload.payloadType == QrPayloadType.UPI_PAYMENT) {
            evaluateUpiThreats(parsedPayload, findings, positiveIndicators, detectedCategories)
        }

        // 9. Evaluate Cryptocurrency Payloads
        if (parsedPayload.payloadType == QrPayloadType.CRYPTO) {
            evaluateCryptoThreats(parsedPayload, findings, detectedCategories)
        }

        // 10. Evaluate Contact Card Exploitation
        if (parsedPayload.payloadType == QrPayloadType.CONTACT) {
            evaluateContactThreats(parsedPayload, urlAnalyses, findings, positiveIndicators, detectedCategories)
        }

        // 11. Evaluate Obfuscated / Base64 Content
        if (parsedPayload.payloadType == QrPayloadType.BASE64_OBFUSCATED) {
            evaluateObfuscatedThreats(parsedPayload, findings, detectedCategories)
        }

        // 12. Plain text evaluation
        if (parsedPayload.payloadType == QrPayloadType.PLAIN_TEXT && findings.isEmpty()) {
            positiveIndicators.add("Plain text payload without executable triggers or URI schemes")
        }

        // Deduplicate findings by category + title
        val deduplicatedFindings = findings.distinctBy { "${it.category.name}:${it.title}" }

        return QrThreatEvaluationResult(
            findings = deduplicatedFindings,
            positiveIndicators = positiveIndicators.distinct(),
            detectedCategories = detectedCategories
        )
    }

    private fun evaluateMalformedThreats(
        parsed: ParsedQrPayload,
        rawLower: String,
        findings: MutableList<QrFinding>,
        detectedCategories: MutableSet<QrThreatCategory>
    ) {
        detectedCategories.add(QrThreatCategory.MALFORMED_WEAPONIZED)

        when {
            rawLower.startsWith("javascript:") -> {
                findings.add(
                    QrFinding(
                        id = UUID.randomUUID().toString(),
                        category = QrThreatCategory.MALFORMED_WEAPONIZED,
                        severity = QrFindingSeverity.CRITICAL,
                        title = "Embedded JavaScript URI Execution Scheme",
                        explanation = "QR contains a javascript: pseudourl designed for Cross-Site Scripting (XSS) or browser sandbox escape.",
                        evidence = parsed.rawPayload.take(120),
                        riskContribution = 50
                    )
                )
            }
            rawLower.startsWith("file:") || rawLower.startsWith("content:") -> {
                findings.add(
                    QrFinding(
                        id = UUID.randomUUID().toString(),
                        category = QrThreatCategory.MALFORMED_WEAPONIZED,
                        severity = QrFindingSeverity.CRITICAL,
                        title = "Local Device File / Content Provider Access Attempt",
                        explanation = "QR contains local file: or content: scheme attempting unauthorized access to on-device storage.",
                        evidence = parsed.rawPayload.take(120),
                        riskContribution = 50
                    )
                )
            }
            rawLower.startsWith("data:") -> {
                findings.add(
                    QrFinding(
                        id = UUID.randomUUID().toString(),
                        category = QrThreatCategory.MALFORMED_WEAPONIZED,
                        severity = QrFindingSeverity.HIGH,
                        title = "Embedded Data URI Payload",
                        explanation = "QR embeds raw data: content designed to bypass network perimeter inspection.",
                        evidence = parsed.rawPayload.take(120),
                        riskContribution = 35
                    )
                )
            }
            parsed.rawPayload.contains("\u0000") || parsed.rawPayload.contains("%00") -> {
                findings.add(
                    QrFinding(
                        id = UUID.randomUUID().toString(),
                        category = QrThreatCategory.MALFORMED_WEAPONIZED,
                        severity = QrFindingSeverity.CRITICAL,
                        title = "Null Byte Injection Detected in Barcode",
                        explanation = "Payload contains null byte control characters used in memory corruption or parser poisoning attacks.",
                        evidence = "Null byte sequence detected",
                        riskContribution = 50
                    )
                )
            }
            else -> {
                findings.add(
                    QrFinding(
                        id = UUID.randomUUID().toString(),
                        category = QrThreatCategory.MALFORMED_WEAPONIZED,
                        severity = QrFindingSeverity.HIGH,
                        title = "Unsupported / Weaponized Custom Scheme",
                        explanation = "QR code specifies an anomalous or dangerous custom URI scheme.",
                        evidence = parsed.rawPayload.take(80),
                        riskContribution = 30
                    )
                )
            }
        }
    }

    private fun evaluateUrlThreats(
        parsed: ParsedQrPayload,
        urlAnalyses: List<LinkAnalysisResult>,
        findings: MutableList<QrFinding>,
        positiveIndicators: MutableList<String>,
        detectedCategories: MutableSet<QrThreatCategory>
    ) {
        val allUrls = parsed.extractedUrls

        if (parsed.payloadType == QrPayloadType.URL_SHORTENER) {
            detectedCategories.add(QrThreatCategory.SUSPICIOUS_REDIRECT)
            findings.add(
                QrFinding(
                    id = UUID.randomUUID().toString(),
                    category = QrThreatCategory.SUSPICIOUS_REDIRECT,
                    severity = QrFindingSeverity.MEDIUM,
                    title = "URL Shortener Masking Real Destination",
                    explanation = "Shortened URL obscures the target domain, commonly leveraged in quishing campaigns.",
                    evidence = parsed.rawPayload,
                    riskContribution = 20
                )
            )
        }

        // Direct inspection of extracted URLs
        for (url in allUrls) {
            val lower = url.lowercase(Locale.ROOT)

            // Direct IP host
            if (Regex("^https?://(?:[0-9]{1,3}\\.){3}[0-9]{1,3}").containsMatchIn(lower)) {
                detectedCategories.add(QrThreatCategory.QUISHING)
                findings.add(
                    QrFinding(
                        id = UUID.randomUUID().toString(),
                        category = QrThreatCategory.QUISHING,
                        severity = QrFindingSeverity.HIGH,
                        title = "Raw IP Host Address URL",
                        explanation = "Destination URL uses a numeric IP address instead of an authenticated domain name.",
                        evidence = url,
                        riskContribution = 35
                    )
                )
            }

            // Punycode / Homoglyph
            if (lower.contains("xn--")) {
                detectedCategories.add(QrThreatCategory.QUISHING)
                findings.add(
                    QrFinding(
                        id = UUID.randomUUID().toString(),
                        category = QrThreatCategory.QUISHING,
                        severity = QrFindingSeverity.HIGH,
                        title = "Punycode Homoglyph Domain Impersonation",
                        explanation = "URL utilizes internationalized domain encoding to mimic well-known brand domains.",
                        evidence = url,
                        riskContribution = 40
                    )
                )
            }

            // Embedded Credentials / Authority Impersonation
            if (lower.contains("@") && (lower.startsWith("http://") || lower.startsWith("https://"))) {
                detectedCategories.add(QrThreatCategory.QUISHING)
                findings.add(
                    QrFinding(
                        id = UUID.randomUUID().toString(),
                        category = QrThreatCategory.QUISHING,
                        severity = QrFindingSeverity.HIGH,
                        title = "Deceptive URL Authority Impersonation",
                        explanation = "URL contains an '@' token used to disguise the real destination host behind fake authority credentials.",
                        evidence = url,
                        riskContribution = 40
                    )
                )
            }

            // Suspicious login/auth tokens in URL
            if (SUSPICIOUS_LOGIN_KEYWORDS.any { lower.contains(it) }) {
                detectedCategories.add(QrThreatCategory.QUISHING)
                findings.add(
                    QrFinding(
                        id = UUID.randomUUID().toString(),
                        category = QrThreatCategory.QUISHING,
                        severity = QrFindingSeverity.MEDIUM,
                        title = "Credential Harvesting / Account Verification Lure",
                        explanation = "URL contains authentication keywords typical of QR phishing (quishing) login traps.",
                        evidence = url,
                        riskContribution = 20
                    )
                )
            }
        }

        // Evaluate recursive Link Intelligence results
        for (analysis in urlAnalyses) {
            val riskAssessment = analysis.riskAssessment

            // Cross-domain redirect or downgrade
            analysis.redirectAnalysis?.let { redirect ->
                if (redirect.isHttpsDowngraded) {
                    detectedCategories.add(QrThreatCategory.SUSPICIOUS_REDIRECT)
                    findings.add(
                        QrFinding(
                            id = UUID.randomUUID().toString(),
                            category = QrThreatCategory.SUSPICIOUS_REDIRECT,
                            severity = QrFindingSeverity.HIGH,
                            title = "Insecure HTTPS-to-HTTP Downgrade Redirect",
                            explanation = "Redirect chain drops encryption, exposing transmitted data to interception.",
                            evidence = "${redirect.originalUrl} -> ${redirect.finalUrl}",
                            riskContribution = 35
                        )
                    )
                }
                if (redirect.isCrossDomainRedirect && redirect.totalHops > 1) {
                    detectedCategories.add(QrThreatCategory.SUSPICIOUS_REDIRECT)
                    findings.add(
                        QrFinding(
                            id = UUID.randomUUID().toString(),
                            category = QrThreatCategory.SUSPICIOUS_REDIRECT,
                            severity = QrFindingSeverity.LOW,
                            title = "Cross-Domain Redirect Trajectory",
                            explanation = "Redirect bounces across multiple distinct domain authorities.",
                            evidence = "Total hops: ${redirect.totalHops}",
                            riskContribution = 10
                        )
                    )
                }
            }

            // High/Critical Link Intelligence scores
            if (riskAssessment.level == LinkRiskLevel.CRITICAL) {
                detectedCategories.add(QrThreatCategory.QUISHING)
                findings.add(
                    QrFinding(
                        id = UUID.randomUUID().toString(),
                        category = QrThreatCategory.QUISHING,
                        severity = QrFindingSeverity.CRITICAL,
                        title = "Critical Phishing Threat Confirmed by Link Intelligence",
                        explanation = riskAssessment.summary,
                        evidence = "Target: ${analysis.targetUrl} (Score: ${riskAssessment.score}/100)",
                        riskContribution = 50
                    )
                )
            } else if (riskAssessment.level == LinkRiskLevel.HIGH) {
                detectedCategories.add(QrThreatCategory.QUISHING)
                findings.add(
                    QrFinding(
                        id = UUID.randomUUID().toString(),
                        category = QrThreatCategory.QUISHING,
                        severity = QrFindingSeverity.HIGH,
                        title = "High Phishing Threat Identified by Link Intelligence",
                        explanation = riskAssessment.summary,
                        evidence = "Target: ${analysis.targetUrl} (Score: ${riskAssessment.score}/100)",
                        riskContribution = 35
                    )
                )
            } else if (riskAssessment.level == LinkRiskLevel.LOW && analysis.normalizedUrl.scheme == "https") {
                positiveIndicators.add("Verified HTTPS destination: ${analysis.normalizedUrl.host}")
            }
        }
    }

    private fun evaluateIntentThreats(
        parsed: ParsedQrPayload,
        findings: MutableList<QrFinding>,
        detectedCategories: MutableSet<QrThreatCategory>
    ) {
        val intent = parsed.intentDetails ?: return
        detectedCategories.add(QrThreatCategory.MALICIOUS_INTENT)

        if (intent.isPrivilegedTarget) {
            findings.add(
                QrFinding(
                    id = UUID.randomUUID().toString(),
                    category = QrThreatCategory.MALICIOUS_INTENT,
                    severity = QrFindingSeverity.CRITICAL,
                    title = "Privileged Android System Intent Exploit",
                    explanation = "QR attempts to trigger restricted administrative action or invoke system package manager.",
                    evidence = "Action: ${intent.action}, Package: ${intent.packageTarget}, Component: ${intent.component}",
                    riskContribution = 50
                )
            )
        } else {
            findings.add(
                QrFinding(
                    id = UUID.randomUUID().toString(),
                    category = QrThreatCategory.MALICIOUS_INTENT,
                    severity = QrFindingSeverity.HIGH,
                    title = "Arbitrary Android Intent Execution Request",
                    explanation = "QR code attempts to launch a local application intent directly on the Android operating system.",
                    evidence = "Action: ${intent.action ?: "Unspecified"}, Package: ${intent.packageTarget ?: "Unspecified"}",
                    riskContribution = 30
                )
            )
        }
    }

    private fun evaluateSideloadingThreats(
        parsed: ParsedQrPayload,
        findings: MutableList<QrFinding>,
        detectedCategories: MutableSet<QrThreatCategory>
    ) {
        detectedCategories.add(QrThreatCategory.UNAUTHORIZED_SIDELOADING)

        if (containsApkDownload(parsed)) {
            findings.add(
                QrFinding(
                    id = UUID.randomUUID().toString(),
                    category = QrThreatCategory.UNAUTHORIZED_SIDELOADING,
                    severity = QrFindingSeverity.CRITICAL,
                    title = "Direct APK / Executable Package Download",
                    explanation = "QR triggers download of an Android APK binary outside of the official Google Play ecosystem.",
                    evidence = parsed.normalizedContent.take(120),
                    riskContribution = 50
                )
            )
        } else {
            findings.add(
                QrFinding(
                    id = UUID.randomUUID().toString(),
                    category = QrThreatCategory.UNAUTHORIZED_SIDELOADING,
                    severity = QrFindingSeverity.MEDIUM,
                    title = "External Application Store Lure",
                    explanation = "Payload targets an external application store package identifier.",
                    evidence = parsed.normalizedContent,
                    riskContribution = 20
                )
            )
        }
    }

    private fun evaluateTelephonyThreats(
        parsed: ParsedQrPayload,
        findings: MutableList<QrFinding>,
        positiveIndicators: MutableList<String>,
        detectedCategories: MutableSet<QrThreatCategory>
    ) {
        val tel = parsed.telephonyDetails ?: return

        if (tel.isCallForwardingExploit) {
            detectedCategories.add(QrThreatCategory.PREMIUM_CALL_EXPLOIT)
            findings.add(
                QrFinding(
                    id = UUID.randomUUID().toString(),
                    category = QrThreatCategory.PREMIUM_CALL_EXPLOIT,
                    severity = QrFindingSeverity.CRITICAL,
                    title = "Unconditional Call Forwarding Exploit (*21*)",
                    explanation = "QR code initiates call forwarding hijack (*21* / *72), enabling attacker to intercept voice calls and SMS 2FA.",
                    evidence = "Dialer String: ${tel.phoneNumber}",
                    riskContribution = 50
                )
            )
        } else if (tel.isUssdOrDtmf) {
            detectedCategories.add(QrThreatCategory.PREMIUM_CALL_EXPLOIT)
            findings.add(
                QrFinding(
                    id = UUID.randomUUID().toString(),
                    category = QrThreatCategory.PREMIUM_CALL_EXPLOIT,
                    severity = QrFindingSeverity.HIGH,
                    title = "USSD / MMI Service Code Injection",
                    explanation = "Payload executes carrier-level USSD sequences that can alter device configuration or SIM settings.",
                    evidence = "Sequence: ${tel.phoneNumber}",
                    riskContribution = 35
                )
            )
        } else {
            val digits = tel.phoneNumber.filter { it.isDigit() }
            if (digits.startsWith("1900") || digits.startsWith("900") || digits.startsWith("976")) {
                detectedCategories.add(QrThreatCategory.PREMIUM_CALL_EXPLOIT)
                findings.add(
                    QrFinding(
                        id = UUID.randomUUID().toString(),
                        category = QrThreatCategory.PREMIUM_CALL_EXPLOIT,
                        severity = QrFindingSeverity.HIGH,
                        title = "Premium-Rate Toll Telephony Number",
                        explanation = "Payload initiates a call to a premium toll line that incurs high per-minute charges.",
                        evidence = "Target: ${tel.phoneNumber}",
                        riskContribution = 35
                    )
                )
            } else {
                positiveIndicators.add("Standard telephone number format without USSD or premium toll prefixes")
            }
        }
    }

    private fun evaluateSmsThreats(
        parsed: ParsedQrPayload,
        findings: MutableList<QrFinding>,
        positiveIndicators: MutableList<String>,
        detectedCategories: MutableSet<QrThreatCategory>
    ) {
        val sms = parsed.smsDetails ?: return
        val bodyLower = sms.body?.lowercase(Locale.ROOT) ?: ""

        if (sms.isPremiumShortcode) {
            detectedCategories.add(QrThreatCategory.SMS_SCAM_TRIGGER)
            findings.add(
                QrFinding(
                    id = UUID.randomUUID().toString(),
                    category = QrThreatCategory.SMS_SCAM_TRIGGER,
                    severity = QrFindingSeverity.HIGH,
                    title = "Automated Premium SMS Shortcode Dispatch",
                    explanation = "Prepopulates SMS to a commercial shortcode ($sms.recipient) that may enroll victim in recurring billing.",
                    evidence = "Recipient: ${sms.recipient}, Body: ${sms.body ?: "Empty"}",
                    riskContribution = 35
                )
            )
        }

        if (bodyLower.contains("password") || bodyLower.contains("pin") ||
            bodyLower.contains("otp") || bodyLower.contains("credential")
        ) {
            detectedCategories.add(QrThreatCategory.SMS_SCAM_TRIGGER)
            findings.add(
                QrFinding(
                    id = UUID.randomUUID().toString(),
                    category = QrThreatCategory.SMS_SCAM_TRIGGER,
                    severity = QrFindingSeverity.HIGH,
                    title = "SMS Credential / OTP Exfiltration Lure",
                    explanation = "Pre-configured SMS message requests or transmits confidential verification credentials.",
                    evidence = "Body: ${sms.body}",
                    riskContribution = 30
                )
            )
        } else if (!sms.isPremiumShortcode) {
            positiveIndicators.add("Standard SMS recipient without premium shortcode prefixes")
        }
    }

    private fun evaluateWifiThreats(
        parsed: ParsedQrPayload,
        findings: MutableList<QrFinding>,
        positiveIndicators: MutableList<String>,
        detectedCategories: MutableSet<QrThreatCategory>
    ) {
        val wifi = parsed.wifiDetails ?: return
        val typeLower = wifi.encryptionType.lowercase(Locale.ROOT)
        val ssidLower = wifi.ssid.lowercase(Locale.ROOT)

        if (wifi.ssid.isBlank()) {
            detectedCategories.add(QrThreatCategory.ROGUE_WIFI_CONFIG)
            findings.add(
                QrFinding(
                    id = UUID.randomUUID().toString(),
                    category = QrThreatCategory.ROGUE_WIFI_CONFIG,
                    severity = QrFindingSeverity.HIGH,
                    title = "Malformed / Missing Wi-Fi Network Name (SSID)",
                    explanation = "Wi-Fi configuration payload lacks an SSID identifier, which can trigger undefined connection attempts.",
                    evidence = parsed.rawPayload.take(80),
                    riskContribution = 30
                )
            )
        }

        if (typeLower == "nopass" || typeLower == "none" || wifi.password.isBlank()) {
            detectedCategories.add(QrThreatCategory.ROGUE_WIFI_CONFIG)
            findings.add(
                QrFinding(
                    id = UUID.randomUUID().toString(),
                    category = QrThreatCategory.ROGUE_WIFI_CONFIG,
                    severity = QrFindingSeverity.HIGH,
                    title = "Unencrypted Open Wi-Fi Network",
                    explanation = "Configures connection to an unencrypted Wi-Fi access point vulnerable to Man-In-The-Middle eavesdropping.",
                    evidence = "SSID: ${wifi.ssid}, Security: ${wifi.encryptionType}",
                    riskContribution = 35
                )
            )
        } else if (typeLower == "wep") {
            detectedCategories.add(QrThreatCategory.ROGUE_WIFI_CONFIG)
            findings.add(
                QrFinding(
                    id = UUID.randomUUID().toString(),
                    category = QrThreatCategory.ROGUE_WIFI_CONFIG,
                    severity = QrFindingSeverity.MEDIUM,
                    title = "Deprecated & Insecure WEP Encryption",
                    explanation = "WEP cipher is cryptographically broken and easily cracked within minutes.",
                    evidence = "Security: WEP",
                    riskContribution = 25
                )
            )
        } else {
            positiveIndicators.add("Protected Wi-Fi network utilizing WPA/WPA2/WPA3 enterprise encryption")
        }

        if (HONEYPOT_SSID_KEYWORDS.any { ssidLower.contains(it) }) {
            detectedCategories.add(QrThreatCategory.ROGUE_WIFI_CONFIG)
            findings.add(
                QrFinding(
                    id = UUID.randomUUID().toString(),
                    category = QrThreatCategory.ROGUE_WIFI_CONFIG,
                    severity = QrFindingSeverity.MEDIUM,
                    title = "Public Honeypot Wi-Fi Identifier Signature",
                    explanation = "SSID matches common rogue public access point patterns designed to deceive users.",
                    evidence = "SSID: ${wifi.ssid}",
                    riskContribution = 20
                )
            )
        }
    }

    private fun evaluateUpiThreats(
        parsed: ParsedQrPayload,
        findings: MutableList<QrFinding>,
        positiveIndicators: MutableList<String>,
        detectedCategories: MutableSet<QrThreatCategory>
    ) {
        val upi = parsed.upiDetails ?: return
        val noteLower = upi.transactionNote?.lowercase(Locale.ROOT) ?: ""

        if (upi.payeeVpa.isBlank() || !upi.payeeVpa.contains("@")) {
            detectedCategories.add(QrThreatCategory.PAYMENT_HIJACK)
            findings.add(
                QrFinding(
                    id = UUID.randomUUID().toString(),
                    category = QrThreatCategory.PAYMENT_HIJACK,
                    severity = QrFindingSeverity.HIGH,
                    title = "Malformed / Deceptive UPI Payee VPA",
                    explanation = "Payment QR lacks a valid Virtual Payment Address (VPA) structure.",
                    evidence = "Payee VPA: ${upi.payeeVpa}",
                    riskContribution = 35
                )
            )
        }

        // Reverse payment scam detection
        if (REVERSE_PAYMENT_LURES.any { noteLower.contains(it) }) {
            detectedCategories.add(QrThreatCategory.PAYMENT_HIJACK)
            findings.add(
                QrFinding(
                    id = UUID.randomUUID().toString(),
                    category = QrThreatCategory.PAYMENT_HIJACK,
                    severity = QrFindingSeverity.CRITICAL,
                    title = "Reverse UPI Payment Scam Lure",
                    explanation = "Note promises incoming refund or prize, but scanning and entering PIN will debit funds from victim.",
                    evidence = "Note: ${upi.transactionNote}, Amount: ${upi.amount ?: 0.0}",
                    riskContribution = 50
                )
            )
        }

        if (upi.amount != null && upi.amount > 50_000.0) {
            findings.add(
                QrFinding(
                    id = UUID.randomUUID().toString(),
                    category = QrThreatCategory.PAYMENT_HIJACK,
                    severity = QrFindingSeverity.MEDIUM,
                    title = "High-Value Transaction Request",
                    explanation = "QR requests an unusually large instant money transfer (${upi.amount} ${upi.currency ?: "INR"}).",
                    evidence = "Amount: ${upi.amount}",
                    riskContribution = 15
                )
            )
        }

        if (!upi.merchantCode.isNullOrBlank()) {
            positiveIndicators.add("Registered UPI merchant identifier present: ${upi.merchantCode}")
        } else if (upi.payeeVpa.isNotBlank() && upi.payeeVpa.contains("@")) {
            positiveIndicators.add("Standard peer-to-peer or merchant UPI payment address")
        }
    }

    private fun evaluateCryptoThreats(
        parsed: ParsedQrPayload,
        findings: MutableList<QrFinding>,
        detectedCategories: MutableSet<QrThreatCategory>
    ) {
        val crypto = parsed.cryptoDetails ?: return
        detectedCategories.add(QrThreatCategory.CRYPTO_THEFT)

        findings.add(
            QrFinding(
                id = UUID.randomUUID().toString(),
                category = QrThreatCategory.CRYPTO_THEFT,
                severity = QrFindingSeverity.MEDIUM,
                title = "Irreversible ${crypto.cryptocurrency} Transfer Address",
                explanation = "Cryptocurrency blockchain transactions cannot be cancelled or reversed once dispatched.",
                evidence = "Currency: ${crypto.cryptocurrency}, Address: ${crypto.address}",
                riskContribution = 20
            )
        )
    }

    private fun evaluateContactThreats(
        parsed: ParsedQrPayload,
        urlAnalyses: List<LinkAnalysisResult>,
        findings: MutableList<QrFinding>,
        positiveIndicators: MutableList<String>,
        detectedCategories: MutableSet<QrThreatCategory>
    ) {
        val contact = parsed.contactDetails ?: return

        if (contact.urls.isNotEmpty()) {
            detectedCategories.add(QrThreatCategory.CONTACT_EXPLOITATION)
            val hasHighRiskUrl = urlAnalyses.any {
                it.riskAssessment.level == LinkRiskLevel.HIGH || it.riskAssessment.level == LinkRiskLevel.CRITICAL
            }

            if (hasHighRiskUrl) {
                findings.add(
                    QrFinding(
                        id = UUID.randomUUID().toString(),
                        category = QrThreatCategory.CONTACT_EXPLOITATION,
                        severity = QrFindingSeverity.CRITICAL,
                        title = "Phishing URL Embedded in Contact Card",
                        explanation = "vCard contains high-risk hyperlinks targeting credential theft.",
                        evidence = "Embedded URLs: ${contact.urls.joinToString(", ")}",
                        riskContribution = 50
                    )
                )
            } else {
                findings.add(
                    QrFinding(
                        id = UUID.randomUUID().toString(),
                        category = QrThreatCategory.CONTACT_EXPLOITATION,
                        severity = QrFindingSeverity.LOW,
                        title = "Embedded Web Link in Contact Card",
                        explanation = "Contact card contains external hyperlink requiring scrutiny before opening.",
                        evidence = "URLs: ${contact.urls.joinToString(", ")}",
                        riskContribution = 10
                    )
                )
            }
        } else {
            positiveIndicators.add("Clean vCard / MECARD contact without embedded hyperlinks or scripts")
        }
    }

    private fun evaluateObfuscatedThreats(
        parsed: ParsedQrPayload,
        findings: MutableList<QrFinding>,
        detectedCategories: MutableSet<QrThreatCategory>
    ) {
        val obf = parsed.obfuscatedDetails ?: return
        detectedCategories.add(QrThreatCategory.OBFUSCATED_PAYLOAD)

        if (obf.containsEmbeddedPayload) {
            findings.add(
                QrFinding(
                    id = UUID.randomUUID().toString(),
                    category = QrThreatCategory.OBFUSCATED_PAYLOAD,
                    severity = QrFindingSeverity.CRITICAL,
                    title = "Weaponized Obfuscated Payload Execution Script",
                    explanation = "Base64 payload decodes into embedded URLs, shell commands, or script execution tokens.",
                    evidence = "Decoded: ${obf.decodedPreview ?: "N/A"}",
                    riskContribution = 50
                )
            )
        } else {
            findings.add(
                QrFinding(
                    id = UUID.randomUUID().toString(),
                    category = QrThreatCategory.OBFUSCATED_PAYLOAD,
                    severity = QrFindingSeverity.MEDIUM,
                    title = "Base64 Encoded Content",
                    explanation = "Payload hides actual text behind Base64 encoding.",
                    evidence = "Length: ${parsed.rawPayload.length} chars",
                    riskContribution = 20
                )
            )
        }
    }

    private fun containsApkDownload(parsed: ParsedQrPayload): Boolean {
        val lower = parsed.rawPayload.lowercase(Locale.ROOT)
        return Regex("""\.(apk|xapk|apks|dex)(\?|#|$)""").containsMatchIn(lower) ||
                lower.contains("application/vnd.android.package-archive")
    }
}
