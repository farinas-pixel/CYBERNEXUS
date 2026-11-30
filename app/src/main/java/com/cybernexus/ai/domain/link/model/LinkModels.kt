package com.cybernexus.ai.domain.link.model

/**
 * Safely parsed and normalized URL representation with security indicators.
 */
data class NormalizedUrl(
    val rawInput: String,
    val scheme: String,
    val host: String,
    val port: Int,
    val path: String,
    val query: String?,
    val fragment: String?,
    val isIpAddress: Boolean,
    val isIpv6: Boolean,
    val isPrivateOrLoopback: Boolean,
    val isUnusualPort: Boolean,
    val hasUserInfo: Boolean,
    val userInfoText: String?,
    val hasPunycode: Boolean,
    val punycodeDecodedHost: String?,
    val subdomainCount: Int,
    val fullUrl: String
)

/**
 * Categories of security findings identified during link analysis.
 */
enum class UrlFindingCategory(val title: String) {
    STRUCTURE("URL Structure"),
    HOSTNAME("Hostname Analysis"),
    SCHEME("Scheme Security"),
    PATH("Path & Resource"),
    QUERY("Query & Credential"),
    REDIRECT("Redirect Dynamics"),
    DOMAIN_INTEL("Domain Intelligence"),
    BRAND_IMPERSONATION("Brand Spoofing")
}

/**
 * Severity level of an individual security finding.
 */
enum class FindingSeverity(val weight: Int) {
    INFO(0),
    LOW(5),
    MEDIUM(15),
    HIGH(30),
    CRITICAL(50)
}

/**
 * Individual explainable finding discovered during link inspection.
 */
data class UrlFinding(
    val id: String,
    val category: UrlFindingCategory,
    val severity: FindingSeverity,
    val title: String,
    val explanation: String,
    val evidence: String,
    val riskContribution: Int
)

/**
 * Record of an individual redirect hop in a redirect chain.
 */
data class RedirectHop(
    val hopNumber: Int,
    val fromUrl: String,
    val toUrl: String,
    val statusCode: Int,
    val isCrossDomain: Boolean,
    val isHttpsDowngrade: Boolean,
    val isPrivateDestination: Boolean
)

/**
 * Complete evaluation of a URL's redirect trajectory.
 */
data class RedirectAnalysisResult(
    val originalUrl: String,
    val finalUrl: String,
    val hops: List<RedirectHop>,
    val totalHops: Int,
    val isLoopDetected: Boolean,
    val isDepthExceeded: Boolean,
    val isHttpsDowngraded: Boolean,
    val isCrossDomainRedirect: Boolean,
    val isSafelyInspected: Boolean,
    val unverifiedReason: String? = null
)

/**
 * Authoritative domain intelligence collected safely.
 */
data class DomainIntelligenceResult(
    val host: String,
    val registrableDomain: String,
    val resolvedIps: List<String>,
    val isDnsResolved: Boolean,
    val isTlsValid: Boolean?,
    val tlsIssuer: String? = null,
    val tlsSubject: String? = null,
    val tlsExpiry: String? = null,
    val isHostnameMismatch: Boolean = false,
    val unverifiedReason: String? = null
)

/**
 * Standardized risk classification levels for analyzed links.
 */
enum class LinkRiskLevel(val displayName: String, val minScore: Int, val maxScore: Int) {
    LOW("Low Risk", 0, 19),
    GUARDED("Guarded", 20, 39),
    MEDIUM("Medium Risk", 40, 59),
    HIGH("High Risk", 60, 79),
    CRITICAL("Critical Risk", 80, 100);

    companion object {
        fun fromScore(score: Int): LinkRiskLevel = when {
            score >= 80 -> CRITICAL
            score >= 60 -> HIGH
            score >= 40 -> MEDIUM
            score >= 20 -> GUARDED
            else -> LOW
        }
    }
}

/**
 * Comprehensive risk score synthesis and explainable verdict.
 */
data class LinkRiskAssessment(
    val score: Int,
    val level: LinkRiskLevel,
    val summary: String,
    val recommendedAction: String,
    val findings: List<UrlFinding>,
    val positiveIndicators: List<String>,
    val unverifiedChecks: List<String>
)

/**
 * Supplementary interpretation provided by the Hybrid AI Orchestrator.
 */
data class AiSupplementaryAssessment(
    val provider: String,
    val status: String,
    val content: String?,
    val confidenceScore: Float?,
    val latencyMs: Long
)

/**
 * Complete immutable result of a Link Intelligence inspection.
 */
data class LinkAnalysisResult(
    val id: String,
    val targetUrl: String,
    val normalizedUrl: NormalizedUrl,
    val structureFindings: List<UrlFinding>,
    val redirectAnalysis: RedirectAnalysisResult?,
    val domainIntelligence: DomainIntelligenceResult?,
    val riskAssessment: LinkRiskAssessment,
    val aiAssessment: AiSupplementaryAssessment?,
    val analyzedAtMs: Long
)
