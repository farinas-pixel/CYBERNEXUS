package com.cybernexus.ai

import android.app.Application
import android.util.Log
import com.cybernexus.ai.core.security.AppCheckInitializer
import com.google.firebase.FirebaseApp

/**
 * Custom [Application] class for the CYBERNEXUS AI Android application.
 *
 * Architecture & Lifecycle Responsibilities:
 * - Serves as the primary process-level entry point for the application.
 * - Idempotently initializes [FirebaseApp], guarding against duplicate initialization
 *   in multi-process or testing environments:
 *   `if (FirebaseApp.getApps(this).isEmpty()) { FirebaseApp.initializeApp(this) }`
 * - Delegates variant-separated App Check provider setup to [AppCheckInitializer].
 * - Ensures all initialization is non-blocking and main-thread friendly.
 * - Gracefully handles runtime exceptions to prevent startup crashes.
 * - Preserves all Phase 1 and Phase 2 architecture, navigation, screens, and components.
 */
class CyberNexusApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        initializeFirebase()
    }

    /**
     * Initializes FirebaseApp and Firebase App Check safely and idempotently.
     * Execution is non-blocking and safe for the main thread.
     */
    fun initializeFirebase() {
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
                Log.d(TAG, "FirebaseApp initialized successfully.")
            } else {
                Log.d(TAG, "FirebaseApp already initialized; skipping duplicate initialization.")
            }
            AppCheckInitializer.initialize(this)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Firebase or App Check safely: ${e.message}", e)
        }
    }

    companion object {
        private const val TAG = "CyberNexusApp"
    }
}
