package com.cybernexus.ai.data.audit.entity

import com.cybernexus.ai.domain.audit.model.AuditEventDetails

/**
 * Deterministic, type-safe serializer for [AuditEventDetails].
 * Employs bounded key-value serialization. Arbitrary JSON parsing is strictly avoided.
 */
object AuditDetailsSerializer {

    fun serialize(details: AuditEventDetails?): String? {
        if (details == null) return null
        return when (details) {
            is AuditEventDetails.LinkDetails -> {
                "TYPE:LINK|host:${details.sanitizedHost}|port:${details.port}|scheme:${details.scheme}|score:${details.riskScore}|level:${details.riskLevel}|cat:${details.topCategory.orEmpty()}|hops:${details.redirectHops}"
            }
            is AuditEventDetails.MessageDetails -> {
                "TYPE:MESSAGE|sender:${details.senderMasked.orEmpty()}|lang:${details.detectedLanguage}|score:${details.riskScore}|level:${details.riskLevel}|threat:${details.topThreatCategory.orEmpty()}|urls:${details.extractedUrlCount}"
            }
            is AuditEventDetails.QrDetails -> {
                "TYPE:QR|payload:${details.payloadType}|score:${details.riskScore}|level:${details.riskLevel}|threat:${details.topThreatCategory.orEmpty()}|hasUrl:${details.hasEmbeddedUrl}|subject:${details.sanitizedSubject.orEmpty()}"
            }
            is AuditEventDetails.OpportunityDetails -> {
                "TYPE:OPPORTUNITY|company:${details.companyName.orEmpty()}|score:${details.riskScore}|level:${details.riskLevel}|fraud:${details.primaryFraudType.orEmpty()}|payment:${details.flaggedPaymentType.orEmpty()}"
            }
            is AuditEventDetails.VoiceCommandDetails -> {
                "TYPE:VOICE|intent:${details.intentName}|target:${details.targetScreen.orEmpty()}|local:${details.isLocalOnly}|success:${details.isSuccess}"
            }
            is AuditEventDetails.SystemStateDetails -> {
                "TYPE:SYSTEM_STATE|comp:${details.component}|code:${details.statusCode ?: -1}|summary:${details.summary}"
            }
            is AuditEventDetails.VaultRecoveryDetails -> {
                "TYPE:VAULT_RECOVERY|prior:${details.priorDatabaseName}|new:${details.newDatabaseName}|reason:${details.recoveryReason}|ts:${details.timestamp}"
            }
        }
    }

    fun deserialize(payload: String?): AuditEventDetails? {
        if (payload.isNullOrBlank()) return null
        val parts = payload.split("|")
        if (parts.isEmpty()) return null

        val map = mutableMapOf<String, String>()
        for (part in parts) {
            val kv = part.split(":", limit = 2)
            if (kv.size == 2) {
                map[kv[0]] = kv[1]
            }
        }

        return when (map["TYPE"]) {
            "LINK" -> AuditEventDetails.LinkDetails(
                sanitizedHost = map["host"].orEmpty(),
                port = map["port"]?.toIntOrNull() ?: 443,
                scheme = map["scheme"] ?: "https",
                riskScore = map["score"]?.toIntOrNull() ?: 0,
                riskLevel = map["level"] ?: "LOW",
                topCategory = map["cat"]?.ifEmpty { null },
                redirectHops = map["hops"]?.toIntOrNull() ?: 0
            )
            "MESSAGE" -> AuditEventDetails.MessageDetails(
                senderMasked = map["sender"]?.ifEmpty { null },
                detectedLanguage = map["lang"] ?: "Unknown",
                riskScore = map["score"]?.toIntOrNull() ?: 0,
                riskLevel = map["level"] ?: "LOW",
                topThreatCategory = map["threat"]?.ifEmpty { null },
                extractedUrlCount = map["urls"]?.toIntOrNull() ?: 0
            )
            "QR" -> AuditEventDetails.QrDetails(
                payloadType = map["payload"] ?: "URL",
                riskScore = map["score"]?.toIntOrNull() ?: 0,
                riskLevel = map["level"] ?: "LOW",
                topThreatCategory = map["threat"]?.ifEmpty { null },
                hasEmbeddedUrl = map["hasUrl"]?.toBooleanStrictOrNull() ?: false,
                sanitizedSubject = map["subject"]?.ifEmpty { null }
            )
            "OPPORTUNITY" -> AuditEventDetails.OpportunityDetails(
                companyName = map["company"]?.ifEmpty { null },
                riskScore = map["score"]?.toIntOrNull() ?: 0,
                riskLevel = map["level"] ?: "LOW",
                primaryFraudType = map["fraud"]?.ifEmpty { null },
                flaggedPaymentType = map["payment"]?.ifEmpty { null }
            )
            "VOICE" -> AuditEventDetails.VoiceCommandDetails(
                intentName = map["intent"] ?: "Unknown",
                targetScreen = map["target"]?.ifEmpty { null },
                isLocalOnly = map["local"]?.toBooleanStrictOrNull() ?: true,
                isSuccess = map["success"]?.toBooleanStrictOrNull() ?: true
            )
            "SYSTEM_STATE" -> AuditEventDetails.SystemStateDetails(
                component = map["comp"] ?: "System",
                statusCode = map["code"]?.toIntOrNull()?.takeIf { it != -1 },
                summary = map["summary"].orEmpty()
            )
            "VAULT_RECOVERY" -> AuditEventDetails.VaultRecoveryDetails(
                priorDatabaseName = map["prior"].orEmpty(),
                newDatabaseName = map["new"].orEmpty(),
                recoveryReason = map["reason"].orEmpty(),
                timestamp = map["ts"]?.toLongOrNull() ?: System.currentTimeMillis()
            )
            else -> null
        }
    }
}
