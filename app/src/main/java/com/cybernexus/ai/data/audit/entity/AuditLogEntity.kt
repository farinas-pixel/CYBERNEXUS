package com.cybernexus.ai.data.audit.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.cybernexus.ai.domain.audit.model.AuditCategory
import com.cybernexus.ai.domain.audit.model.AuditEventType
import com.cybernexus.ai.domain.audit.model.SecurityTimelineEvent

/**
 * Room Entity mapping to `audit_log_entries` table.
 * Schema Version: 1 (Strictly typed, non-overlapping columns, non-destructive).
 */
@Entity(
    tableName = "audit_log_entries",
    indices = [
        Index(value = ["timestamp"]),
        Index(value = ["category"]),
        Index(value = ["event_type"]),
        Index(value = ["event_id"], unique = true)
    ]
)
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "event_id")
    val eventId: String,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long,

    @ColumnInfo(name = "category")
    val category: String,

    @ColumnInfo(name = "event_type")
    val eventType: String,

    @ColumnInfo(name = "severity")
    val severity: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "target_resource")
    val targetResource: String?,

    @ColumnInfo(name = "action_taken")
    val actionTaken: String,

    @ColumnInfo(name = "details_payload")
    val detailsPayload: String?,

    @ColumnInfo(name = "privacy_classification")
    val privacyClassification: String = "STRICTLY_LOCAL",

    @ColumnInfo(name = "is_encrypted_at_rest")
    val isEncryptedAtRest: Boolean = true
) {
    fun toDomainEvent(): SecurityTimelineEvent {
        val cat = try {
            AuditCategory.valueOf(category)
        } catch (_: Exception) {
            AuditCategory.SYSTEM
        }

        val type = AuditEventType.fromNameOrNull(eventType) ?: AuditEventType.PLATFORM_INIT

        return SecurityTimelineEvent(
            id = id,
            eventId = eventId,
            timestamp = timestamp,
            category = cat,
            eventType = type,
            severity = severity,
            title = title,
            description = description,
            targetResource = targetResource,
            actionTaken = actionTaken,
            details = AuditDetailsSerializer.deserialize(detailsPayload),
            privacyClassification = privacyClassification,
            isEncryptedAtRest = isEncryptedAtRest
        )
    }

    companion object {
        fun fromDomainEvent(event: SecurityTimelineEvent): AuditLogEntity {
            return AuditLogEntity(
                id = event.id,
                eventId = event.eventId,
                timestamp = event.timestamp,
                category = event.category.name,
                eventType = event.eventType.name,
                severity = event.severity,
                title = event.title,
                description = event.description,
                targetResource = event.targetResource,
                actionTaken = event.actionTaken,
                detailsPayload = AuditDetailsSerializer.serialize(event.details),
                privacyClassification = "STRICTLY_LOCAL",
                isEncryptedAtRest = true
            )
        }
    }
}
