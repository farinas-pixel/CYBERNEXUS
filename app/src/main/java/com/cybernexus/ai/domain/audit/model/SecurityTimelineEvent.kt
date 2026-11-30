package com.cybernexus.ai.domain.audit.model

/**
 * Unified domain representation of a timeline event stored in the Encrypted Local Audit Vault.
 * Inviolable Invariant: [privacyClassification] is always "STRICTLY_LOCAL".
 */
data class SecurityTimelineEvent(
    val id: Long = 0,
    val eventId: String,
    val timestamp: Long,
    val category: AuditCategory,
    val eventType: AuditEventType,
    val severity: String = "INFO", // "INFO", "WARNING", "CRITICAL"
    val title: String, // bounded <= 128
    val description: String, // bounded <= 512
    val targetResource: String? = null, // bounded <= 256
    val actionTaken: String = "ALLOW", // "ALLOW", "BLOCK", "WARN", "LOCAL_ONLY", "MONITORED"
    val details: AuditEventDetails? = null,
    val privacyClassification: String = "STRICTLY_LOCAL",
    val isEncryptedAtRest: Boolean = true
)
