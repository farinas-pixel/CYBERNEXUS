package com.cybernexus.ai.domain.privacy.model

/**
 * Encapsulates persistent Zero-Trust Governance & Privacy Guardian security policies.
 * Inviolably preserves STRICTLY_LOCAL execution and defensive privacy controls.
 */
data class PrivacySettings(
    val biometricQuantumAuth: Boolean = true,
    val continuousVerification: Boolean = true,
    val autonomousQuarantine: Boolean = true,
    val encryptedMemoryPinning: Boolean = true,
    val strictlyLocalExecution: Boolean = true,
    val auditVaultLogging: Boolean = true,
    val selectedAlgorithm: String = "Kyber-1024",
    val clipboardGuard: Boolean = true,
    val trackerBlocking: Boolean = true,
    val locationObfuscation: Boolean = false,
    val sensorAccessNotice: Boolean = true
)
