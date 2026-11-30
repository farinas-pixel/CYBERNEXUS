package com.cybernexus.ai.data.audit.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.cybernexus.ai.data.audit.dao.AuditLogDao
import com.cybernexus.ai.data.audit.entity.AuditLogEntity

/**
 * Room Database for the Encrypted Local Audit Vault.
 * Schema version 1, exportSchema = false. Destructive migration is strictly forbidden.
 */
@Database(
    entities = [AuditLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AuditVaultDatabase : RoomDatabase() {
    abstract fun auditLogDao(): AuditLogDao
}
