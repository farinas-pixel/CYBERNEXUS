package com.cybernexus.ai.core.security.vault

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyPermanentlyInvalidatedException
import java.io.File
import java.security.UnrecoverableKeyException

/**
 * Diagnostic failure classification categories for the encrypted vault.
 */
enum class VaultFailureType {
    KEYSTORE_UNAVAILABLE,
    MISSING_KEY_MATERIAL,
    KEY_INVALIDATED,
    DECRYPTION_FAILED,
    DATABASE_CORRUPTED,
    MIGRATION_FAILED,
    UNKNOWN
}

/**
 * Interface contract for vault failure diagnostics, non-destructive quarantine,
 * and multi-generation database naming.
 */
interface VaultRecoveryManager {
    fun classifyFailure(throwable: Throwable): VaultFailureType
    fun quarantineAndCreateFreshDbName(corruptedDbName: String, reason: String = "Quarantined"): String
    fun getArchivedDatabases(): List<String>
    fun getActiveDatabaseName(): String
}

/**
 * Production implementation of [VaultRecoveryManager].
 *
 * INVIOLABLE PROTOCOL:
 * 1. NEVER overwrite or delete an inaccessible database file.
 * 2. Multi-generation database naming creates `audit_vault_<timestamp>.db`.
 * 3. Inaccessible files remain archived on disk for forensic inspection.
 */
class DefaultVaultRecoveryManager(
    private val context: Context,
    private val prefsName: String = PREFS_RECOVERY_META
) : VaultRecoveryManager {

    private val sharedPreferences: SharedPreferences by lazy {
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
    }

    override fun classifyFailure(throwable: Throwable): VaultFailureType {
        return when {
            throwable is KeystoreUnavailableException -> VaultFailureType.KEYSTORE_UNAVAILABLE
            throwable is KeyMaterialMissingException -> VaultFailureType.MISSING_KEY_MATERIAL
            throwable is KeyPermanentlyInvalidatedException ||
            throwable is VaultKeyInvalidatedException ||
            throwable is UnrecoverableKeyException -> VaultFailureType.KEY_INVALIDATED
            throwable.message?.contains("passphrase", ignoreCase = true) == true ||
            throwable.message?.contains("file is not a database", ignoreCase = true) == true -> VaultFailureType.DECRYPTION_FAILED
            throwable.message?.contains("corrupt", ignoreCase = true) == true ||
            throwable.message?.contains("malformed", ignoreCase = true) == true ||
            throwable.javaClass.simpleName.contains("Corrupt", ignoreCase = true) -> VaultFailureType.DATABASE_CORRUPTED
            throwable is IllegalStateException &&
            throwable.message?.contains("migration", ignoreCase = true) == true -> VaultFailureType.MIGRATION_FAILED
            else -> VaultFailureType.UNKNOWN
        }
    }

    @Synchronized
    override fun quarantineAndCreateFreshDbName(corruptedDbName: String, reason: String): String {
        // 1. Record the quarantined database name in archival history
        val existingArchives = getArchivedDatabases().toMutableList()
        if (!existingArchives.contains(corruptedDbName)) {
            existingArchives.add(corruptedDbName)
            sharedPreferences.edit()
                .putStringSet(KEY_ARCHIVED_DBS, existingArchives.toSet())
                .putString("quarantine_reason_$corruptedDbName", reason)
                .putLong("quarantine_timestamp_$corruptedDbName", System.currentTimeMillis())
                .apply()
        }

        // 2. Generate new multi-generation timestamped database name
        val newDbName = "audit_vault_${System.currentTimeMillis()}_${java.util.UUID.randomUUID().toString().take(6)}.db"
        sharedPreferences.edit()
            .putString(KEY_ACTIVE_DB, newDbName)
            .apply()

        return newDbName
    }

    override fun getArchivedDatabases(): List<String> {
        return sharedPreferences.getStringSet(KEY_ARCHIVED_DBS, emptySet())?.toList() ?: emptyList()
    }

    override fun getActiveDatabaseName(): String {
        return sharedPreferences.getString(KEY_ACTIVE_DB, DEFAULT_DB_NAME) ?: DEFAULT_DB_NAME
    }

    companion object {
        const val DEFAULT_DB_NAME = "audit_vault.db"
        private const val PREFS_RECOVERY_META = "cybernexus_vault_recovery_meta"
        private const val KEY_ACTIVE_DB = "active_db_name"
        private const val KEY_ARCHIVED_DBS = "archived_databases"
    }
}
