package com.cybernexus.ai.domain.opportunity.model

import com.cybernexus.ai.domain.link.model.AiSupplementaryAssessment
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult
import com.cybernexus.ai.domain.qr.model.QrAnalysisResult

/**
 * High-level categories of deceptive opportunity and recruitment schemes.
 */
enum class OpportunityFraudCategory(val title: String, val description: String) {
    PONZI_INVESTMENT_FRAUD(
        "Ponzi & High-Yield Investment Fraud",
        "Deceptive promises of guaranteed profits, impossible daily/weekly yields, or risk-free investment returns."
    ),
    ADVANCE_FEE_EMPLOYMENT(
        "Advance-Fee Recruitment Fraud",
        "Demands upfront payments for registration, training kits, equipment deposits, or fake vendor checks."
    ),
    MLM_PYRAMID_SCHEME(
        "MLM & Pyramid Scheme",
        "Compensation structure primarily dependent on recruiting downstream participants rather than genuine products."
    ),
    IDENTITY_IMPERSONATION(
        "Recruiter & Corporate Identity Risk",
        "Free or mismatched email domains falsely claiming to represent established enterprises."
    ),
    OFF_PLATFORM_REDIRECTION(
        "Suspicious Off-Platform Redirection",
        "Pressure to move communication off official channels into unmonitored encrypted chats (Telegram, WhatsApp)."
    ),
    TASK_REVIEW_MANIPULATION(
        "Task & Review Manipulation Fraud",
        "App rating or video liking gigs requiring prepaid account top-ups or withdrawal unlock fees."
    )
}

/**
 * Severity grading for individual opportunity audit findings.
 */
enum class OpportunityFindingSeverity(val weight: Int) {
    INFO(0),
    LOW(5),
    MEDIUM(15),
    HIGH(30),
    CRITICAL(50)
}

/**
 * Granular explainable finding discovered during deterministic opportunity analysis.
 */
data class OpportunityFinding(
    val id: String,
    val category: OpportunityFraudCategory,
    val severity: OpportunityFindingSeverity,
    val title: String,
    val explanation: String,
    val evidence: String,
    val riskContribution: Int
)

/**
 * Standardized risk classification levels for analyzed recruitment and investment opportunities.
 */
enum class OpportunityRiskLevel(val displayName: String, val minScore: Int, val maxScore: Int) {
    LOW("Low Risk", 0, 19),
    GUARDED("Guarded Risk", 20, 39),
    MEDIUM("Medium Risk", 40, 59),
    HIGH("High Risk", 60, 79),
    CRITICAL("Critical Risk", 80, 100);

    companion object {
        fun fromScore(score: Int): OpportunityRiskLevel = when {
            score >= 80 -> CRITICAL
            score >= 60 -> HIGH
            score >= 40 -> MEDIUM
            score >= 20 -> GUARDED
            else -> LOW
        }
    }
}

/**
 * Types of payment instruments or instructions identified in the opportunity text.
 */
enum class OpportunityPaymentType(val label: String) {
    UPI("UPI VPA"),
    CRYPTO("Cryptocurrency Wallet"),
    GIFT_CARD("Gift Card"),
    CHEQUE("Check / Cheque"),
    BANK_TRANSFER("Wire / Bank Transfer"),
    OTHER("Payment Instruction")
}

/**
 * Parsed payment details with strict privacy boundary flags.
 */
data class OpportunityPaymentDetail(
    val type: OpportunityPaymentType,
    val addressOrInstruction: String,
    val isQuarantinedAsStrictlyLocal: Boolean = false
)

/**
 * Parsed external communication channel reference.
 */
data class OpportunityCommunicationChannel(
    val platform: String,
    val handleOrLink: String
)

/**
 * Structured entities extracted and normalized from opportunity input.
 */
data class ExtractedOpportunityData(
    val companyNames: List<String> = emptyList(),
    val recruiterNames: List<String> = emptyList(),
    val jobTitles: List<String> = emptyList(),
    val jobDescriptions: List<String> = emptyList(),
    val recruiterEmails: List<String> = emptyList(),
    val recruiterDomains: List<String> = emptyList(),
    val compensationClaims: List<String> = emptyList(),
    val feeDemands: List<String> = emptyList(),
    val paymentDetails: List<OpportunityPaymentDetail> = emptyList(),
    val extractedUrls: List<String> = emptyList(),
    val communicationChannels: List<OpportunityCommunicationChannel> = emptyList(),
    val referralTerms: List<String> = emptyList(),
    val qrOrPaymentPayloads: List<String> = emptyList()
)

/**
 * Explainable deterministic risk assessment synthesized for an opportunity.
 */
data class OpportunityRiskAssessment(
    val score: Int,
    val level: OpportunityRiskLevel,
    val summary: String,
    val recommendedAction: String,
    val findings: List<OpportunityFinding>,
    val positiveIndicators: List<String>,
    val detectedCategories: Set<OpportunityFraudCategory>,
    val isIncompleteVerification: Boolean = false,
    val incompleteVerificationReason: String? = null
)

/**
 * Complete immutable audit result of an Opportunity X-Ray inspection.
 */
data class OpportunityAnalysisResult(
    val id: String,
    val companyInput: String?,
    val rawContent: String,
    val extractedData: ExtractedOpportunityData,
    val urlAnalyses: List<LinkAnalysisResult> = emptyList(),
    val qrAnalyses: List<QrAnalysisResult> = emptyList(),
    val findings: List<OpportunityFinding> = emptyList(),
    val riskAssessment: OpportunityRiskAssessment,
    val aiAssessment: AiSupplementaryAssessment? = null,
    val analyzedAtMs: Long = System.currentTimeMillis()
)
