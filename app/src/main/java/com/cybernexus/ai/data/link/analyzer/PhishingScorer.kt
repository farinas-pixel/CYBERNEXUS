package com.cybernexus.ai.data.link.analyzer

import com.cybernexus.ai.domain.link.model.DomainIntelligenceResult
import com.cybernexus.ai.domain.link.model.FindingSeverity
import com.cybernexus.ai.domain.link.model.LinkRiskAssessment
import com.cybernexus.ai.domain.link.model.LinkRiskLevel
import com.cybernexus.ai.domain.link.model.NormalizedUrl
import com.cybernexus.ai.domain.link.model.RedirectAnalysisResult
import com.cybernexus.ai.domain.link.model.UrlFinding
import com.cybernexus.ai.domain.link.model.UrlFindingCategory

/**
 * Deterministic multi-signal phishing scorer synthesizing findings into a 0-100 risk assessment.
 */
object PhishingScorer {

    fun evaluate(
        normalizedUrl: NormalizedUrl,
        structureFindings: List<UrlFinding>,
        redirectAnalysis: RedirectAnalysisResult?,
        domainIntelligence: DomainIntelligenceResult?
    ): LinkRiskAssessment {
        val allFindings = structureFindings.toMutableList()
        val positiveIndicators = mutableListOf<String>()
        val unverifiedChecks = mutableListOf<String>()

        // 1. Incorporate Redirect Findings
        if (redirectAnalysis != null) {
            if (redirectAnalysis.isLoopDetected) {
                allFindings.add(
                    UrlFinding(
                        id = "REDIRECT_LOOP",
                        category = UrlFindingCategory.REDIRECT,
                        severity = FindingSeverity.HIGH,
                        title = "Redirect Loop Detected",
                        explanation = "Target URL redirects in an infinite or circular loop, typical of evasive bot-detection cloaking.",
                        evidence = "Loop across ${redirectAnalysis.totalHops} hops",
                        riskContribution = 30
                    )
                )
            }
            if (redirectAnalysis.isDepthExceeded) {
                allFindings.add(
                    UrlFinding(
                        id = "EXCESSIVE_REDIRECT_DEPTH",
                        category = UrlFindingCategory.REDIRECT,
                        severity = FindingSeverity.MEDIUM,
                        title = "Excessive Redirect Hops",
                        explanation = "URL traversed ${redirectAnalysis.totalHops}+ redirect hops before settling, attempting to evade static link analysis.",
                        evidence = "Hops: ${redirectAnalysis.totalHops}",
                        riskContribution = 20
                    )
                )
            }
            if (redirectAnalysis.isHttpsDowngraded) {
                allFindings.add(
                    UrlFinding(
                        id = "HTTPS_DOWNGRADE",
                        category = UrlFindingCategory.REDIRECT,
                        severity = FindingSeverity.HIGH,
                        title = "HTTPS to HTTP Encryption Downgrade",
                        explanation = "Redirect chain downgraded transport security from secure HTTPS to plaintext HTTP.",
                        evidence = "Original: ${redirectAnalysis.originalUrl} -> Final: ${redirectAnalysis.finalUrl}",
                        riskContribution = 35
                    )
                )
            }
            if (redirectAnalysis.isCrossDomainRedirect && redirectAnalysis.totalHops > 1) {
                allFindings.add(
                    UrlFinding(
                        id = "CROSS_DOMAIN_REDIRECT",
                        category = UrlFindingCategory.REDIRECT,
                        severity = FindingSeverity.MEDIUM,
                        title = "Cross-Domain Redirection Chain",
                        explanation = "The URL traverses multiple distinct second-level domains before reaching its final landing page.",
                        evidence = "Landing target: ${redirectAnalysis.finalUrl}",
                        riskContribution = 15
                    )
                )
            }

            if (!redirectAnalysis.isSafelyInspected && redirectAnalysis.unverifiedReason != null) {
                unverifiedChecks.add("Redirect Trajectory: ${redirectAnalysis.unverifiedReason}")
            } else if (redirectAnalysis.totalHops == 0) {
                positiveIndicators.add("Direct destination without intermediate redirect hops")
            }
        }

        // 2. Incorporate Domain Intelligence Findings
        if (domainIntelligence != null) {
            if (!domainIntelligence.isDnsResolved && !normalizedUrl.isPrivateOrLoopback) {
                allFindings.add(
                    UrlFinding(
                        id = "DNS_RESOLUTION_FAILURE",
                        category = UrlFindingCategory.DOMAIN_INTEL,
                        severity = FindingSeverity.MEDIUM,
                        title = "DNS Hostname Resolution Failure",
                        explanation = "Domain name '${domainIntelligence.host}' could not be resolved to an active IP address via DNS.",
                        evidence = "Host: ${domainIntelligence.host}",
                        riskContribution = 20
                    )
                )
            } else if (domainIntelligence.resolvedIps.isNotEmpty()) {
                positiveIndicators.add("Domain resolved to active DNS host: ${domainIntelligence.resolvedIps.first()}")
            }

            if (domainIntelligence.isHostnameMismatch) {
                allFindings.add(
                    UrlFinding(
                        id = "TLS_HOSTNAME_MISMATCH",
                        category = UrlFindingCategory.DOMAIN_INTEL,
                        severity = FindingSeverity.CRITICAL,
                        title = "TLS Certificate Hostname Mismatch",
                        explanation = "The presented SSL/TLS certificate does not match the target hostname, indicating MITM or spoofed server identity.",
                        evidence = "Target: ${domainIntelligence.host} | Cert Subject: ${domainIntelligence.tlsSubject ?: "Unknown"}",
                        riskContribution = 50
                    )
                )
            } else if (domainIntelligence.isTlsValid == true) {
                positiveIndicators.add("Valid TLS certificate verified for hostname (Expires: ${domainIntelligence.tlsExpiry ?: "N/A"})")
            } else if (domainIntelligence.isTlsValid == false) {
                allFindings.add(
                    UrlFinding(
                        id = "TLS_CERTIFICATE_INVALID",
                        category = UrlFindingCategory.DOMAIN_INTEL,
                        severity = FindingSeverity.HIGH,
                        title = "Invalid or Expired TLS Certificate",
                        explanation = "The SSL/TLS certificate presented by the server is expired, self-signed, or untrusted.",
                        evidence = "Target: ${domainIntelligence.host}",
                        riskContribution = 30
                    )
                )
            }

            if (domainIntelligence.unverifiedReason != null) {
                unverifiedChecks.add("Domain & TLS: ${domainIntelligence.unverifiedReason}")
            }
        }

        // Positive Security Indicators
        if (normalizedUrl.scheme == "https") {
            positiveIndicators.add("Encrypted HTTPS transport protocol")
        }
        if (!normalizedUrl.isUnusualPort) {
            positiveIndicators.add("Standard web communication port (${normalizedUrl.port})")
        }
        if (!normalizedUrl.hasPunycode && !normalizedUrl.hasUserInfo) {
            positiveIndicators.add("Standard clean hostname structure without homograph obfuscation")
        }

        // 3. Score Calculation with De-Duplication and Weighted Accumulation
        var rawScore = 0
        val maxCriticalSeverity = allFindings.any { it.severity == FindingSeverity.CRITICAL }

        for (finding in allFindings) {
            rawScore += finding.riskContribution
        }

        // If a critical severity finding exists (e.g. brand impersonation or userinfo spoofing), guarantee score >= 80
        if (maxCriticalSeverity && rawScore < 80) {
            rawScore = 80
        }

        // Cap score at 100
        val finalScore = rawScore.coerceIn(0, 100)
        val riskLevel = LinkRiskLevel.fromScore(finalScore)

        // Explainable summary & action
        val (summary, recommendedAction) = generateExplanation(riskLevel, allFindings, finalScore)

        return LinkRiskAssessment(
            score = finalScore,
            level = riskLevel,
            summary = summary,
            recommendedAction = recommendedAction,
            findings = allFindings.sortedByDescending { it.severity.weight },
            positiveIndicators = positiveIndicators,
            unverifiedChecks = unverifiedChecks
        )
    }

    private fun generateExplanation(
        level: LinkRiskLevel,
        findings: List<UrlFinding>,
        score: Int
    ): Pair<String, String> {
        return when (level) {
            LinkRiskLevel.CRITICAL -> {
                val primaryThreat = findings.firstOrNull { it.severity == FindingSeverity.CRITICAL }?.title ?: "Critical phishing indicators"
                Pair(
                    "CRITICAL RISK ($score/100): Confirmed malicious threat vectors detected ($primaryThreat). High likelihood of credential harvesting, brand masquerading, or malware delivery.",
                    "DO NOT OPEN. Block the sender immediately. Never input passwords, verification codes, or personal data."
                )
            }
            LinkRiskLevel.HIGH -> {
                val topFinding = findings.firstOrNull { it.severity >= FindingSeverity.HIGH }?.title ?: "High-risk anomalies"
                Pair(
                    "HIGH RISK ($score/100): Significant security risks identified ($topFinding). The destination exhibits strong deceptive or evasive patterns.",
                    "Avoid visiting this link. If navigation is necessary, use an isolated sandbox and never authenticate."
                )
            }
            LinkRiskLevel.MEDIUM -> {
                Pair(
                    "MEDIUM RISK ($score/100): Suspicious structural characteristics or redirection dynamics identified. Potential lure or low-reputation endpoint.",
                    "Proceed with caution. Verify the sender through an out-of-band channel before clicking."
                )
            }
            LinkRiskLevel.GUARDED -> {
                Pair(
                    "GUARDED ($score/100): Minor structural anomalies detected (e.g. unencrypted HTTP or URL shortener), but no explicit malicious payload confirmed.",
                    "Exercise normal vigilance. Ensure the destination page remains on the intended domain."
                )
            }
            LinkRiskLevel.LOW -> {
                Pair(
                    "LOW RISK ($score/100): No known threat vectors or phishing signatures detected. Structural parameters conform to authentic web standards.",
                    "Safe to proceed under standard cyber hygiene guidelines."
                )
            }
        }
    }
}
