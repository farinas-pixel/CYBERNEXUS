package com.cybernexus.ai.data.privacy.repository

import android.content.Context
import android.content.SharedPreferences
import com.cybernexus.ai.domain.privacy.model.PrivacySettings
import com.cybernexus.ai.domain.privacy.repository.PrivacyGuardianRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

/**
 * Production implementation of [PrivacyGuardianRepository] backed by private SharedPreferences.
 * Gracefully operates in memory when [context] is null (e.g. JVM unit tests).
 */
class PrivacyGuardianRepositoryImpl(
    private val context: Context? = null,
    private val prefsName: String = PREFS_PRIVACY_GUARDIAN,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val initialSettings: PrivacySettings = PrivacySettings()
) : PrivacyGuardianRepository {

    companion object {
        const val PREFS_PRIVACY_GUARDIAN = "cybernexus_privacy_guardian_prefs"
        private const val KEY_BIOMETRIC_AUTH = "key_biometric_quantum_auth"
        private const val KEY_CONTINUOUS_VERIFICATION = "key_continuous_verification"
        private const val KEY_AUTONOMOUS_QUARANTINE = "key_autonomous_quarantine"
        private const val KEY_ENCRYPTED_MEMORY_PINNING = "key_encrypted_memory_pinning"
        private const val KEY_STRICTLY_LOCAL = "key_strictly_local_execution"
        private const val KEY_AUDIT_LOGGING = "key_audit_vault_logging"
        private const val KEY_SELECTED_ALGORITHM = "key_selected_algorithm"
        private const val KEY_CLIPBOARD_GUARD = "key_clipboard_guard"
        private const val KEY_TRACKER_BLOCKING = "key_tracker_blocking"
        private const val KEY_LOCATION_OBFUSCATION = "key_location_obfuscation"
        private const val KEY_SENSOR_ACCESS_NOTICE = "key_sensor_access_notice"
    }

    private val sharedPreferences: SharedPreferences? by lazy {
        try {
            context?.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        } catch (_: Throwable) {
            null
        }
    }

    private val _settingsFlow = MutableStateFlow(loadInitialSettings())
    override val settingsFlow: Flow<PrivacySettings> = _settingsFlow.asStateFlow()

    private fun loadInitialSettings(): PrivacySettings {
        val prefs = sharedPreferences ?: return initialSettings
        return PrivacySettings(
            biometricQuantumAuth = prefs.getBoolean(KEY_BIOMETRIC_AUTH, true),
            continuousVerification = prefs.getBoolean(KEY_CONTINUOUS_VERIFICATION, true),
            autonomousQuarantine = prefs.getBoolean(KEY_AUTONOMOUS_QUARANTINE, true),
            encryptedMemoryPinning = prefs.getBoolean(KEY_ENCRYPTED_MEMORY_PINNING, true),
            strictlyLocalExecution = prefs.getBoolean(KEY_STRICTLY_LOCAL, true),
            auditVaultLogging = prefs.getBoolean(KEY_AUDIT_LOGGING, true),
            selectedAlgorithm = prefs.getString(KEY_SELECTED_ALGORITHM, "Kyber-1024") ?: "Kyber-1024",
            clipboardGuard = prefs.getBoolean(KEY_CLIPBOARD_GUARD, true),
            trackerBlocking = prefs.getBoolean(KEY_TRACKER_BLOCKING, true),
            locationObfuscation = prefs.getBoolean(KEY_LOCATION_OBFUSCATION, false),
            sensorAccessNotice = prefs.getBoolean(KEY_SENSOR_ACCESS_NOTICE, true)
        )
    }

    override fun getSettings(): PrivacySettings = _settingsFlow.value

    private suspend fun updatePreference(key: String, value: Any, updateFn: (PrivacySettings) -> PrivacySettings) {
        withContext(ioDispatcher) {
            sharedPreferences?.edit()?.apply {
                when (value) {
                    is Boolean -> putBoolean(key, value)
                    is String -> putString(key, value)
                }
                apply()
            }
        }
        _settingsFlow.update(updateFn)
    }

    override suspend fun updateBiometricQuantumAuth(enabled: Boolean) {
        updatePreference(KEY_BIOMETRIC_AUTH, enabled) { it.copy(biometricQuantumAuth = enabled) }
    }

    override suspend fun updateContinuousVerification(enabled: Boolean) {
        updatePreference(KEY_CONTINUOUS_VERIFICATION, enabled) { it.copy(continuousVerification = enabled) }
    }

    override suspend fun updateAutonomousQuarantine(enabled: Boolean) {
        updatePreference(KEY_AUTONOMOUS_QUARANTINE, enabled) { it.copy(autonomousQuarantine = enabled) }
    }

    override suspend fun updateEncryptedMemoryPinning(enabled: Boolean) {
        updatePreference(KEY_ENCRYPTED_MEMORY_PINNING, enabled) { it.copy(encryptedMemoryPinning = enabled) }
    }

    override suspend fun updateStrictlyLocalExecution(enabled: Boolean) {
        updatePreference(KEY_STRICTLY_LOCAL, enabled) { it.copy(strictlyLocalExecution = enabled) }
    }

    override suspend fun updateAuditVaultLogging(enabled: Boolean) {
        updatePreference(KEY_AUDIT_LOGGING, enabled) { it.copy(auditVaultLogging = enabled) }
    }

    override suspend fun updateSelectedAlgorithm(algorithm: String) {
        updatePreference(KEY_SELECTED_ALGORITHM, algorithm) { it.copy(selectedAlgorithm = algorithm) }
    }

    override suspend fun updateClipboardGuard(enabled: Boolean) {
        updatePreference(KEY_CLIPBOARD_GUARD, enabled) { it.copy(clipboardGuard = enabled) }
    }

    override suspend fun updateTrackerBlocking(enabled: Boolean) {
        updatePreference(KEY_TRACKER_BLOCKING, enabled) { it.copy(trackerBlocking = enabled) }
    }

    override suspend fun updateLocationObfuscation(enabled: Boolean) {
        updatePreference(KEY_LOCATION_OBFUSCATION, enabled) { it.copy(locationObfuscation = enabled) }
    }

    override suspend fun updateSensorAccessNotice(enabled: Boolean) {
        updatePreference(KEY_SENSOR_ACCESS_NOTICE, enabled) { it.copy(sensorAccessNotice = enabled) }
    }

    override suspend fun resetToDefaults() {
        val defaults = PrivacySettings()
        withContext(ioDispatcher) {
            sharedPreferences?.edit()?.clear()?.apply()
        }
        _settingsFlow.value = defaults
    }
}
