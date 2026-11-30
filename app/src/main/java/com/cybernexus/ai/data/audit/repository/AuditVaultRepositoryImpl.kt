package com.cybernexus.ai.data.audit.repository

import android.content.Context
import androidx.room.Room
import com.cybernexus.ai.core.security.vault.AndroidVaultKeyManager
import com.cybernexus.ai.core.security.vault.AuditSanitizer
import com.cybernexus.ai.core.security.vault.DefaultVaultRecoveryManager
import com.cybernexus.ai.core.security.vault.VaultFailureType
import com.cybernexus.ai.core.security.vault.VaultKeyManager
import com.cybernexus.ai.core.security.vault.VaultOpenHelperFactoryProvider
import com.cybernexus.ai.core.security.vault.VaultRecoveryManager
import com.cybernexus.ai.data.audit.dao.AuditLogDao
import com.cybernexus.ai.data.audit.db.AuditVaultDatabase
import com.cybernexus.ai.data.audit.entity.AuditLogEntity
import com.cybernexus.ai.domain.audit.model.AuditCategory
import com.cybernexus.ai.domain.audit.model.AuditEventDetails
import com.cybernexus.ai.domain.audit.model.AuditEventType
import com.cybernexus.ai.domain.audit.model.SecurityTimelineEvent
import com.cybernexus.ai.domain.audit.model.VaultStatus
import com.cybernexus.ai.domain.audit.repository.AuditVaultRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Production implementation of [AuditVaultRepository].
 *
 * CRITICAL LIFECYCLE & SECURITY GUARANTEES:
 * 1. Solves Room's lazy database opening by executing an eager open probe
 *    ([db.openHelper.writableDatabase]) immediately upon building the database instance.
 * 2. Deterministically zeroes out temporary key material byte arrays in memory in a finally block.
 * 3. Keystore Failure Fallback: Maintains an in-memory session buffer (never plaintext disk storage).
 * 4. Multi-generation recovery preserves old database files untouched on disk.
 * 5. Strictly local storage located in [context.noBackupFilesDir].
 */
class AuditVaultRepositoryImpl(
    private val context: Context,
    private val keyManager: VaultKeyManager = AndroidVaultKeyManager(context),
    private val recoveryManager: VaultRecoveryManager = DefaultVaultRecoveryManager(context),
    private val customDatabase: AuditVaultDatabase? = null,
    private val customDao: AuditLogDao? = null,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : AuditVaultRepository {

    private val mutex = Mutex()
    private var database: AuditVaultDatabase? = customDatabase
    private var dao: AuditLogDao? = customDao

    private val _vaultStatus = MutableStateFlow<VaultStatus>(VaultStatus.Active(recoveryManager.getActiveDatabaseName(), 0))
    private val vaultStatusFlow = _vaultStatus.asStateFlow()

    // In-memory fallback session buffer when Keystore is unavailable (RAM only, capped at 50 events)
    private val sessionFallbackBuffer = mutableListOf<SecurityTimelineEvent>()
    private val sessionBufferFlow = MutableStateFlow<List<SecurityTimelineEvent>>(emptyList())

    init {
        if (customDao != null) {
            dao = customDao
            _vaultStatus.value = VaultStatus.Active("in_memory.db", 0)
        } else if (customDatabase != null) {
            database = customDatabase
            dao = customDatabase.auditLogDao()
            _vaultStatus.value = VaultStatus.Active("custom_db.db", 0)
        } else {
            initializeVault()
        }
    }

    private fun initializeVault() {
        if (!keyManager.isHardwareKeystoreAvailable()) {
            _vaultStatus.value = VaultStatus.KeystoreUnavailable("AndroidKeyStore hardware unavailable")
            return
        }

        val passphraseResult = keyManager.getOrCreatePassphrase()
        if (passphraseResult.isFailure) {
            val failure = passphraseResult.exceptionOrNull() ?: Exception("Unknown key failure")
            when (recoveryManager.classifyFailure(failure)) {
                VaultFailureType.KEY_INVALIDATED -> {
                    _vaultStatus.value = VaultStatus.KeyInvalidated(
                        recoveryManager.getActiveDatabaseName(),
                        failure.message ?: "Master key invalidated"
                    )
                }
                VaultFailureType.KEYSTORE_UNAVAILABLE -> {
                    _vaultStatus.value = VaultStatus.KeystoreUnavailable(
                        failure.message ?: "Keystore service unavailable"
                    )
                }
                else -> {
                    _vaultStatus.value = VaultStatus.Corrupted(
                        recoveryManager.getActiveDatabaseName(),
                        failure.message ?: "Key material acquisition failed"
                    )
                }
            }
            return
        }

        val passphrase = passphraseResult.getOrThrow()
        try {
            val activeDbName = recoveryManager.getActiveDatabaseName()
            val dbFile = File(context.noBackupFilesDir, activeDbName)
            val openHelperFactory = VaultOpenHelperFactoryProvider.createFactory(passphrase)

            val db = Room.databaseBuilder(
                context.applicationContext,
                AuditVaultDatabase::class.java,
                dbFile.absolutePath
            )
                .openHelperFactory(openHelperFactory)
                .build()

            // EAGER OPEN PROBE: Force Room and SQLCipher to initialize native crypto and verify header HMAC
            db.openHelper.writableDatabase

            database = db
            val activeDao = db.auditLogDao()
            dao = activeDao
            _vaultStatus.value = VaultStatus.Active(activeDbName, 0)
        } catch (e: Exception) {
            val failureType = recoveryManager.classifyFailure(e)
            val activeDbName = recoveryManager.getActiveDatabaseName()
            when (failureType) {
                VaultFailureType.KEY_INVALIDATED -> {
                    _vaultStatus.value = VaultStatus.KeyInvalidated(activeDbName, e.message ?: "Key invalidated")
                }
                VaultFailureType.DATABASE_CORRUPTED, VaultFailureType.DECRYPTION_FAILED -> {
                    _vaultStatus.value = VaultStatus.Corrupted(activeDbName, e.message ?: "Database corrupted or decryption failed")
                }
                else -> {
                    _vaultStatus.value = VaultStatus.Corrupted(activeDbName, e.message ?: "Failed to open encrypted database")
                }
            }
        } finally {
            // ZERO OUT TEMPORARY KEY MATERIAL IN MEMORY
            keyManager.wipePassphrase(passphrase)
        }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    override fun getTimelineEvents(category: AuditCategory?): Flow<List<SecurityTimelineEvent>> {
        return vaultStatusFlow.flatMapLatest {
            val activeDao = dao
            if (activeDao != null) {
                val sourceFlow = if (category == null) {
                    activeDao.getAllEvents()
                } else {
                    activeDao.getEventsByCategory(category.name)
                }
                sourceFlow.map { entities ->
                    entities.map { it.toDomainEvent() }
                }.flowOn(ioDispatcher)
            } else {
                // Fallback: In-memory session buffer
                sessionBufferFlow.map { events ->
                    if (category == null) events else events.filter { it.category == category }
                }
            }
        }
    }

    override fun getVaultStatus(): Flow<VaultStatus> = vaultStatusFlow

    override suspend fun logEvent(
        eventType: AuditEventType,
        title: String,
        description: String,
        details: AuditEventDetails?,
        severity: String,
        actionTaken: String,
        targetResource: String?
    ): Result<Unit> = withContext(ioDispatcher) {
        try {
            // Context-aware sanitization with bounded string lengths & two-tier metric protection
            val sanitizedTitle = AuditSanitizer.sanitizeTitle(title)
            val sanitizedDescription = AuditSanitizer.sanitizeDescription(description)
            val sanitizedResource = AuditSanitizer.sanitizeResource(targetResource)

            val event = SecurityTimelineEvent(
                eventId = UUID.randomUUID().toString(),
                timestamp = System.currentTimeMillis(),
                category = eventType.category,
                eventType = eventType,
                severity = severity,
                title = sanitizedTitle,
                description = sanitizedDescription,
                targetResource = sanitizedResource,
                actionTaken = actionTaken,
                details = details,
                privacyClassification = "STRICTLY_LOCAL",
                isEncryptedAtRest = (dao != null)
            )

            mutex.withLock {
                val activeDao = dao
                if (activeDao != null) {
                    val entity = AuditLogEntity.fromDomainEvent(event)
                    activeDao.insert(entity)
                    val count = activeDao.getCount()
                    val activeDb = recoveryManager.getActiveDatabaseName()
                    _vaultStatus.value = VaultStatus.Active(activeDb, count)
                } else {
                    // Store in in-memory session buffer (bounded to 50 items)
                    sessionFallbackBuffer.add(0, event)
                    if (sessionFallbackBuffer.size > 50) {
                        sessionFallbackBuffer.removeAt(sessionFallbackBuffer.lastIndex)
                    }
                    sessionBufferFlow.value = sessionFallbackBuffer.toList()
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun recoverVault(): Result<Unit> = withContext(ioDispatcher) {
        mutex.withLock {
            try {
                val priorDbName = recoveryManager.getActiveDatabaseName()

                // 1. Safely close current database instance if open
                try {
                    database?.close()
                } catch (_: Exception) {}
                database = null
                dao = null

                // 2. Quarantine corrupted name and generate new timestamped name: audit_vault_<timestamp>.db
                val newDbName = recoveryManager.quarantineAndCreateFreshDbName(
                    priorDbName,
                    "User triggered vault recovery"
                )

                // 3. Initialize fresh database on new filename with fresh key material
                val passphraseResult = keyManager.generateFreshPassphrase()
                if (passphraseResult.isFailure) {
                    _vaultStatus.value = VaultStatus.KeystoreUnavailable("Failed to obtain key material for recovery")
                    return@withContext Result.failure(passphraseResult.exceptionOrNull() ?: Exception("Key failure"))
                }

                val passphrase = passphraseResult.getOrThrow()
                try {
                    val newDao: AuditLogDao
                    if (customDao != null) {
                        dao = customDao
                        newDao = customDao
                    } else {
                        val newDbFile = File(context.noBackupFilesDir, newDbName)
                        val openHelperFactory = VaultOpenHelperFactoryProvider.createFactory(passphrase)

                        val newDb = Room.databaseBuilder(
                            context.applicationContext,
                            AuditVaultDatabase::class.java,
                            newDbFile.absolutePath
                        )
                            .openHelperFactory(openHelperFactory)
                            .build()

                        newDb.openHelper.writableDatabase
                        database = newDb
                        newDao = newDb.auditLogDao()
                        dao = newDao
                    }

                    // 4. Record genesis VAULT_RECOVERY event
                    val genesisEvent = SecurityTimelineEvent(
                        eventId = UUID.randomUUID().toString(),
                        timestamp = System.currentTimeMillis(),
                        category = AuditCategory.SYSTEM,
                        eventType = AuditEventType.VAULT_RECOVERY,
                        severity = "WARNING",
                        title = "Vault Storage Recovered",
                        description = "Fresh encrypted audit vault initialized following recovery. Prior vault archive preserved: $priorDbName",
                        targetResource = priorDbName,
                        actionTaken = "MONITORED",
                        details = AuditEventDetails.VaultRecoveryDetails(
                            priorDatabaseName = priorDbName,
                            newDatabaseName = newDbName,
                            recoveryReason = "User approved recovery",
                            timestamp = System.currentTimeMillis()
                        ),
                        privacyClassification = "STRICTLY_LOCAL",
                        isEncryptedAtRest = true
                    )
                    newDao.insert(AuditLogEntity.fromDomainEvent(genesisEvent))

                    _vaultStatus.value = VaultStatus.Recovered(newDbName, priorDbName)
                    Result.success(Unit)
                } finally {
                    keyManager.wipePassphrase(passphrase)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun pruneOldEvents(retentionDays: Int, maxCount: Int): Result<Int> = withContext(ioDispatcher) {
        mutex.withLock {
            try {
                val activeDao = dao ?: return@withContext Result.success(0)
                val cutoffTimestamp = System.currentTimeMillis() - (retentionDays.toLong() * 24 * 60 * 60 * 1000)
                val prunedByAge = activeDao.pruneOldEvents(cutoffTimestamp)
                val prunedByExcess = activeDao.pruneExcessEvents(maxCount)
                Result.success(prunedByAge + prunedByExcess)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
