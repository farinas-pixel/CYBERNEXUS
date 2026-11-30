package com.cybernexus.ai.domain.audit.usecase

import com.cybernexus.ai.domain.audit.repository.AuditVaultRepository

/**
 * Use case to initiate quarantine and multi-generation recovery of the Encrypted Audit Vault.
 */
class RecoverAuditVaultUseCase(
    private val repository: AuditVaultRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return repository.recoverVault()
    }
}
