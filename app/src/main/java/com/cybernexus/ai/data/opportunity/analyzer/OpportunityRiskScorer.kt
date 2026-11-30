package com.cybernexus.ai.data.opportunity.analyzer

import com.cybernexus.ai.domain.opportunity.model.OpportunityFinding
import com.cybernexus.ai.domain.opportunity.model.OpportunityFindingSeverity
import com.cybernexus.ai.domain.opportunity.model.OpportunityFraudCategory
import com.cybernexus.ai.domain.opportunity.model.OpportunityRiskAssessment
import com.cybernexus.ai.domain.opportunity.model.OpportunityRiskLevel

/**
 * Deterministic multi-signal risk scorer for opportunity and recruitment audits.
 * Synthesizes an explainable 0-100 risk score, enforces mandatory tier floors for
 * confirmed fraud signatures, integrates false-positive guardrails, and discloses
 * corporate registry verification boundaries.
 */
class OpportunityRiskScorer {

    /**
     * Calculates deterministic risk assessment across findings and positive guardrails.
     */
    fun calculateRisk(
        findings: List<OpportunityFinding>,
        positiveIndicators: List<String>,
        detectedCategories: Set<OpportunityFraudCategory>,
        hasVerifiedCorporateDomain: Boolean = false,
        unverifiedUrls: List<String> = emptyList()
    ): OpportunityRiskAssessment {
        val allFindings = findings.toMutableList()
        if (unverifiedUrls.isNotEmpty()) {
            allFindings.add(
                OpportunityFinding(
                    id = java.util.UUID.randomUUID().toString(),
                    category = OpportunityFraudCategory.IDENTITY_IMPERSONATION,
                    severity = OpportunityFindingSeverity.LOW,
                    title = "Unverified Embedded URL (Inspection Incomplete)",
                    explanation = "Link Intelligence could not resolve or verify external safety for ${unverifiedUrls.size} embedded link(s). Never assume unverified URLs are safe.",
                    evidence = "Unverified URLs: ${unverifiedUrls.joinToString(", ")}",
                    riskContribution = 10
                )
            )
        }

        if (allFindings.isEmpty()) {
            val disclosure = if (!hasVerifiedCorporateDomain) {
                "Corporate registry validation uncorroborated. Offline heuristic baseline clean."
            } else null

            return OpportunityRiskAssessment(
                score = 0,
                level = OpportunityRiskLevel.LOW,
                summary = "Safe opportunity structure. No overt fraud markers, upfront fee demands, Ponzi yield promises, or pyramid compensation patterns detected.",
                recommendedAction = "Standard hiring or investment opportunity. Always verify corporate contact details directly via the organization's official website before submitting personal documents.",
                findings = emptyList(),
                positiveIndicators = positiveIndicators,
                detectedCategories = emptySet(),
                isIncompleteVerification = !hasVerifiedCorporateDomain,
                incompleteVerificationReason = disclosure
            )
        }

        // 1. Calculate raw score
        var rawScore = allFindings.sumOf { it.riskContribution }

        // 2. Compound attack vector amplification
        if (detectedCategories.size >= 3) {
            rawScore += 15
        } else if (detectedCategories.size >= 2) {
            rawScore += 10
        }

        // 3. Positive indicator deductions (false-positive guardrails)
        if (positiveIndicators.isNotEmpty()) {
            val deduction = positiveIndicators.size * 20
            rawScore = (rawScore - deduction).coerceAtLeast(0)
        }

        // 4. Inviolable Severity Floor Guarantees:
        // Confirmed Ponzi yields, fake check scams, and upfront fee demands MUST remain in Critical tier (>= 80)
        // High severity threats MUST remain in High tier (>= 60)
        val hasCritical = allFindings.any { it.severity == OpportunityFindingSeverity.CRITICAL }
        val hasHigh = allFindings.any { it.severity == OpportunityFindingSeverity.HIGH }
        val hasMedium = allFindings.any { it.severity == OpportunityFindingSeverity.MEDIUM }

        val finalScore = when {
            hasCritical -> rawScore.coerceIn(80, 100)
            hasHigh -> rawScore.coerceIn(60, 100)
            hasMedium && positiveIndicators.isEmpty() -> rawScore.coerceIn(40, 100)
            else -> rawScore.coerceIn(0, 100)
        }

        val level = OpportunityRiskLevel.fromScore(finalScore)

        // 5. Incomplete verification disclosure
        val isIncomplete = !hasVerifiedCorporateDomain || unverifiedUrls.isNotEmpty()
        val reasons = mutableListOf<String>()
        if (!hasVerifiedCorporateDomain) {
            reasons.add("Independent entity registry validation is unverified. Assessment reflects linguistic and structural heuristics.")
        }
        if (unverifiedUrls.isNotEmpty()) {
            reasons.add("Link Intelligence verification incomplete or timed-out for ${unverifiedUrls.size} embedded URL(s).")
        }
        val incompleteReason = if (isIncomplete) reasons.joinToString(" ") else null

        // 6. Synthesize explainable narrative
        val summary = generateSummary(level, detectedCategories, allFindings)
        val recommendedAction = generateRecommendedAction(level, detectedCategories)

        return OpportunityRiskAssessment(
            score = finalScore,
            level = level,
            summary = summary,
            recommendedAction = recommendedAction,
            findings = allFindings,
            positiveIndicators = positiveIndicators,
            detectedCategories = detectedCategories,
            isIncompleteVerification = isIncomplete,
            incompleteVerificationReason = incompleteReason
        )
    }

    private fun generateSummary(
        level: OpportunityRiskLevel,
        categories: Set<OpportunityFraudCategory>,
        findings: List<OpportunityFinding>
    ): String {
        val catNames = categories.joinToString(", ") { it.title }
        return when (level) {
            OpportunityRiskLevel.CRITICAL ->
                "CRITICAL DECEPTION VECTORS DETECTED ($catNames). Strong alignment with known fraudulent schemes. High probability of financial loss, fake check liability, or advance-fee theft."
            OpportunityRiskLevel.HIGH ->
                "HIGH RISK OPPORTUNITY ($catNames). Significant deception indicators detected, including upfront payment requirements, recruitment pyramid structures, or deceptive recruiter identities."
            OpportunityRiskLevel.MEDIUM ->
                "SUSPICIOUS OPPORTUNITY ($catNames). Contains irregular communication patterns, off-platform redirection, or mismatched recruiter domains requiring strict caution."
            OpportunityRiskLevel.GUARDED ->
                "GUARDED RISK. Low-level anomalies detected, such as unverified recruiter contact information. Potential small-business or informal posting."
            OpportunityRiskLevel.LOW ->
                "LOW RISK. Standard opportunity structure with minimal risk signals."
        }
    }

    private fun generateRecommendedAction(
        level: OpportunityRiskLevel,
        categories: Set<OpportunityFraudCategory>
    ): String {
        return when (level) {
            OpportunityRiskLevel.CRITICAL ->
                "DO NOT SEND MONEY OR DEPOSIT CHECKS. Cease all communication immediately. Never buy equipment from suggested vendors, never wire funds, and never transfer cryptocurrency."
            OpportunityRiskLevel.HIGH ->
                "DO NOT PAY UPFRONT FEES. Request formal contract documentation and verify the recruiter's identity through the claimed company's official corporate phone directory."
            OpportunityRiskLevel.MEDIUM ->
                "EXERCISE CAUTION. Insist on conducting interviews and sharing documentation through official enterprise channels rather than private messaging apps."
            OpportunityRiskLevel.GUARDED ->
                "VERIFY CREDENTIALS. Confirm the hiring entity exists and that the position is listed on their official career portal before submitting sensitive personal data."
            OpportunityRiskLevel.LOW ->
                "STANDARD DUE DILIGENCE. Follow standard professional verification practices before signing contracts or sharing banking details."
        }
    }
}
