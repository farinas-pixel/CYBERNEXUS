package com.cybernexus.ai.data.audit

import com.cybernexus.ai.data.audit.dao.AuditLogDao
import com.cybernexus.ai.data.audit.entity.AuditDetailsSerializer
import com.cybernexus.ai.data.audit.entity.AuditLogEntity
import com.cybernexus.ai.domain.audit.model.AuditCategory
import com.cybernexus.ai.domain.audit.model.AuditEventDetails
import com.cybernexus.ai.domain.audit.model.AuditEventType
import com.cybernexus.ai.domain.audit.model.SecurityTimelineEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.atomic.AtomicLong

/**
 * Unit tests verifying [AuditLogDao] behavioral contracts, indexing logic,
 * filtering, chronological sorting, and sealed detail serialization.
 */
class AuditLogDaoTest {

    private lateinit var dao: AuditLogDao

    @Before
    fun setUp() {
        dao = FakeAuditLogDao()
    }

    @Test
    fun insertAndRetrieve_sortsChronologicallyDescending() = runBlocking {
        val event1 = createTestEntity(eventId = "evt-1", timestamp = 1000L, category = "SYSTEM")
        val event2 = createTestEntity(eventId = "evt-2", timestamp = 3000L, category = "DEFENSIVE_ALERT")
        val event3 = createTestEntity(eventId = "evt-3", timestamp = 2000L, category = "AUDIT")

        dao.insert(event1)
        dao.insert(event2)
        dao.insert(event3)

        val allEvents = dao.getAllEvents().first()
        assertEquals(3, allEvents.size)
        assertEquals("evt-2", allEvents[0].eventId) // 3000L newest
        assertEquals("evt-3", allEvents[1].eventId) // 2000L
        assertEquals("evt-1", allEvents[2].eventId) // 1000L oldest
    }

    @Test
    fun categoryFiltering_returnsOnlyMatchingEntries() = runBlocking {
        dao.insert(createTestEntity(eventId = "evt-sys", timestamp = 100L, category = "SYSTEM"))
        dao.insert(createTestEntity(eventId = "evt-alert1", timestamp = 200L, category = "DEFENSIVE_ALERT"))
        dao.insert(createTestEntity(eventId = "evt-alert2", timestamp = 300L, category = "DEFENSIVE_ALERT"))
        dao.insert(createTestEntity(eventId = "evt-audit", timestamp = 400L, category = "AUDIT"))

        val defensiveAlerts = dao.getEventsByCategory("DEFENSIVE_ALERT").first()
        assertEquals(2, defensiveAlerts.size)
        assertTrue(defensiveAlerts.all { it.category == "DEFENSIVE_ALERT" })

        val auditEvents = dao.getEventsByCategory("AUDIT").first()
        assertEquals(1, auditEvents.size)
        assertEquals("evt-audit", auditEvents[0].eventId)
    }

    @Test
    fun idempotentInsertion_ignoresDuplicateEventIds() = runBlocking {
        val entry1 = createTestEntity(eventId = "duplicate-id", timestamp = 100L, category = "SYSTEM")
        val entry2 = createTestEntity(eventId = "duplicate-id", timestamp = 200L, category = "DEFENSIVE_ALERT")

        val id1 = dao.insert(entry1)
        val id2 = dao.insert(entry2)

        assertTrue(id1 > 0)
        assertEquals(-1L, id2) // OnConflictStrategy.IGNORE returns -1 on conflict
        assertEquals(1L, dao.getCount())
    }

    @Test
    fun pruningOldEvents_deletesOnlyRecordsBeforeCutoff() = runBlocking {
        dao.insert(createTestEntity(eventId = "old-1", timestamp = 100L, category = "SYSTEM"))
        dao.insert(createTestEntity(eventId = "old-2", timestamp = 200L, category = "SYSTEM"))
        dao.insert(createTestEntity(eventId = "new-1", timestamp = 500L, category = "SYSTEM"))
        dao.insert(createTestEntity(eventId = "new-2", timestamp = 600L, category = "SYSTEM"))

        val deletedCount = dao.pruneOldEvents(cutoffTimestamp = 300L)
        assertEquals(2, deletedCount)
        assertEquals(2L, dao.getCount())

        val remaining = dao.getAllEvents().first()
        assertEquals("new-2", remaining[0].eventId)
        assertEquals("new-1", remaining[1].eventId)
    }

    @Test
    fun pruningExcessEvents_capsDatabaseAtMaxCount() = runBlocking {
        for (i in 1..25) {
            dao.insert(createTestEntity(eventId = "item-$i", timestamp = i * 10L, category = "AUDIT"))
        }
        assertEquals(25L, dao.getCount())

        val pruned = dao.pruneExcessEvents(maxCount = 10)
        assertEquals(15, pruned)
        assertEquals(10L, dao.getCount())

        val remaining = dao.getAllEvents().first()
        assertEquals("item-25", remaining[0].eventId) // Newest retained
        assertEquals("item-16", remaining[9].eventId) // 10th newest retained
    }

    @Test
    fun serializationOfSealedDetails_preservesAllSubtypesWithoutJson() {
        val linkDetails = AuditEventDetails.LinkDetails(
            sanitizedHost = "secure.gateway.internal",
            port = 8443,
            scheme = "https",
            riskScore = 85,
            riskLevel = "HIGH",
            topCategory = "PHISHING",
            redirectHops = 3
        )
        val serializedLink = AuditDetailsSerializer.serialize(linkDetails)
        assertNotNull(serializedLink)
        val deserializedLink = AuditDetailsSerializer.deserialize(serializedLink) as? AuditEventDetails.LinkDetails
        assertNotNull(deserializedLink)
        assertEquals("secure.gateway.internal", deserializedLink?.sanitizedHost)
        assertEquals(8443, deserializedLink?.port)
        assertEquals(85, deserializedLink?.riskScore)

        val qrDetails = AuditEventDetails.QrDetails(
            payloadType = "WIFI",
            riskScore = 90,
            riskLevel = "CRITICAL",
            topThreatCategory = "ROGUE_AP",
            hasEmbeddedUrl = false,
            sanitizedSubject = "Free_Public_Wifi"
        )
        val serializedQr = AuditDetailsSerializer.serialize(qrDetails)
        val deserializedQr = AuditDetailsSerializer.deserialize(serializedQr) as? AuditEventDetails.QrDetails
        assertEquals("WIFI", deserializedQr?.payloadType)
        assertEquals("Free_Public_Wifi", deserializedQr?.sanitizedSubject)
        assertEquals(90, deserializedQr?.riskScore)

        val recoveryDetails = AuditEventDetails.VaultRecoveryDetails(
            priorDatabaseName = "audit_vault.db",
            newDatabaseName = "audit_vault_1718000000000.db",
            recoveryReason = "Key invalidation",
            timestamp = 1718000000000L
        )
        val serializedRec = AuditDetailsSerializer.serialize(recoveryDetails)
        val deserializedRec = AuditDetailsSerializer.deserialize(serializedRec) as? AuditEventDetails.VaultRecoveryDetails
        assertEquals("audit_vault.db", deserializedRec?.priorDatabaseName)
        assertEquals("audit_vault_1718000000000.db", deserializedRec?.newDatabaseName)
    }

    @Test
    fun domainEventMapping_roundTripIntegrity() {
        val domainEvent = SecurityTimelineEvent(
            id = 42,
            eventId = "evt-uuid-test",
            timestamp = 1718000000000L,
            category = AuditCategory.DEFENSIVE_ALERT,
            eventType = AuditEventType.LINK_THREAT_DETECTED,
            severity = "CRITICAL",
            title = "Malicious URL Blocked",
            description = "Attempted connection to deceptive domain blocked.",
            targetResource = "malware.example.com",
            actionTaken = "BLOCK",
            details = AuditEventDetails.LinkDetails("malware.example.com", 443, "https", 95, "CRITICAL"),
            privacyClassification = "STRICTLY_LOCAL",
            isEncryptedAtRest = true
        )

        val entity = AuditLogEntity.fromDomainEvent(domainEvent)
        assertEquals(42L, entity.id)
        assertEquals("evt-uuid-test", entity.eventId)
        assertEquals("DEFENSIVE_ALERT", entity.category)
        assertEquals("LINK_THREAT_DETECTED", entity.eventType)
        assertEquals("STRICTLY_LOCAL", entity.privacyClassification)

        val mappedBack = entity.toDomainEvent()
        assertEquals(domainEvent.id, mappedBack.id)
        assertEquals(domainEvent.eventId, mappedBack.eventId)
        assertEquals(domainEvent.category, mappedBack.category)
        assertEquals(domainEvent.eventType, mappedBack.eventType)
        assertEquals(domainEvent.title, mappedBack.title)
        assertEquals(domainEvent.targetResource, mappedBack.targetResource)
        assertEquals("STRICTLY_LOCAL", mappedBack.privacyClassification)
    }

    private fun createTestEntity(
        eventId: String,
        timestamp: Long,
        category: String
    ): AuditLogEntity {
        return AuditLogEntity(
            id = 0,
            eventId = eventId,
            timestamp = timestamp,
            category = category,
            eventType = "PLATFORM_INIT",
            severity = "INFO",
            title = "Test Event",
            description = "Description for $eventId",
            targetResource = null,
            actionTaken = "ALLOW",
            detailsPayload = null,
            privacyClassification = "STRICTLY_LOCAL",
            isEncryptedAtRest = true
        )
    }
}

/**
 * In-memory test double for [AuditLogDao] running deterministically on host JVM.
 */
class FakeAuditLogDao : AuditLogDao {
    private val idGen = AtomicLong(1)
    private val entries = mutableListOf<AuditLogEntity>()
    private val flow = MutableStateFlow<List<AuditLogEntity>>(emptyList())

    private fun notifyChanges() {
        flow.value = entries.sortedByDescending { it.timestamp }
    }

    override suspend fun insert(entry: AuditLogEntity): Long {
        if (entries.any { it.eventId == entry.eventId }) {
            return -1L
        }
        val assignedId = if (entry.id == 0L) idGen.getAndIncrement() else entry.id
        val persistentEntry = entry.copy(id = assignedId)
        entries.add(persistentEntry)
        notifyChanges()
        return assignedId
    }

    override fun getAllEvents(): Flow<List<AuditLogEntity>> = flow

    override fun getEventsByCategory(category: String): Flow<List<AuditLogEntity>> {
        return flow.map { list -> list.filter { it.category == category } }
    }

    override suspend fun getCount(): Long = entries.size.toLong()

    override suspend fun pruneOldEvents(cutoffTimestamp: Long): Int {
        val initialSize = entries.size
        entries.removeAll { it.timestamp < cutoffTimestamp }
        val removed = initialSize - entries.size
        if (removed > 0) notifyChanges()
        return removed
    }

    override suspend fun pruneExcessEvents(maxCount: Int): Int {
        if (entries.size <= maxCount) return 0
        val sorted = entries.sortedByDescending { it.timestamp }
        val toKeep = sorted.take(maxCount).map { it.eventId }.toSet()
        val initialSize = entries.size
        entries.removeAll { !toKeep.contains(it.eventId) }
        val removed = initialSize - entries.size
        if (removed > 0) notifyChanges()
        return removed
    }

    override suspend fun clearAll() {
        entries.clear()
        notifyChanges()
    }
}
