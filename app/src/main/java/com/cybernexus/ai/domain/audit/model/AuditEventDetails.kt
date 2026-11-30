package com.cybernexus.ai.domain.audit.model

/**
 * Strictly typed sealed hierarchy for structured audit event details.
 * Arbitrary JSON strings and raw untyped maps are strictly prohibited.
 * All strings are bounded to prevent memory and storage exhaustion.
 */
sealed interface AuditEventDetails {

    data class LinkDetails(
        val sanitizedHost: String, // bounded <= 128
        val port: Int, // 1..65535
        val scheme: String, // "http" | "https"
        val riskScore: Int, // 0..100
        val riskLevel: String, // "LOW".."CRITICAL"
        val topCategory: String? = null, // bounded <= 64
        val redirectHops: Int = 0 // 0..20
    ) : AuditEventDetails

    data class MessageDetails(
        val senderMasked: String?, // bounded <= 32
        val detectedLanguage: String, // bounded <= 16
        val riskScore: Int, // 0..100
        val riskLevel: String, // "LOW".."CRITICAL"
        val topThreatCategory: String? = null, // bounded <= 64
        val extractedUrlCount: Int = 0
    ) : AuditEventDetails

    data class QrDetails(
        val payloadType: String, // bounded <= 32
        val riskScore: Int, // 0..100
        val riskLevel: String, // "LOW".."CRITICAL"
        val topThreatCategory: String? = null, // bounded <= 64
        val hasEmbeddedUrl: Boolean = false,
        val sanitizedSubject: String? = null // bounded <= 128 (SSID, VPA; NO PASSWORDS)
    ) : AuditEventDetails

    data class OpportunityDetails(
        val companyName: String? = null, // bounded <= 64
        val riskScore: Int, // 0..100
        val riskLevel: String, // "LOW".."CRITICAL"
        val primaryFraudType: String? = null, // bounded <= 64
        val flaggedPaymentType: String? = null // bounded <= 32
    ) : AuditEventDetails

    data class VoiceCommandDetails(
        val intentName: String, // bounded <= 32
        val targetScreen: String? = null, // bounded <= 32
        val isLocalOnly: Boolean = true,
        val isSuccess: Boolean = true
    ) : AuditEventDetails

    data class SystemStateDetails(
        val component: String, // bounded <= 64
        val statusCode: Int? = null,
        val summary: String // bounded <= 256
    ) : AuditEventDetails

    data class VaultRecoveryDetails(
        val priorDatabaseName: String,
        val newDatabaseName: String,
        val recoveryReason: String,
        val timestamp: Long
    ) : AuditEventDetails
}
