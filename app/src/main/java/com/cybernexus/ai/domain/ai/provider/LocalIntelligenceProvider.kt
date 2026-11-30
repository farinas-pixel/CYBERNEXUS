package com.cybernexus.ai.domain.ai.provider

/**
 * Pure Kotlin deterministic, 100% offline heuristic analysis contract.
 * Guaranteed to operate across all Android devices (API 26+) with zero network egress.
 */
interface LocalIntelligenceProvider : AiProvider {
    fun getRuleVersion(): String
    fun getActiveRuleCount(): Int
}
