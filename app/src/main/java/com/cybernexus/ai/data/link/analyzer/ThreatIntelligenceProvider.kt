package com.cybernexus.ai.data.link.analyzer

/**
 * Result representation for external threat-intelligence lookups.
 */
sealed class ThreatReputationResult {
    data class Verified(
        val providerName: String,
        val isMalicious: Boolean,
        val threatCategory: String?,
        val reputationScore: Int
    ) : ThreatReputationResult()

    data class Unconfigured(
        val reason: String = "External threat intelligence provider is unconfigured. Link evaluation relies purely on local deterministic heuristics and Hybrid AI."
    ) : ThreatReputationResult()

    data class QueryFailed(val error: String) : ThreatReputationResult()
}

/**
 * Contract for external reputation and threat intelligence feeds.
 */
interface ThreatIntelligenceProvider {
    suspend fun queryDomainReputation(domain: String): ThreatReputationResult
}

/**
 * Default unconfigured implementation ensuring no secrets are hardcoded in source
 * and no fake intelligence is fabricated.
 */
class DefaultThreatIntelligenceProvider : ThreatIntelligenceProvider {
    override suspend fun queryDomainReputation(domain: String): ThreatReputationResult {
        return ThreatReputationResult.Unconfigured()
    }
}
