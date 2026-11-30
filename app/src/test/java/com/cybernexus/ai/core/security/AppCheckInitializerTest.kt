package com.cybernexus.ai.core.security

import android.app.Application
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AppCheckInitializerTest {

    @Before
    fun setUp() {
        AppCheckInitializer.resetForTesting()
    }

    @After
    fun tearDown() {
        AppCheckInitializer.resetForTesting()
    }

    @Test
    fun test_providerName_isDefinedAndValidVariant() {
        val providerName = AppCheckInitializer.PROVIDER_NAME
        assertNotNull(providerName)
        assertTrue(
            "PROVIDER_NAME must be 'Debug' or 'PlayIntegrity', was '$providerName'",
            providerName == "Debug" || providerName == "PlayIntegrity"
        )
    }

    @Test
    fun test_initialState_isNotInitialized() {
        assertFalse(AppCheckInitializer.isInitialized)
    }

    @Test
    fun test_initialize_handlesUninitializedFirebaseGracefully() {
        val dummyApp = Application()
        // When FirebaseApp has no apps initialized, initialize() logs a warning and returns cleanly.
        AppCheckInitializer.initialize(dummyApp)
        assertFalse(AppCheckInitializer.isInitialized)
    }

    @Test
    fun test_initialize_multipleCalls_areSafeAndDoNotCrash() {
        val dummyApp = Application()
        AppCheckInitializer.initialize(dummyApp)
        AppCheckInitializer.initialize(dummyApp)
        AppCheckInitializer.initialize(dummyApp)
        assertFalse(AppCheckInitializer.isInitialized)
    }

    @Test
    fun test_resetForTesting_resetsFlag() {
        AppCheckInitializer.resetForTesting()
        assertFalse(AppCheckInitializer.isInitialized)
    }
}
