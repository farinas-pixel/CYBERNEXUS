package com.cybernexus.ai.domain.audit.usecase

import com.cybernexus.ai.domain.audit.model.AuditEventDetails
import com.cybernexus.ai.domain.audit.model.AuditEventType
import com.cybernexus.ai.domain.audit.repository.AuditVaultRepository

/**
 * Use case to sanitize and record an audit event into the Encrypted Audit Vault.
 */
class LogSecurityEventUseCase(
    private val repository: AuditVaultRepository
) {
    suspend operator fun invoke(
        eventType: AuditEventType,
        title: String,
        description: String,
        details: AuditEventDetails? = null,
        severity: String = "INFO",
        actionTaken: String = "ALLOW",
        targetResource: String? = null
    ): Result<Unit> {
        return repository.logEvent(
            eventType = eventType,
            title = title,
            description = description,
            details = details,
            severity = severity,
            actionTaken = actionTaken,
            targetResource = targetResource
        )
    }
}
