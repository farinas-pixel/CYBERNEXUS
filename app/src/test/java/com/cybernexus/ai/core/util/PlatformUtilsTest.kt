package com.cybernexus.ai.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlatformUtilsTest {

    @Test
    fun test_isMinSdkCompliant_withApi26_returnsTrue() {
        // API 26 is the required minimum SDK (Android 8.0)
        assertTrue(PlatformUtils.isMinSdkCompliant(26))
    }

    @Test
    fun test_isMinSdkCompliant_withApiHigherThan26_returnsTrue() {
        // Current targets (API 34, 35, 36) must comply
        assertTrue(PlatformUtils.isMinSdkCompliant(34))
        assertTrue(PlatformUtils.isMinSdkCompliant(35))
        assertTrue(PlatformUtils.isMinSdkCompliant(36))
    }

    @Test
    fun test_isMinSdkCompliant_withApiBelow26_returnsFalse() {
        // Legacy versions before Android 8.0 (e.g. API 25, 21, 0, negative) fail compliance
        assertFalse(PlatformUtils.isMinSdkCompliant(25))
        assertFalse(PlatformUtils.isMinSdkCompliant(21))
        assertFalse(PlatformUtils.isMinSdkCompliant(0))
        assertFalse(PlatformUtils.isMinSdkCompliant(-1))
    }

    @Test
    fun test_getAndroidCodeName_forRecognizedApiLevels_returnsCorrectName() {
        assertEquals("Android 8.0 (Oreo)", PlatformUtils.getAndroidCodeName(26))
        assertEquals("Android 14 (UpsideDownCake)", PlatformUtils.getAndroidCodeName(34))
        assertEquals("Android 15 (VanillaIceCream)", PlatformUtils.getAndroidCodeName(35))
        assertEquals("Android 16 (Baklava)", PlatformUtils.getAndroidCodeName(36))
    }

    @Test
    fun test_getAndroidCodeName_forFutureApiLevel_returnsNextFormat() {
        assertEquals("Android Next (API 37)", PlatformUtils.getAndroidCodeName(37))
        assertEquals("Android Next (API 40)", PlatformUtils.getAndroidCodeName(40))
    }

    @Test
    fun test_getAndroidCodeName_forLegacyApiLevel_returnsLegacyFormat() {
        assertEquals("Legacy Android (API 25)", PlatformUtils.getAndroidCodeName(25))
        assertEquals("Legacy Android (API 19)", PlatformUtils.getAndroidCodeName(19))
    }
}
