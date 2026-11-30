package com.cybernexus.ai.data.audit.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cybernexus.ai.data.audit.entity.AuditLogEntity
import kotlinx.coroutines.flow.Flow

/**
 * Room Data Access Object for Encrypted Audit Log entries.
 */
@Dao
interface AuditLogDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entry: AuditLogEntity): Long

    @Query("SELECT * FROM audit_log_entries ORDER BY timestamp DESC")
    fun getAllEvents(): Flow<List<AuditLogEntity>>

    @Query("SELECT * FROM audit_log_entries WHERE category = :category ORDER BY timestamp DESC")
    fun getEventsByCategory(category: String): Flow<List<AuditLogEntity>>

    @Query("SELECT COUNT(*) FROM audit_log_entries")
    suspend fun getCount(): Long

    @Query("DELETE FROM audit_log_entries WHERE timestamp < :cutoffTimestamp")
    suspend fun pruneOldEvents(cutoffTimestamp: Long): Int

    @Query("DELETE FROM audit_log_entries WHERE id NOT IN (SELECT id FROM audit_log_entries ORDER BY timestamp DESC LIMIT :maxCount)")
    suspend fun pruneExcessEvents(maxCount: Int): Int

    @Query("DELETE FROM audit_log_entries")
    suspend fun clearAll()
}
