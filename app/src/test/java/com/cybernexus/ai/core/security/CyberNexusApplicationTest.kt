package com.cybernexus.ai.core.security

import android.app.Application
import com.cybernexus.ai.CyberNexusApplication
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CyberNexusApplicationTest {

    @Test
    fun test_application_instantiation_succeeds() {
        val app = CyberNexusApplication()
        assertNotNull(app)
        assertTrue(Application::class.java.isAssignableFrom(app.javaClass))
    }

    @Test
    fun test_initializeFirebase_safeExecutionWithoutCrash() {
        val app = CyberNexusApplication()
        // In unit test environment, FirebaseApp is not configured with real google-services.json context.
        // initializeFirebase() must catch exceptions gracefully and never crash the process.
        app.initializeFirebase()
    }

    @Test
    fun test_initializeFirebase_isIdempotent() {
        val app = CyberNexusApplication()
        // Verify multiple successive invocations do not throw exceptions or create illegal state.
        app.initializeFirebase()
        app.initializeFirebase()
        app.initializeFirebase()
    }
}
