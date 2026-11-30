package com.cybernexus.ai.ui.viewmodel

import com.cybernexus.ai.domain.audit.model.AuditCategory
import com.cybernexus.ai.domain.audit.model.AuditEventDetails
import com.cybernexus.ai.domain.audit.model.AuditEventType
import com.cybernexus.ai.domain.audit.model.SecurityTimelineEvent
import com.cybernexus.ai.domain.audit.model.VaultStatus
import com.cybernexus.ai.domain.audit.repository.AuditVaultRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ActivityHistoryViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var mockRepository: MockAuditVaultRepository
    private lateinit var viewModel: ActivityHistoryViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockRepository = MockAuditVaultRepository()
        viewModel = ActivityHistoryViewModel(mockRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialPlatformEvent_isLoggedOnInitialization() = runTest {
        advanceUntilIdle()
        assertEquals(1, mockRepository.loggedEvents.size)
        val event = mockRepository.loggedEvents[0]
        assertEquals(AuditEventType.PLATFORM_INIT, event.eventType)
        assertEquals(AuditCategory.SYSTEM, event.category)
    }

    @Test
    fun filterChanges_updateSelectedFilterState() = runTest {
        assertEquals("All Events", viewModel.selectedFilter.value)

        viewModel.setFilter("Defensive Alerts")
        assertEquals("Defensive Alerts", viewModel.selectedFilter.value)

        viewModel.setFilter("Audits")
        assertEquals("Audits", viewModel.selectedFilter.value)

        viewModel.setFilter("System State")
        assertEquals("System State", viewModel.selectedFilter.value)
    }

    @Test
    fun triggerRecovery_invokesRepositoryRecoverVault() = runTest {
        viewModel.triggerRecovery()
        advanceUntilIdle()
        assertTrue("Recovery must be invoked", mockRepository.recoverVaultCalled)
    }

    private class MockAuditVaultRepository : AuditVaultRepository {
        val loggedEvents = mutableListOf<SecurityTimelineEvent>()
        var recoverVaultCalled = false
        private val statusFlow = MutableStateFlow<VaultStatus>(VaultStatus.Active("audit_vault.db", 0))
        private val eventsFlow = MutableStateFlow<List<SecurityTimelineEvent>>(emptyList())

        override fun getTimelineEvents(category: AuditCategory?): Flow<List<SecurityTimelineEvent>> = eventsFlow

        override fun getVaultStatus(): Flow<VaultStatus> = statusFlow

        override suspend fun logEvent(
            eventType: AuditEventType,
            title: String,
            description: String,
            details: AuditEventDetails?,
            severity: String,
            actionTaken: String,
            targetResource: String?
        ): Result<Unit> {
            val event = SecurityTimelineEvent(
                eventId = "mock-${loggedEvents.size + 1}",
                timestamp = System.currentTimeMillis(),
                category = eventType.category,
                eventType = eventType,
                severity = severity,
                title = title,
                description = description,
                targetResource = targetResource,
                actionTaken = actionTaken,
                details = details,
                privacyClassification = "STRICTLY_LOCAL",
                isEncryptedAtRest = true
            )
            loggedEvents.add(event)
            eventsFlow.value = loggedEvents.toList()
            return Result.success(Unit)
        }

        override suspend fun recoverVault(): Result<Unit> {
            recoverVaultCalled = true
            statusFlow.value = VaultStatus.Recovered("audit_vault_new.db", "audit_vault.db")
            return Result.success(Unit)
        }

        override suspend fun pruneOldEvents(retentionDays: Int, maxCount: Int): Result<Int> = Result.success(0)
    }
}
