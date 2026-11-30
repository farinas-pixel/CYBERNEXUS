package com.cybernexus.ai.domain.audit.usecase

import com.cybernexus.ai.domain.audit.model.AuditCategory
import com.cybernexus.ai.domain.audit.model.SecurityTimelineEvent
import com.cybernexus.ai.domain.audit.repository.AuditVaultRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use case to retrieve live security timeline events from the Encrypted Audit Vault,
 * with optional category filtering.
 */
class GetSecurityTimelineUseCase(
    private val repository: AuditVaultRepository
) {
    operator fun invoke(category: AuditCategory? = null): Flow<List<SecurityTimelineEvent>> {
        return repository.getTimelineEvents(category)
    }
}
