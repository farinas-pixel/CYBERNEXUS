package com.cybernexus.ai.data.ai.ondevice

import com.cybernexus.ai.domain.ai.model.ProviderStatus
import com.cybernexus.ai.domain.ai.provider.OnDeviceModelReadiness
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnDeviceCapabilityDetectorTest {

    @Test
    fun test_apiLevelBelow34_isUnsupported() {
        val detectorApi26 = OnDeviceCapabilityDetector(
            sdkIntProvider = { 26 },
            packageQuery = { PackageCheckResult.Installed(true) }
        )
        assertFalse(detectorApi26.isApiLevelSupported())
        assertEquals(AicorePackageStatus.NOT_CHECKED_API_LOW, detectorApi26.getAicorePackageStatus())
        val status26 = detectorApi26.evaluateCapability()
        assertTrue(status26 is ProviderStatus.Unsupported)
        assertTrue((status26 as ProviderStatus.Unsupported).reason.contains("API 34"))
        assertEquals(OnDeviceModelReadiness.NOT_SUPPORTED, detectorApi26.getReadinessState())

        val detectorApi33 = OnDeviceCapabilityDetector(
            sdkIntProvider = { 33 }
        )
        assertFalse(detectorApi33.isApiLevelSupported())
        val status33 = detectorApi33.evaluateCapability()
        assertTrue(status33 is ProviderStatus.Unsupported)
        assertEquals(OnDeviceModelReadiness.NOT_SUPPORTED, detectorApi33.getReadinessState())
    }

    @Test
    fun test_apiLevel34_packageNotFound_isUnsupported() {
        val detector = OnDeviceCapabilityDetector(
            sdkIntProvider = { 34 },
            packageQuery = { PackageCheckResult.NotFound }
        )
        assertTrue(detector.isApiLevelSupported())
        assertEquals(AicorePackageStatus.NOT_INSTALLED, detector.getAicorePackageStatus())
        val status = detector.evaluateCapability()
        assertTrue(status is ProviderStatus.Unsupported)
        assertTrue((status as ProviderStatus.Unsupported).reason.contains("not installed"))
        assertEquals(OnDeviceModelReadiness.NOT_SUPPORTED, detector.getReadinessState())
    }

    @Test
    fun test_apiLevel34_packageInstalled_disabled_isDisabled() {
        val detector = OnDeviceCapabilityDetector(
            sdkIntProvider = { 34 },
            packageQuery = { PackageCheckResult.Installed(isEnabled = false) }
        )
        assertTrue(detector.isApiLevelSupported())
        assertEquals(AicorePackageStatus.INSTALLED_DISABLED, detector.getAicorePackageStatus())
        val status = detector.evaluateCapability()
        assertTrue(status is ProviderStatus.Disabled)
        assertEquals(OnDeviceModelReadiness.DOWNLOADABLE, detector.getReadinessState())
    }

    @Test
    fun test_apiLevel34_packageInstalled_enabled_isAvailable() {
        val detector = OnDeviceCapabilityDetector(
            sdkIntProvider = { 34 },
            packageQuery = { PackageCheckResult.Installed(isEnabled = true) }
        )
        assertTrue(detector.isApiLevelSupported())
        assertEquals(AicorePackageStatus.INSTALLED_ENABLED, detector.getAicorePackageStatus())
        val status = detector.evaluateCapability()
        assertTrue(status is ProviderStatus.Available)
        assertTrue(status.isReady)
        assertEquals(OnDeviceModelReadiness.AVAILABLE, detector.getReadinessState())
    }

    @Test
    fun test_apiLevel34_queryError_isError() {
        val detector = OnDeviceCapabilityDetector(
            sdkIntProvider = { 35 },
            packageQuery = { PackageCheckResult.QueryError(RuntimeException("IPC timeout")) }
        )
        assertTrue(detector.isApiLevelSupported())
        assertEquals(AicorePackageStatus.QUERY_ERROR, detector.getAicorePackageStatus())
        val status = detector.evaluateCapability()
        assertTrue(status is ProviderStatus.Error)
        assertEquals(OnDeviceModelReadiness.NOT_SUPPORTED, detector.getReadinessState())
    }

    @Test
    fun test_diagnosticsMap_containsAllExpectedKeys() {
        val detector = OnDeviceCapabilityDetector(
            sdkIntProvider = { 34 },
            packageQuery = { PackageCheckResult.Installed(isEnabled = true) }
        )
        val diagnostics = detector.getDiagnostics()
        assertEquals(34, diagnostics["currentApiLevel"])
        assertEquals(34, diagnostics["minSupportedApiLevel"])
        assertEquals(true, diagnostics["isApiSupported"])
        assertEquals("com.google.android.aicore", diagnostics["aicorePackage"])
        assertEquals("INSTALLED_ENABLED", diagnostics["packageStatus"])
        assertEquals("AVAILABLE", diagnostics["modelReadiness"])
        assertEquals("Available", diagnostics["providerStatus"])
        assertEquals(true, diagnostics["isReady"])
    }
}
