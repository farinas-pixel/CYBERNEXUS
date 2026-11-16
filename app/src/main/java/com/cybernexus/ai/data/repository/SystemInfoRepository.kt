package com.cybernexus.ai.data.repository

import android.os.Build
import com.cybernexus.ai.core.util.PlatformUtils
import com.cybernexus.ai.data.model.SystemInfo

/**
 * Repository interface for hardware and platform inspection.
 */
interface SystemInfoRepository {
    fun getSystemInfo(): SystemInfo
}

/**
 * Concrete implementation reading live hardware telemetry via android.os.Build.
 */
class SystemInfoRepositoryImpl : SystemInfoRepository {
    override fun getSystemInfo(): SystemInfo {
        val apiLevel = Build.VERSION.SDK_INT
        return SystemInfo(
            manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() },
            model = Build.MODEL,
            androidVersion = Build.VERSION.RELEASE ?: "Unknown",
            apiLevel = apiLevel,
            codeName = PlatformUtils.getAndroidCodeName(apiLevel),
            supportedAbis = Build.SUPPORTED_ABIS.joinToString(", "),
            isMinSdkCompliant = PlatformUtils.isMinSdkCompliant(apiLevel)
        )
    }
}
