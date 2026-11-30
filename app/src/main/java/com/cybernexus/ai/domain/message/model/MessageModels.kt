package com.cybernexus.ai.domain.message.model

import com.cybernexus.ai.domain.link.model.AiSupplementaryAssessment
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult

/**
 * Languages supported by the Message Intelligence detection engine.
 */
enum class DetectedLanguage(val displayName: String, val isoCode: String) {
    ENGLISH("English", "en"),
    TAMIL("Tamil", "ta"),
    SPANISH("Spanish", "es"),
    FRENCH("French", "fr"),
    MIXED("Mixed / Multilingual", "multi"),
    UNKNOWN("Unknown", "und")
}

/**
 * 13 Threat Categories evaluated across multilingual message communications.
 */
enum class MessageThreatCategory(val title: String, val description: String) {
    SMS_SCAM(
        "SMS Scam / Smishing",
        "Deceptive SMS crafted to mislead recipients through deceptive pretexts."
    ),
    FAKE_OTP(
        "Fake OTP Request",
        "Attempts to harvest, solicit, or intercept one-time verification passwords."
    ),
    BANK_IMPERSONATION(
        "Bank & Financial Impersonation",
        "Unauthorized imitation of legitimate banks or financial institutions."
    ),
    PAYMENT_FRAUD(
        "Payment & Transfer Scam",
        "Fraudulent fund transfers, advance fee schemes, fake refunds, or wire demands."
    ),
    UPI_FRAUD(
        "UPI & QR Payment Fraud",
        "Deceptive prompts to enter UPI PINs or scan QR codes under false pretenses of receiving money."
    ),
    PHISHING_LINK(
        "Embedded Malicious Link",
        "Presence of deceptive, shortened, or malicious hyperlinks intended to steal data."
    ),
    ACCOUNT_SUSPENSION_KYC(
        "Fake Suspension & KYC Lure",
        "Fabricated threats of account closure, freeze, or urgent mandatory KYC updates."
    ),
    PRIZE_LOTTERY(
        "Prize & Lottery Fraud",
        "Fictitious prize claims, lucky draw rewards, or lottery payouts demanding fees."
    ),
    JOB_FRAUD(
        "Employment & Work Scam",
        "Unrealistic part-time, online task, or high-income work-from-home offers."
    ),
    DELIVERY_SCAM(
        "Package Delivery Lure",
        "Bogus parcel delivery failures, unpaid customs fee demands, or address update links."
    ),
    URGENT_DEMAND(
        "Urgent Demand & Extortion",
        "Artificial urgency, threats of immediate police/legal action, or extortionary claims."
    ),
    SOCIAL_ENGINEERING(
        "Social Engineering & Manipulation",
        "Psychological levers exploiting fear, greed, authority, or emotional distress."
    ),
    SUSPICIOUS_SENDER(
        "Suspicious Sender Header",
        "Anomalous sender identifiers, mismatched country codes, or spoofed alphanumeric headers."
    )
}

/**
 * Severity grading for individual message findings.
 */
enum class MessageFindingSeverity(val weight: Int) {
    INFO(0),
    LOW(5),
    MEDIUM(15),
    HIGH(30),
    CRITICAL(50)
}

/**
 * Explainable finding identified during deterministic heuristic analysis.
 */
data class MessageFinding(
    val id: String,
    val category: MessageThreatCategory,
    val severity: MessageFindingSeverity,
    val title: String,
    val explanation: String,
    val evidence: String,
    val riskContribution: Int
)

/**
 * Standardized risk classification levels for analyzed messages.
 */
enum class MessageRiskLevel(val displayName: String, val minScore: Int, val maxScore: Int) {
    LOW("Low Risk", 0, 19),
    GUARDED("Guarded", 20, 39),
    MEDIUM("Medium Risk", 40, 59),
    HIGH("High Risk", 60, 79),
    CRITICAL("Critical Risk", 80, 100);

    companion object {
        fun fromScore(score: Int): MessageRiskLevel = when {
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
data class MessageRiskAssessment(
    val score: Int,
    val level: MessageRiskLevel,
    val summary: String,
    val recommendedAction: String,
    val findings: List<MessageFinding>,
    val positiveIndicators: List<String>,
    val threatCategoriesDetected: Set<MessageThreatCategory>
)

/**
 * Complete immutable result of a Message Intelligence inspection.
 */
data class MessageAnalysisResult(
    val id: String,
    val rawMessage: String,
    val sender: String?,
    val detectedLanguage: DetectedLanguage,
    val languageConfidence: Float,
    val extractedUrls: List<String>,
    val urlAnalyses: List<LinkAnalysisResult>,
    val findings: List<MessageFinding>,
    val riskAssessment: MessageRiskAssessment,
    val aiAssessment: AiSupplementaryAssessment?,
    val analyzedAtMs: Long
)
