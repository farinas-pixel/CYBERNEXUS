package com.cybernexus.ai.domain.audit.repository

import com.cybernexus.ai.domain.audit.model.AuditCategory
import com.cybernexus.ai.domain.audit.model.AuditEventDetails
import com.cybernexus.ai.domain.audit.model.AuditEventType
import com.cybernexus.ai.domain.audit.model.SecurityTimelineEvent
import com.cybernexus.ai.domain.audit.model.VaultStatus
import kotlinx.coroutines.flow.Flow

/**
 * Interface contract for the Encrypted Local Audit Vault.
 * Provides live reactive timeline flows, event logging, pruning, and vault recovery.
 */
interface AuditVaultRepository {
    fun getTimelineEvents(category: AuditCategory? = null): Flow<List<SecurityTimelineEvent>>
    fun getVaultStatus(): Flow<VaultStatus>
    suspend fun logEvent(
        eventType: AuditEventType,
        title: String,
        description: String,
        details: AuditEventDetails? = null,
        severity: String = "INFO",
        actionTaken: String = "ALLOW",
        targetResource: String? = null
    ): Result<Unit>
    suspend fun recoverVault(): Result<Unit>
    suspend fun pruneOldEvents(retentionDays: Int = 30, maxCount: Int = 10000): Result<Int>
}
