package com.cybernexus.ai.domain.privacy.repository

import com.cybernexus.ai.domain.privacy.model.PrivacySettings
import kotlinx.coroutines.flow.Flow

/**
 * Interface contract for managing persistent Zero-Trust Governance & Privacy Guardian defensive policies.
 */
interface PrivacyGuardianRepository {
    val settingsFlow: Flow<PrivacySettings>

    fun getSettings(): PrivacySettings

    suspend fun updateBiometricQuantumAuth(enabled: Boolean)
    suspend fun updateContinuousVerification(enabled: Boolean)
    suspend fun updateAutonomousQuarantine(enabled: Boolean)
    suspend fun updateEncryptedMemoryPinning(enabled: Boolean)
    suspend fun updateStrictlyLocalExecution(enabled: Boolean)
    suspend fun updateAuditVaultLogging(enabled: Boolean)
    suspend fun updateSelectedAlgorithm(algorithm: String)

    suspend fun updateClipboardGuard(enabled: Boolean)
    suspend fun updateTrackerBlocking(enabled: Boolean)
    suspend fun updateLocationObfuscation(enabled: Boolean)
    suspend fun updateSensorAccessNotice(enabled: Boolean)

    suspend fun resetToDefaults()
}
