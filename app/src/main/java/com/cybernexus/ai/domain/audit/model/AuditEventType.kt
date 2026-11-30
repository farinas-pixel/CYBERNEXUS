package com.cybernexus.ai.domain.audit.model

/**
 * Closed allowlist of 16 security audit event types across 4 categories.
 * Arbitrary event types outside this allowlist are rejected.
 */
enum class AuditEventType(val category: AuditCategory, val displayTitle: String) {
    // SYSTEM (Platform lifecycle, auth, air-gapped mode, vault recovery)
    PLATFORM_INIT(AuditCategory.SYSTEM, "Platform Initialization"),
    AUTH_STATE_CHANGE(AuditCategory.SYSTEM, "Authentication State Change"),
    AIR_GAPPED_MODE_TOGGLE(AuditCategory.SYSTEM, "Air-Gapped Privacy Mode Toggle"),
    VAULT_RECOVERY(AuditCategory.SYSTEM, "Vault Storage Recovery"),

    // DEFENSIVE_ALERT (High-risk threat detections across forensic engines)
    LINK_THREAT_DETECTED(AuditCategory.DEFENSIVE_ALERT, "Malicious Link Intercepted"),
    MESSAGE_THREAT_DETECTED(AuditCategory.DEFENSIVE_ALERT, "Scam Message Flagged"),
    QR_THREAT_DETECTED(AuditCategory.DEFENSIVE_ALERT, "Dangerous QR Code Intercepted"),
    OPPORTUNITY_FRAUD_DETECTED(AuditCategory.DEFENSIVE_ALERT, "Recruitment/Investment Scam Flagged"),

    // AUDIT (Forensic inspections, audits, voice commands)
    LINK_INSPECTION(AuditCategory.AUDIT, "URL Forensic Inspection"),
    MESSAGE_INSPECTION(AuditCategory.AUDIT, "Message Audit Completed"),
    QR_INSPECTION(AuditCategory.AUDIT, "QR Code Forensic Analysis"),
    OPPORTUNITY_INSPECTION(AuditCategory.AUDIT, "Opportunity Evaluation Completed"),
    VOICE_COMMAND_AUDIT(AuditCategory.AUDIT, "Voice Command Forensic Audit"),

    // SYSTEM_STATE (Integrity checks, permissions, tamper detection)
    PERMISSION_HYGIENE_SCAN(AuditCategory.SYSTEM_STATE, "Permission Hygiene Audit"),
    INTEGRITY_ATTESTATION(AuditCategory.SYSTEM_STATE, "Platform Integrity Verification"),
    TAMPER_CHECK(AuditCategory.SYSTEM_STATE, "Runtime Tamper Verification");

    companion object {
        fun fromNameOrNull(name: String): AuditEventType? {
            return entries.find { it.name.equals(name, ignoreCase = true) }
        }
    }
}
