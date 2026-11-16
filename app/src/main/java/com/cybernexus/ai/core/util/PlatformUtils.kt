package com.cybernexus.ai.core.util

import com.cybernexus.ai.core.config.AppConfig

/**
 * Platform inspection and formatting utilities.
 */
object PlatformUtils {

    fun isMinSdkCompliant(sdkInt: Int): Boolean {
        return sdkInt >= AppConfig.MIN_SDK_API
    }

    fun getAndroidCodeName(sdkInt: Int): String {
        return when (sdkInt) {
            26 -> "Android 8.0 (Oreo)"
            27 -> "Android 8.1 (Oreo MR1)"
            28 -> "Android 9 (Pie)"
            29 -> "Android 10 (Q)"
            30 -> "Android 11 (R)"
            31 -> "Android 12 (S)"
            32 -> "Android 12L (Sv2)"
            33 -> "Android 13 (Tiramisu)"
            34 -> "Android 14 (UpsideDownCake)"
            35 -> "Android 15 (VanillaIceCream)"
            36 -> "Android 16 (Baklava)"
            else -> if (sdkInt > 36) "Android Next (API $sdkInt)" else "Legacy Android (API $sdkInt)"
        }
    }
}
