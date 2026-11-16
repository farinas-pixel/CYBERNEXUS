package com.cybernexus.ai.data.model

/**
 * Model representing verified hardware and platform runtime telemetry.
 * Strictly avoids fake data or mock results.
 */
data class SystemInfo(
    val manufacturer: String,
    val model: String,
    val androidVersion: String,
    val apiLevel: Int,
    val codeName: String,
    val supportedAbis: String,
    val isMinSdkCompliant: Boolean
)
