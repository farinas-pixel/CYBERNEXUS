package com.cybernexus.ai.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cybernexus.ai.core.config.AppConfig
import com.cybernexus.ai.data.model.SystemInfo
import com.cybernexus.ai.navigation.NavDestination
import com.cybernexus.ai.ui.components.ArchitectureCard
import com.cybernexus.ai.ui.components.InfoRow
import com.cybernexus.ai.ui.components.StatusBadge

/**
 * Temporary Foundation Screen identifying the application as CYBERNEXUS AI,
 * displaying foundation status, verified runtime telemetry, and architecture overview.
 */
@Composable
fun FoundationScreen(
    systemInfo: SystemInfo,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null
) {
    val scrollState = rememberScrollState()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            if (onBackClick != null) {
                com.cybernexus.ai.ui.components.CyberSecondaryButton(
                    text = "← Return to Nexus Command Centre",
                    onClick = onBackClick,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Application Header
            Text(
                text = AppConfig.APP_NAME,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = AppConfig.APP_TAGLINE,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Foundation Status Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppConfig.PHASE_NAME,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        StatusBadge(
                            text = if (systemInfo.isMinSdkCompliant) "ACTIVE • COMPLIANT" else "NON-COMPLIANT",
                            isSuccess = systemInfo.isMinSdkCompliant
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = DividerDefaults.color.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(12.dp))

                    InfoRow(label = "Application ID", value = "com.cybernexus.ai")
                    InfoRow(label = "Architecture", value = AppConfig.ARCHITECTURE_MODEL)
                    InfoRow(label = "Active Nav Route", value = NavDestination.Foundation.route)
                    InfoRow(label = "Minimum SDK Target", value = "API ${AppConfig.MIN_SDK_API} (Android 8.0)")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Live Hardware & Environment Telemetry Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Device & Toolchain Telemetry",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    InfoRow(label = "Device Hardware", value = "${systemInfo.manufacturer} ${systemInfo.model}")
                    InfoRow(label = "Android OS", value = systemInfo.codeName)
                    InfoRow(label = "API Level", value = "${systemInfo.apiLevel}")
                    InfoRow(label = "CPU ABI", value = systemInfo.supportedAbis)
                    InfoRow(
                        label = "API 26+ Requirement",
                        value = if (systemInfo.isMinSdkCompliant) "Satisfied (API ${systemInfo.apiLevel} >= 26)" else "Failed"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Modular Architecture Scaffolding Overview (R3 Compliance)
            Text(
                text = "Modular Architecture Matrix",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))

            ArchitectureCard(
                layerName = "Core Configuration",
                packagePath = "com.cybernexus.ai.core.config",
                role = "Central application constants, versioning, and environment flags",
                statusText = "INITIALIZED"
            )

            ArchitectureCard(
                layerName = "Platform Utilities",
                packagePath = "com.cybernexus.ai.core.util",
                role = "SDK level inspection, compatibility validation, and device utilities",
                statusText = "INITIALIZED"
            )

            ArchitectureCard(
                layerName = "Navigation Foundation",
                packagePath = "com.cybernexus.ai.navigation",
                role = "Type-safe navigation destination contracts for feature routing",
                statusText = "INITIALIZED"
            )

            ArchitectureCard(
                layerName = "Domain Layer",
                packagePath = "com.cybernexus.ai.domain.usecase",
                role = "Business logic use cases decoupling UI and data sources",
                statusText = "INITIALIZED"
            )

            ArchitectureCard(
                layerName = "Data Layer",
                packagePath = "com.cybernexus.ai.data.repository",
                role = "Live hardware and platform telemetry repository (zero fake data)",
                statusText = "INITIALIZED"
            )

            ArchitectureCard(
                layerName = "UI & Design System",
                packagePath = "com.cybernexus.ai.ui",
                role = "Jetpack Compose Material 3 theme, components, and foundation screen",
                statusText = "INITIALIZED"
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
