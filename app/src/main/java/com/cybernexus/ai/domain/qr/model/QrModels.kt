package com.cybernexus.ai.domain.qr.model

import com.cybernexus.ai.domain.link.model.AiSupplementaryAssessment
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult

/**
 * Supported classification categories for parsed QR payloads.
 */
enum class QrPayloadType(val displayName: String) {
    URL("Web URL / Hyperlink"),
    URL_SHORTENER("Shortened URL / Redirect"),
    TELEPHONY("Telephony Call / USSD"),
    SMS("SMS / Messaging Action"),
    ANDROID_INTENT("Android System Intent"),
    MARKET_APP("Application Package / Store"),
    WIFI("Wi-Fi Network Configuration"),
    UPI_PAYMENT("UPI Payment Request"),
    CRYPTO("Cryptocurrency Address"),
    CONTACT("vCard / MECARD Contact"),
    PLAIN_TEXT("Plain Text Content"),
    BASE64_OBFUSCATED("Base64 / Obfuscated Payload"),
    MALFORMED_UNSUPPORTED("Malformed / Dangerous Scheme")
}

/**
 * Parsed Wi-Fi configuration parameters.
 */
data class WifiQrDetails(
    val ssid: String,
    val encryptionType: String,
    val password: String,
    val isHidden: Boolean
)

/**
 * Parsed Unified Payments Interface (UPI) payment parameters.
 */
data class UpiQrDetails(
    val payeeVpa: String,
    val payeeName: String?,
    val amount: Double?,
    val currency: String?,
    val transactionRef: String?,
    val merchantCode: String?,
    val transactionNote: String?,
    val embeddedUrl: String?
)

/**
 * Parsed cryptocurrency payment parameters.
 */
data class CryptoQrDetails(
    val cryptocurrency: String,
    val address: String,
    val amount: String?,
    val label: String?,
    val message: String?
)

/**
 * Parsed contact payload parameters (vCard / MECARD).
 */
data class ContactQrDetails(
    val name: String?,
    val organization: String?,
    val phoneNumber: String?,
    val email: String?,
    val urls: List<String>,
    val address: String?,
    val note: String?
)

/**
 * Parsed telephony call parameters.
 */
data class TelephonyQrDetails(
    val phoneNumber: String,
    val isUssdOrDtmf: Boolean,
    val isCallForwardingExploit: Boolean
)

/**
 * Parsed SMS messaging parameters.
 */
data class SmsQrDetails(
    val recipient: String,
    val body: String?,
    val isPremiumShortcode: Boolean
)

/**
 * Parsed Android Intent parameters.
 */
data class IntentQrDetails(
    val action: String?,
    val packageTarget: String?,
    val component: String?,
    val scheme: String?,
    val categories: List<String>,
    val extras: Map<String, String>,
    val isPrivilegedTarget: Boolean
)

/**
 * Parsed obfuscated or encoded content parameters.
 */
data class ObfuscatedQrDetails(
    val encodingType: String,
    val decodedPreview: String?,
    val isDecodable: Boolean,
    val containsEmbeddedPayload: Boolean
)

/**
 * Structured parsed QR representation preserving original evidence.
 */
data class ParsedQrPayload(
    val rawPayload: String,
    val payloadType: QrPayloadType,
    val normalizedContent: String,
    val extractedUrls: List<String> = emptyList(),
    val wifiDetails: WifiQrDetails? = null,
    val upiDetails: UpiQrDetails? = null,
    val cryptoDetails: CryptoQrDetails? = null,
    val contactDetails: ContactQrDetails? = null,
    val telephonyDetails: TelephonyQrDetails? = null,
    val smsDetails: SmsQrDetails? = null,
    val intentDetails: IntentQrDetails? = null,
    val obfuscatedDetails: ObfuscatedQrDetails? = null
)

/**
 * Specific threat categories evaluated across QR payloads.
 */
enum class QrThreatCategory(val title: String, val description: String) {
    QUISHING(
        "Quishing / Phishing URL",
        "QR code directs victim to a credential-harvesting portal or deceptive website."
    ),
    SUSPICIOUS_REDIRECT(
        "Deceptive Shortener / Open Redirect",
        "Obfuscates destination host behind URL shorteners or arbitrary redirection chains."
    ),
    MALICIOUS_INTENT(
        "Privileged Android Intent",
        "Payload attempts to dispatch unsafe system intents, component hijacks, or administrative triggers."
    ),
    UNAUTHORIZED_SIDELOADING(
        "Unknown App Sideloading / APK Download",
        "Triggers installation of unverified APK packages or third-party app repositories."
    ),
    PREMIUM_CALL_EXPLOIT(
        "Premium Telephony / USSD Call Hijack",
        "Executes dialer actions to toll lines, call forwarding (*21*), or secret USSD menus."
    ),
    SMS_SCAM_TRIGGER(
        "Automated Premium SMS Scam",
        "Forces dispatch of SMS to premium rate shortcodes or scam verification centers."
    ),
    ROGUE_WIFI_CONFIG(
        "Insecure / Rogue Wi-Fi Configuration",
        "Connects device to unencrypted open networks, broken WEP, or spoofed public hotspots."
    ),
    PAYMENT_HIJACK(
        "Fraudulent UPI / Reverse Payment Scam",
        "Manipulates payment details, requests authorization PINs, or uses spoofed VPAs."
    ),
    CRYPTO_THEFT(
        "Unverified Crypto Transfer",
        "Directs irreversible cryptocurrency funds to unverified recipient addresses."
    ),
    CONTACT_EXPLOITATION(
        "Weaponized Contact / Phishing VCard",
        "Contact card containing embedded phishing links or exploit strings."
    ),
    OBFUSCATED_PAYLOAD(
        "Base64 / Obfuscated Content",
        "Hidden payload concealed through multi-layer encoding or command injection tokens."
    ),
    MALFORMED_WEAPONIZED(
        "Malformed / Dangerous Scheme",
        "Exploitative URI schemes (javascript:, file:, data:) or corrupted control characters."
    )
}

/**
 * Severity grading for individual QR security findings.
 */
enum class QrFindingSeverity(val weight: Int) {
    INFO(0),
    LOW(5),
    MEDIUM(15),
    HIGH(30),
    CRITICAL(50)
}

/**
 * Explainable finding discovered during deterministic heuristic QR analysis.
 */
data class QrFinding(
    val id: String,
    val category: QrThreatCategory,
    val severity: QrFindingSeverity,
    val title: String,
    val explanation: String,
    val evidence: String,
    val riskContribution: Int
)

/**
 * Standardized risk classification levels for analyzed QR payloads.
 */
enum class QrRiskLevel(val displayName: String, val minScore: Int, val maxScore: Int) {
    LOW("Low Risk", 0, 19),
    GUARDED("Guarded", 20, 39),
    MEDIUM("Medium Risk", 40, 59),
    HIGH("High Risk", 60, 79),
    CRITICAL("Critical Risk", 80, 100);

    companion object {
        fun fromScore(score: Int): QrRiskLevel = when {
            score >= 80 -> CRITICAL
            score >= 60 -> HIGH
            score >= 40 -> MEDIUM
            score >= 20 -> GUARDED
            else -> LOW
        }
    }
}

/**
 * Comprehensive deterministic risk score synthesis and explainable verdict.
 */
data class QrRiskAssessment(
    val score: Int,
    val level: QrRiskLevel,
    val summary: String,
    val recommendedAction: String,
    val findings: List<QrFinding>,
    val positiveIndicators: List<String>,
    val threatCategoriesDetected: Set<QrThreatCategory>,
    val isIncomplete: Boolean = false,
    val incompleteReason: String? = null
)

/**
 * Complete immutable result of a QR Shield inspection.
 */
data class QrAnalysisResult(
    val id: String,
    val parsedPayload: ParsedQrPayload,
    val urlAnalyses: List<LinkAnalysisResult>,
    val findings: List<QrFinding>,
    val riskAssessment: QrRiskAssessment,
    val aiAssessment: AiSupplementaryAssessment?,
    val analyzedAtMs: Long
)
