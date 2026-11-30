package com.cybernexus.ai.domain.privacy

import com.cybernexus.ai.data.privacy.repository.PrivacyGuardianRepositoryImpl
import com.cybernexus.ai.domain.privacy.model.PrivacySettings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit Test Suite for [PrivacyGuardianRepositoryImpl] and [PrivacySettings].
 * Verifies defensive zero-trust controls, persistent preference updates,
 * default safety invariants, and reactive StateFlow emissions.
 */
class PrivacyGuardianRepositoryTest {

    private lateinit var repository: PrivacyGuardianRepositoryImpl

    @Before
    fun setUp() {
        // Construct repository with in-memory fallback (null context)
        repository = PrivacyGuardianRepositoryImpl(context = null)
    }

    @Test
    fun test_defaultPrivacySettings_enforcesSafeZeroTrustBaselines() {
        val settings = repository.getSettings()

        // Privacy Guardian defensive controls
        assertTrue(settings.clipboardGuard)
        assertTrue(settings.trackerBlocking)
        assertFalse(settings.locationObfuscation)
        assertTrue(settings.sensorAccessNotice)

        // Zero-Trust Titan-M2 policies
        assertTrue(settings.biometricQuantumAuth)
        assertTrue(settings.continuousVerification)
        assertTrue(settings.autonomousQuarantine)
        assertTrue(settings.encryptedMemoryPinning)
        assertTrue(settings.strictlyLocalExecution)
        assertTrue(settings.auditVaultLogging)

        // Default NIST Level 5 algorithm
        assertEquals("Kyber-1024", settings.selectedAlgorithm)
    }

    @Test
    fun test_privacyToggles_updateStateAndFlowReactivity() = runBlocking {
        repository.updateClipboardGuard(false)
        assertFalse(repository.getSettings().clipboardGuard)
        assertFalse(repository.settingsFlow.first().clipboardGuard)

        repository.updateTrackerBlocking(false)
        assertFalse(repository.getSettings().trackerBlocking)

        repository.updateLocationObfuscation(true)
        assertTrue(repository.getSettings().locationObfuscation)

        repository.updateSensorAccessNotice(false)
        assertFalse(repository.getSettings().sensorAccessNotice)
    }

    @Test
    fun test_zeroTrustGovernanceToggles_updateCorrectly() = runBlocking {
        repository.updateBiometricQuantumAuth(false)
        assertFalse(repository.getSettings().biometricQuantumAuth)

        repository.updateContinuousVerification(false)
        assertFalse(repository.getSettings().continuousVerification)

        repository.updateAutonomousQuarantine(false)
        assertFalse(repository.getSettings().autonomousQuarantine)

        repository.updateEncryptedMemoryPinning(false)
        assertFalse(repository.getSettings().encryptedMemoryPinning)

        repository.updateStrictlyLocalExecution(false)
        assertFalse(repository.getSettings().strictlyLocalExecution)

        repository.updateAuditVaultLogging(false)
        assertFalse(repository.getSettings().auditVaultLogging)

        repository.updateSelectedAlgorithm("Falcon-512")
        assertEquals("Falcon-512", repository.getSettings().selectedAlgorithm)
        assertEquals("Falcon-512", repository.settingsFlow.first().selectedAlgorithm)

        repository.updateSelectedAlgorithm("SPHINCS+")
        assertEquals("SPHINCS+", repository.getSettings().selectedAlgorithm)
    }

    @Test
    fun test_customInitialSettings_constructedProperly() {
        val custom = PrivacySettings(
            clipboardGuard = false,
            trackerBlocking = false,
            locationObfuscation = true,
            sensorAccessNotice = false,
            biometricQuantumAuth = false,
            continuousVerification = false,
            autonomousQuarantine = false,
            encryptedMemoryPinning = false,
            strictlyLocalExecution = false,
            auditVaultLogging = false,
            selectedAlgorithm = "Falcon-512"
        )
        val customRepo = PrivacyGuardianRepositoryImpl(context = null, initialSettings = custom)
        assertEquals(custom, customRepo.getSettings())
    }
}
