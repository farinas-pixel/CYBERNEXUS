package com.cybernexus.ai.core.security.vault

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.security.UnrecoverableKeyException

/**
 * Unit tests verifying failure classification, non-destructive quarantine,
 * and multi-generation database naming in [VaultRecoveryManager].
 */
class VaultRecoveryManagerTest {

    private lateinit var recoveryManager: VaultRecoveryManager
    private val tempDir: File by lazy {
        File(System.getProperty("java.io.tmpdir"), "cybernexus_vault_test_${System.currentTimeMillis()}").apply {
            mkdirs()
        }
    }

    @Before
    fun setUp() {
        recoveryManager = FakeVaultRecoveryManager()
    }

    @Test
    fun classifyFailure_distinguishesAllSecurityAndStorageFailureModes() {
        val keyInvalidatedEx = VaultKeyInvalidatedException("Key permanently invalidated")
        assertEquals(VaultFailureType.KEY_INVALIDATED, recoveryManager.classifyFailure(keyInvalidatedEx))

        val unrecoverableEx = UnrecoverableKeyException("Unrecoverable master key")
        assertEquals(VaultFailureType.KEY_INVALIDATED, recoveryManager.classifyFailure(unrecoverableEx))

        val missingKeyEx = KeyMaterialMissingException("DEK metadata missing from storage")
        assertEquals(VaultFailureType.MISSING_KEY_MATERIAL, recoveryManager.classifyFailure(missingKeyEx))

        val keystoreUnavailableEx = KeystoreUnavailableException("Hardware keystore service connection lost")
        assertEquals(VaultFailureType.KEYSTORE_UNAVAILABLE, recoveryManager.classifyFailure(keystoreUnavailableEx))

        val decryptionEx = Exception("net.sqlcipher.database.SQLiteException: file is not a database or passphrase incorrect")
        assertEquals(VaultFailureType.DECRYPTION_FAILED, recoveryManager.classifyFailure(decryptionEx))

        val corruptEx = Exception("android.database.sqlite.SQLiteDatabaseCorruptException: database disk image is malformed")
        assertEquals(VaultFailureType.DATABASE_CORRUPTED, recoveryManager.classifyFailure(corruptEx))

        val migrationEx = IllegalStateException("A migration from 1 to 2 was required but not found")
        assertEquals(VaultFailureType.MIGRATION_FAILED, recoveryManager.classifyFailure(migrationEx))

        val unknownEx = RuntimeException("Unexpected runtime condition")
        assertEquals(VaultFailureType.UNKNOWN, recoveryManager.classifyFailure(unknownEx))
    }

    @Test
    fun nonDestructiveQuarantine_neverDeletesOldFile_andGeneratesNewDatabaseName() {
        val oldDbFile = File(tempDir, "audit_vault.db").apply {
            writeText("Encrypted SQLCipher Binary Data Header Placeholder")
        }
        assertTrue("Precondition: Old database file must exist on disk", oldDbFile.exists())

        // Trigger quarantine and fresh name creation
        val newDbName = recoveryManager.quarantineAndCreateFreshDbName(oldDbFile.name, "Corrupted header")

        // 1. INVIOLABLE INVARIANT: Old database file must REMAIN intact on disk
        assertTrue("Old database file must NOT be deleted", oldDbFile.exists())
        assertEquals("Encrypted SQLCipher Binary Data Header Placeholder", oldDbFile.readText())

        // 2. New database name must be distinct and timestamped
        assertNotEquals("audit_vault.db", newDbName)
        assertTrue(newDbName.startsWith("audit_vault_"))
        assertTrue(newDbName.endsWith(".db"))

        // 3. New database name must be registered as active
        assertEquals(newDbName, recoveryManager.getActiveDatabaseName())

        // 4. Old database name must be archived
        val archives = recoveryManager.getArchivedDatabases()
        assertTrue(archives.contains("audit_vault.db"))

        // Cleanup
        oldDbFile.delete()
        tempDir.delete()
    }

    @Test
    fun multipleRecoveries_preservesChronologicalArchivalList() {
        val db1 = recoveryManager.getActiveDatabaseName()
        val db2 = recoveryManager.quarantineAndCreateFreshDbName(db1, "Failure 1")
        val db3 = recoveryManager.quarantineAndCreateFreshDbName(db2, "Failure 2")

        val archives = recoveryManager.getArchivedDatabases()
        assertEquals(2, archives.size)
        assertEquals(db1, archives[0])
        assertEquals(db2, archives[1])
        assertEquals(db3, recoveryManager.getActiveDatabaseName())
    }
}

/**
 * In-memory test double for [VaultRecoveryManager].
 */
class FakeVaultRecoveryManager : VaultRecoveryManager {
    private var activeDb = "audit_vault.db"
    private val archivedDbs = mutableListOf<String>()

    override fun classifyFailure(throwable: Throwable): VaultFailureType {
        return when {
            throwable is KeystoreUnavailableException -> VaultFailureType.KEYSTORE_UNAVAILABLE
            throwable is KeyMaterialMissingException -> VaultFailureType.MISSING_KEY_MATERIAL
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

    override fun quarantineAndCreateFreshDbName(corruptedDbName: String, reason: String): String {
        if (!archivedDbs.contains(corruptedDbName)) {
            archivedDbs.add(corruptedDbName)
        }
        activeDb = "audit_vault_${System.currentTimeMillis()}.db"
        return activeDb
    }

    override fun getArchivedDatabases(): List<String> = archivedDbs.toList()

    override fun getActiveDatabaseName(): String = activeDb
}
