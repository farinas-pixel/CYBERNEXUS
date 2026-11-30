package com.cybernexus.ai.core.security.vault

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.SecureRandom
import java.security.UnrecoverableKeyException
import java.util.Arrays
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Interface contract for managing the local audit vault encryption key lifecycle.
 */
interface VaultKeyManager {
    /**
     * Retrieves the existing database encryption key (DEK) or generates and wraps a new one.
     * The returned byte array MUST be deterministically wiped using [wipePassphrase]
     * immediately after eager database initialization probe succeeds.
     */
    fun getOrCreatePassphrase(): Result<ByteArray>

    /**
     * Generates a completely fresh Master Key and wrapped DEK, clearing any invalidated key material.
     * Invoked during vault recovery to guarantee fresh storage without reusing broken keys.
     */
    fun generateFreshPassphrase(): Result<ByteArray>

    /**
     * Securely wipes a key byte array in memory by overwriting all bytes with zeroes.
     */
    fun wipePassphrase(passphrase: ByteArray)

    /**
     * Checks if AndroidKeyStore hardware security is operational.
     */
    fun isHardwareKeystoreAvailable(): Boolean
}

/**
 * Production implementation of [VaultKeyManager] utilizing a Two-Tier Cryptographic Architecture:
 * - KEK (Key Encryption Key): AES-256-GCM managed inside the AndroidKeyStore hardware vault.
 * - DEK (Data Encryption Key): 256-bit cryptographically secure random bytes wrapped via AES-GCM
 *   and persisted in private encrypted metadata preferences.
 *
 * INVIOLABLE SECURITY GUARANTEES:
 * 1. Plaintext DEK is NEVER persisted to disk or shared preferences.
 * 2. If AndroidKeyStore is unavailable or fails, persistent storage is aborted with failure.
 *    No unencrypted fallback database is ever created.
 * 3. Memory wiping overwrites the byte array with zeroes.
 */
class AndroidVaultKeyManager(
    private val context: Context,
    private val prefsName: String = PREFS_VAULT_KEYS,
    private val kekAlias: String = MASTER_KEY_ALIAS
) : VaultKeyManager {

    private val keyStore: KeyStore by lazy {
        KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
    }

    private val sharedPreferences: SharedPreferences by lazy {
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
    }

    override fun isHardwareKeystoreAvailable(): Boolean {
        return try {
            val ks = KeyStore.getInstance(KEYSTORE_PROVIDER)
            ks.load(null)
            true
        } catch (_: Exception) {
            false
        }
    }

    @Synchronized
    override fun getOrCreatePassphrase(): Result<ByteArray> {
        return try {
            val encryptedDekBase64 = sharedPreferences.getString(KEY_ENCRYPTED_DEK, null)
            val ivBase64 = sharedPreferences.getString(KEY_DEK_IV, null)

            if (encryptedDekBase64 != null && ivBase64 != null) {
                // Existing DEK: Decrypt using KEK
                val masterKey = getMasterKey() ?: return Result.failure(
                    KeyMaterialMissingException("Master key $kekAlias not found in AndroidKeyStore")
                )
                val encryptedDek = Base64.decode(encryptedDekBase64, Base64.NO_WRAP)
                val iv = Base64.decode(ivBase64, Base64.NO_WRAP)

                val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
                val spec = GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
                cipher.init(Cipher.DECRYPT_MODE, masterKey, spec)

                val dek = cipher.doFinal(encryptedDek)
                Result.success(dek)
            } else {
                // Generate fresh 256-bit DEK and wrap with KEK
                val masterKey = getOrCreateMasterKey()
                val dek = ByteArray(DEK_SIZE_BYTES).apply {
                    SecureRandom().nextBytes(this)
                }

                val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
                cipher.init(Cipher.ENCRYPT_MODE, masterKey)
                val iv = cipher.iv
                val encryptedDek = cipher.doFinal(dek)

                sharedPreferences.edit()
                    .putString(KEY_ENCRYPTED_DEK, Base64.encodeToString(encryptedDek, Base64.NO_WRAP))
                    .putString(KEY_DEK_IV, Base64.encodeToString(iv, Base64.NO_WRAP))
                    .apply()

                Result.success(dek)
            }
        } catch (e: KeyPermanentlyInvalidatedException) {
            Result.failure(VaultKeyInvalidatedException("AndroidKeyStore master key permanently invalidated", e))
        } catch (e: UnrecoverableKeyException) {
            Result.failure(VaultKeyInvalidatedException("Master key unrecoverable", e))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    @Synchronized
    override fun generateFreshPassphrase(): Result<ByteArray> {
        return try {
            // Delete invalidated Master Key from AndroidKeyStore if present
            if (keyStore.containsAlias(kekAlias)) {
                try {
                    keyStore.deleteEntry(kekAlias)
                } catch (_: Exception) {}
            }

            // Clear old wrapped DEK and IV preferences
            sharedPreferences.edit()
                .remove(KEY_ENCRYPTED_DEK)
                .remove(KEY_DEK_IV)
                .commit()

            // Generate fresh Master Key and fresh 256-bit DEK
            val masterKey = getOrCreateMasterKey()
            val dek = ByteArray(DEK_SIZE_BYTES).apply {
                SecureRandom().nextBytes(this)
            }

            val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, masterKey)
            val iv = cipher.iv
            val encryptedDek = cipher.doFinal(dek)

            sharedPreferences.edit()
                .putString(KEY_ENCRYPTED_DEK, Base64.encodeToString(encryptedDek, Base64.NO_WRAP))
                .putString(KEY_DEK_IV, Base64.encodeToString(iv, Base64.NO_WRAP))
                .apply()

            Result.success(dek)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun wipePassphrase(passphrase: ByteArray) {
        Arrays.fill(passphrase, 0.toByte())
    }

    private fun getMasterKey(): SecretKey? {
        return if (keyStore.containsAlias(kekAlias)) {
            val entry = keyStore.getEntry(kekAlias, null) as? KeyStore.SecretKeyEntry
            entry?.secretKey
        } else {
            null
        }
    }

    private fun getOrCreateMasterKey(): SecretKey {
        getMasterKey()?.let { return it }

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            KEYSTORE_PROVIDER
        )

        val specBuilder = KeyGenParameterSpec.Builder(
            kekAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .setUserAuthenticationRequired(false) // Background scanning allowed without biometric prompt

        keyGenerator.init(specBuilder.build())
        return keyGenerator.generateKey()
    }

    companion object {
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val MASTER_KEY_ALIAS = "cybernexus_audit_vault_kek"
        private const val PREFS_VAULT_KEYS = "cybernexus_vault_keys"
        private const val KEY_ENCRYPTED_DEK = "encrypted_dek"
        private const val KEY_DEK_IV = "dek_iv"
        private const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_LENGTH_BITS = 128
        private const val DEK_SIZE_BYTES = 32 // 256 bits
    }
}

class KeyMaterialMissingException(message: String) : Exception(message)
class VaultKeyInvalidatedException(message: String, cause: Throwable? = null) : Exception(message, cause)
class KeystoreUnavailableException(message: String, cause: Throwable? = null) : Exception(message, cause)
