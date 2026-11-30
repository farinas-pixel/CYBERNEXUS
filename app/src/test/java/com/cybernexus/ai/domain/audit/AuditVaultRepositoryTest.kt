package com.cybernexus.ai.domain.audit

import com.cybernexus.ai.core.security.vault.FakeVaultRecoveryManager
import com.cybernexus.ai.core.security.vault.VaultKeyManager
import com.cybernexus.ai.data.audit.FakeAuditLogDao
import com.cybernexus.ai.data.audit.repository.AuditVaultRepositoryImpl
import com.cybernexus.ai.domain.audit.model.AuditCategory
import com.cybernexus.ai.domain.audit.model.AuditEventDetails
import com.cybernexus.ai.domain.audit.model.AuditEventType
import com.cybernexus.ai.domain.audit.model.VaultStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Arrays

/**
 * Unit tests verifying [AuditVaultRepositoryImpl] contracts, allowlists,
 * fallback session buffering, recovery, and pruning.
 */
class AuditVaultRepositoryTest {

    private lateinit var fakeDao: FakeAuditLogDao
    private lateinit var fakeRecoveryManager: FakeVaultRecoveryManager
    private lateinit var fakeKeyManager: FakeVaultKeyManager
    private lateinit var repository: AuditVaultRepositoryImpl

    @Before
    fun setUp() {
        fakeDao = FakeAuditLogDao()
        fakeRecoveryManager = FakeVaultRecoveryManager()
        fakeKeyManager = FakeVaultKeyManager(isAvailable = true)

        repository = AuditVaultRepositoryImpl(
            context = createMockContext(),
            keyManager = fakeKeyManager,
            recoveryManager = fakeRecoveryManager,
            customDao = fakeDao
        )
    }

    @Test
    fun loggingEvents_acrossAll16AllowlistedTypes_succeeds() = runBlocking {
        for (type in AuditEventType.entries) {
            val result = repository.logEvent(
                eventType = type,
                title = "Event for ${type.name}",
                description = "Description for ${type.name}",
                severity = "INFO"
            )
            assertTrue("Logging event type ${type.name} must succeed", result.isSuccess)
        }

        val allEvents = repository.getTimelineEvents().first()
        assertEquals(AuditEventType.entries.size, allEvents.size)

        // Verify STRICTLY_LOCAL invariant on all events
        assertTrue(allEvents.all { it.privacyClassification == "STRICTLY_LOCAL" })
    }

    @Test
    fun categoryFilteredTimeline_returnsOnlyMatchingCategories() = runBlocking {
        repository.logEvent(AuditEventType.PLATFORM_INIT, "Init", "System initialized")
        repository.logEvent(AuditEventType.LINK_THREAT_DETECTED, "Threat", "Malicious link blocked")
        repository.logEvent(AuditEventType.LINK_INSPECTION, "Inspect", "URL inspected")
        repository.logEvent(AuditEventType.PERMISSION_HYGIENE_SCAN, "Perms", "Scan completed")

        val defensiveAlerts = repository.getTimelineEvents(AuditCategory.DEFENSIVE_ALERT).first()
        assertEquals(1, defensiveAlerts.size)
        assertEquals(AuditEventType.LINK_THREAT_DETECTED, defensiveAlerts[0].eventType)

        val auditEvents = repository.getTimelineEvents(AuditCategory.AUDIT).first()
        assertEquals(1, auditEvents.size)
        assertEquals(AuditEventType.LINK_INSPECTION, auditEvents[0].eventType)

        val systemStateEvents = repository.getTimelineEvents(AuditCategory.SYSTEM_STATE).first()
        assertEquals(1, systemStateEvents.size)
        assertEquals(AuditEventType.PERMISSION_HYGIENE_SCAN, systemStateEvents[0].eventType)
    }

    @Test
    fun keystoreUnavailableFallback_maintainsInMemorySessionBuffer_withoutDiskWrite() = runBlocking {
        val unavailableKeyManager = FakeVaultKeyManager(isAvailable = false)
        val fallbackRepo = AuditVaultRepositoryImpl(
            context = createMockContext(),
            keyManager = unavailableKeyManager,
            recoveryManager = fakeRecoveryManager,
            customDao = null // No DAO -> forces fallback
        )

        // Status must be KeystoreUnavailable
        val status = fallbackRepo.getVaultStatus().first()
        assertTrue(status is VaultStatus.KeystoreUnavailable)

        // Logging still succeeds into memory session buffer
        val logResult = fallbackRepo.logEvent(
            eventType = AuditEventType.LINK_THREAT_DETECTED,
            title = "RAM Fallback Threat",
            description = "Threat logged to memory only"
        )
        assertTrue(logResult.isSuccess)

        // Events visible in flow
        val memoryEvents = fallbackRepo.getTimelineEvents().first()
        assertEquals(1, memoryEvents.size)
        assertEquals("RAM Fallback Threat", memoryEvents[0].title)
    }

    @Test
    fun vaultRecovery_createsGenesisRecoveryEvent_andSwitchesStatus() = runBlocking {
        repository.logEvent(AuditEventType.PLATFORM_INIT, "Pre-recovery", "Old vault event")

        val recoveryResult = repository.recoverVault()
        assertTrue("Vault recovery must succeed", recoveryResult.isSuccess)

        val status = repository.getVaultStatus().first()
        assertTrue("Status must be Recovered", status is VaultStatus.Recovered)
        val recovered = status as VaultStatus.Recovered
        assertNotNull(recovered.newDbName)
        assertEquals("audit_vault.db", recovered.archivedDbName)
    }

    @Test
    fun pruning_removesOldAndExcessEvents() = runBlocking {
        val now = System.currentTimeMillis()
        val oldTimestamp = now - (40L * 24 * 60 * 60 * 1000) // 40 days ago

        // Insert old event directly into dao
        fakeDao.insert(
            com.cybernexus.ai.data.audit.entity.AuditLogEntity(
                id = 0,
                eventId = "old-evt",
                timestamp = oldTimestamp,
                category = "SYSTEM",
                eventType = "PLATFORM_INIT",
                severity = "INFO",
                title = "Old Event",
                description = "Old Event Desc",
                targetResource = null,
                actionTaken = "ALLOW",
                detailsPayload = null,
                privacyClassification = "STRICTLY_LOCAL",
                isEncryptedAtRest = true
            )
        )

        // Insert fresh event
        repository.logEvent(AuditEventType.PLATFORM_INIT, "Fresh Event", "Fresh Desc")

        val pruned = repository.pruneOldEvents(retentionDays = 30, maxCount = 1000)
        assertTrue(pruned.isSuccess)
        assertEquals(1, pruned.getOrThrow())

        val remaining = repository.getTimelineEvents().first()
        assertEquals(1, remaining.size)
        assertEquals("Fresh Event", remaining[0].title)
    }

    private fun createMockContext(): android.content.Context {
        return object : android.content.ContextWrapper(null) {
            override fun getNoBackupFilesDir(): java.io.File = java.io.File(System.getProperty("java.io.tmpdir") ?: ".")
            override fun getApplicationContext(): android.content.Context = this
            override fun getPackageName(): String = "com.cybernexus.ai"
        }
    }

    private class FakeVaultKeyManager(private val isAvailable: Boolean = true) : VaultKeyManager {
        private var pass = byteArrayOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16,
            17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32)

        override fun getOrCreatePassphrase(): Result<ByteArray> {
            return if (isAvailable) Result.success(pass.copyOf())
            else Result.failure(com.cybernexus.ai.core.security.vault.KeystoreUnavailableException("Simulated unavailable Keystore"))
        }

        override fun generateFreshPassphrase(): Result<ByteArray> {
            pass = byteArrayOf(32, 31, 30, 29, 28, 27, 26, 25, 24, 23, 22, 21, 20, 19, 18, 17,
                16, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1)
            return Result.success(pass.copyOf())
        }

        override fun wipePassphrase(passphrase: ByteArray) {
            Arrays.fill(passphrase, 0.toByte())
        }

        override fun isHardwareKeystoreAvailable(): Boolean = isAvailable
    }
}
