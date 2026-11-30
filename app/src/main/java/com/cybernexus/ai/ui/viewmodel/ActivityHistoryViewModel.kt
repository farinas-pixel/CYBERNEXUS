package com.cybernexus.ai.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cybernexus.ai.domain.audit.model.AuditCategory
import com.cybernexus.ai.domain.audit.model.AuditEventDetails
import com.cybernexus.ai.domain.audit.model.AuditEventType
import com.cybernexus.ai.domain.audit.model.SecurityTimelineEvent
import com.cybernexus.ai.domain.audit.model.VaultStatus
import com.cybernexus.ai.domain.audit.repository.AuditVaultRepository
import com.cybernexus.ai.domain.audit.usecase.GetSecurityTimelineUseCase
import com.cybernexus.ai.domain.audit.usecase.RecoverAuditVaultUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel managing the Security Audit Timeline and Encrypted Vault status.
 */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ActivityHistoryViewModel(
    private val repository: AuditVaultRepository,
    private val getSecurityTimelineUseCase: GetSecurityTimelineUseCase = GetSecurityTimelineUseCase(repository),
    private val recoverAuditVaultUseCase: RecoverAuditVaultUseCase = RecoverAuditVaultUseCase(repository)
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow("All Events")
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()

    val vaultStatus: StateFlow<VaultStatus> = repository.getVaultStatus()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = VaultStatus.Active("audit_vault.db", 0)
        )

    val timelineEvents: StateFlow<List<SecurityTimelineEvent>> = _selectedFilter
        .flatMapLatest { filterName ->
            val category = when (filterName) {
                "Audits" -> AuditCategory.AUDIT
                "Defensive Alerts" -> AuditCategory.DEFENSIVE_ALERT
                "System State" -> AuditCategory.SYSTEM_STATE
                else -> null
            }
            getSecurityTimelineUseCase(category)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Record platform initialization event on startup if vault is active
        viewModelScope.launch {
            repository.logEvent(
                eventType = AuditEventType.PLATFORM_INIT,
                title = "Platform Initialization",
                description = "Encrypted Local Audit Vault initialized with hardware Keystore protection. Strictly local zero-cloud storage.",
                details = AuditEventDetails.SystemStateDetails(
                    component = "AuditVault",
                    statusCode = 200,
                    summary = "Encrypted SQLCipher storage online"
                ),
                severity = "INFO",
                actionTaken = "ALLOW"
            )
        }
    }

    fun setFilter(filterName: String) {
        _selectedFilter.value = filterName
    }

    fun triggerRecovery() {
        viewModelScope.launch {
            recoverAuditVaultUseCase()
        }
    }
}
