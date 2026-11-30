package com.cybernexus.ai.core.security

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory

/**
 * Release build variant implementation of [AppCheckInitializer].
 *
 * Configures Firebase App Check with [PlayIntegrityAppCheckProviderFactory] for
 * production app attestation via Google Play Integrity API.
 *
 * Security Requirements:
 * - Strict build-variant separation prevents debug provider classes or debug tokens
 *   from leaking into release binaries.
 * - Non-blocking execution friendly to the Android main thread.
 * - Graceful exception handling ensuring application startup is never interrupted.
 */
object AppCheckInitializer {
    private const val TAG = "AppCheckInitializer"
    const val PROVIDER_NAME: String = "PlayIntegrity"

    @Volatile
    var isInitialized: Boolean = false
        private set

    /**
     * Initializes Firebase App Check with [PlayIntegrityAppCheckProviderFactory].
     *
     * @param application The hosting Android [Application] instance.
     */
    fun initialize(application: Application) {
        if (isInitialized) {
            Log.d(TAG, "Firebase App Check already initialized ($PROVIDER_NAME). Skipping.")
            return
        }
        try {
            if (FirebaseApp.getApps(application).isEmpty()) {
                Log.w(TAG, "FirebaseApp is not initialized yet. Skipping App Check initialization.")
                return
            }
            val firebaseAppCheck = FirebaseAppCheck.getInstance()
            firebaseAppCheck.installAppCheckProviderFactory(
                PlayIntegrityAppCheckProviderFactory.getInstance()
            )
            isInitialized = true
            Log.d(TAG, "Firebase App Check initialized successfully with PlayIntegrityAppCheckProviderFactory.")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Firebase App Check (Release): ${e.message}", e)
        }
    }

    /**
     * Resets the initialization state flag for unit test isolation.
     */
    internal fun resetForTesting() {
        isInitialized = false
    }
}
