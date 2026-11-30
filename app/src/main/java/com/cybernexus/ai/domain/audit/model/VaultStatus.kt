package com.cybernexus.ai.domain.audit.model

/**
 * Status of the local encrypted audit vault state machine.
 */
sealed interface VaultStatus {
    data class Active(val dbName: String, val eventCount: Long = 0) : VaultStatus
    data class KeystoreUnavailable(val reason: String) : VaultStatus
    data class KeyInvalidated(val dbName: String, val reason: String) : VaultStatus
    data class Corrupted(val dbName: String, val reason: String) : VaultStatus
    data class Recovered(val newDbName: String, val archivedDbName: String) : VaultStatus
}
