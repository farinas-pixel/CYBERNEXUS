package com.cybernexus.ai.data.ai.ondevice

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.cybernexus.ai.core.security.NexusLogger
import com.cybernexus.ai.domain.ai.model.ProviderStatus
import com.cybernexus.ai.domain.ai.provider.OnDeviceModelReadiness

/**
 * Result of querying a system package via PackageManager.
 */
sealed class PackageCheckResult {
    data class Installed(val isEnabled: Boolean) : PackageCheckResult()
    data object NotFound : PackageCheckResult()
    data class QueryError(val error: Throwable) : PackageCheckResult()
}

/**
 * Diagnostic status for the system Android AICore package.
 */
enum class AicorePackageStatus {
    NOT_CHECKED_API_LOW,
    INSTALLED_ENABLED,
    INSTALLED_DISABLED,
    NOT_INSTALLED,
    QUERY_ERROR
}

/**
 * Safe runtime capability detector for Android AICore / Gemini Nano.
 * Evaluates hardware and OS prerequisites to guard Android API 26-33 devices
 * and incompatible hardware from runtime crashes and classloader errors.
 */
class OnDeviceCapabilityDetector(
    private val context: Context? = null,
    private val sdkIntProvider: () -> Int = { Build.VERSION.SDK_INT },
    private val packageQuery: (packageName: String) -> PackageCheckResult = { pkg ->
        querySystemPackage(context, pkg, sdkIntProvider())
    }
) {
    companion object {
        private const val TAG = "OnDeviceDetector"
        const val MIN_AICORE_API_LEVEL = 34 // Android 14 (UpsideDownCake)
        const val AICORE_PACKAGE_NAME = "com.google.android.aicore"

        private fun querySystemPackage(
            context: Context?,
            packageName: String,
            sdkInt: Int
        ): PackageCheckResult {
            val ctx = context ?: return PackageCheckResult.NotFound
            return try {
                val pm = ctx.packageManager
                val packageInfo = if (sdkInt >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(
                        packageName,
                        PackageManager.PackageInfoFlags.of(0)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(packageName, 0)
                }
                val isEnabled = packageInfo.applicationInfo?.enabled ?: false
                PackageCheckResult.Installed(isEnabled)
            } catch (_: PackageManager.NameNotFoundException) {
                PackageCheckResult.NotFound
            } catch (e: Throwable) {
                PackageCheckResult.QueryError(e)
            }
        }
    }

    /**
     * Checks if the device running OS meets the minimum Android version for AICore (API 34+).
     */
    fun isApiLevelSupported(): Boolean = sdkIntProvider() >= MIN_AICORE_API_LEVEL

    /**
     * Inspects the AICore system package status on the device.
     */
    fun getAicorePackageStatus(): AicorePackageStatus {
        if (!isApiLevelSupported()) {
            return AicorePackageStatus.NOT_CHECKED_API_LOW
        }

        return try {
            when (val result = packageQuery(AICORE_PACKAGE_NAME)) {
                is PackageCheckResult.Installed -> {
                    if (result.isEnabled) {
                        AicorePackageStatus.INSTALLED_ENABLED
                    } else {
                        AicorePackageStatus.INSTALLED_DISABLED
                    }
                }
                is PackageCheckResult.NotFound -> AicorePackageStatus.NOT_INSTALLED
                is PackageCheckResult.QueryError -> {
                    NexusLogger.w(TAG, "Error querying AICore: ${result.error.message}")
                    AicorePackageStatus.QUERY_ERROR
                }
            }
        } catch (e: Throwable) {
            NexusLogger.w(TAG, "Exception querying AICore package: ${e.message}")
            AicorePackageStatus.QUERY_ERROR
        }
    }

    /**
     * Non-crashing capability evaluation safe on all Android versions (API 26+).
     */
    fun evaluateCapability(): ProviderStatus {
        val currentApi = sdkIntProvider()
        if (currentApi < MIN_AICORE_API_LEVEL) {
            return ProviderStatus.Unsupported(
                "Gemini Nano (AICore) requires Android 14+ (API 34). Current device API: $currentApi."
            )
        }

        return when (getAicorePackageStatus()) {
            AicorePackageStatus.INSTALLED_ENABLED -> ProviderStatus.Available
            AicorePackageStatus.INSTALLED_DISABLED -> ProviderStatus.Disabled(
                "Android AICore system package is disabled on this device."
            )
            AicorePackageStatus.NOT_INSTALLED -> ProviderStatus.Unsupported(
                "Android AICore system package ($AICORE_PACKAGE_NAME) is not installed on this hardware."
            )
            AicorePackageStatus.NOT_CHECKED_API_LOW -> ProviderStatus.Unsupported(
                "Unsupported Android version (API $currentApi < $MIN_AICORE_API_LEVEL)."
            )
            AicorePackageStatus.QUERY_ERROR -> ProviderStatus.Error(
                "Failed to query Android AICore system service."
            )
        }
    }

    /**
     * Evaluates model readiness state based on hardware and AICore status.
     */
    fun getReadinessState(): OnDeviceModelReadiness {
        return when (evaluateCapability()) {
            is ProviderStatus.Available -> OnDeviceModelReadiness.AVAILABLE
            is ProviderStatus.Disabled -> OnDeviceModelReadiness.DOWNLOADABLE
            is ProviderStatus.Unsupported -> OnDeviceModelReadiness.NOT_SUPPORTED
            is ProviderStatus.Unavailable -> OnDeviceModelReadiness.DOWNLOADING
            is ProviderStatus.NotConfigured -> OnDeviceModelReadiness.DOWNLOADABLE
            is ProviderStatus.Error -> OnDeviceModelReadiness.NOT_SUPPORTED
        }
    }

    /**
     * Diagnostic telemetry map for security logging and status reporting.
     */
    fun getDiagnostics(): Map<String, Any> {
        val currentApi = sdkIntProvider()
        val pkgStatus = getAicorePackageStatus()
        val readiness = getReadinessState()
        val capability = evaluateCapability()

        return mapOf(
            "currentApiLevel" to currentApi,
            "minSupportedApiLevel" to MIN_AICORE_API_LEVEL,
            "isApiSupported" to (currentApi >= MIN_AICORE_API_LEVEL),
            "aicorePackage" to AICORE_PACKAGE_NAME,
            "packageStatus" to pkgStatus.name,
            "modelReadiness" to readiness.name,
            "providerStatus" to capability::class.simpleName.orEmpty(),
            "isReady" to capability.isReady
        )
    }
}
