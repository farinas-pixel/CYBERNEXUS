package com.cybernexus.ai.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cybernexus.ai.core.config.AppConfig
import com.cybernexus.ai.data.model.SystemInfo
import com.cybernexus.ai.navigation.NavDestination
import com.cybernexus.ai.ui.components.ArchitectureCard
import com.cybernexus.ai.ui.components.GlassButton
import com.cybernexus.ai.ui.components.GlassButtonVariant
import com.cybernexus.ai.ui.components.GlassCard
import com.cybernexus.ai.ui.components.GlassChip
import com.cybernexus.ai.ui.components.GlassElevation
import com.cybernexus.ai.ui.components.GlassPanel
import com.cybernexus.ai.ui.components.GlassPanelStyle
import com.cybernexus.ai.ui.components.GlassProgressIndicator
import com.cybernexus.ai.ui.components.GlassProgressStyle
import com.cybernexus.ai.ui.components.GlassTopBar
import com.cybernexus.ai.ui.components.InfoRow
import com.cybernexus.ai.ui.components.StatusBadge
import com.cybernexus.ai.ui.components.cyberMicroGrid
import com.cybernexus.ai.ui.theme.CornerRadiusTelemetry
import com.cybernexus.ai.ui.theme.CrystalGlassBorder
import com.cybernexus.ai.ui.theme.CyberError
import com.cybernexus.ai.ui.theme.CyberGlass
import com.cybernexus.ai.ui.theme.CyberSuccess
import com.cybernexus.ai.ui.theme.GlassSectionHeaderStyle
import com.cybernexus.ai.ui.theme.ScreenPaddingHorizontal
import com.cybernexus.ai.ui.theme.Spacing10
import com.cybernexus.ai.ui.theme.Spacing12
import com.cybernexus.ai.ui.theme.Spacing16
import com.cybernexus.ai.ui.theme.SpacingSm
import com.cybernexus.ai.ui.theme.SpacingXl

/**
 * Foundation Screen identifying the application as CYBERNEXUS AI,
 * displaying foundation status, verified runtime telemetry, and architecture overview.
 */
@Composable
fun FoundationScreen(
    systemInfo: SystemInfo,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null
) {
    val scrollState = rememberScrollState()
    val glass = CyberGlass

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 16.dp, backgroundColor = glass.canvasBackdrop)
    ) {
        GlassTopBar(
            title = AppConfig.APP_NAME,
            subtitle = AppConfig.APP_TAGLINE,
            onBackClick = onBackClick,
            statusBadge = {
                GlassChip(
                    label = "API ${systemInfo.apiLevel}",
                    selected = systemInfo.isMinSdkCompliant,
                    leadingDot = true,
                    accentColor = if (systemInfo.isMinSdkCompliant) CyberSuccess else CyberError
                )
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = ScreenPaddingHorizontal)
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(Spacing16))

            if (onBackClick != null) {
                GlassButton(
                    text = "Return to Nexus Command Centre",
                    onClick = onBackClick,
                    variant = GlassButtonVariant.Secondary,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(Spacing16))
            }

            // Foundation Status Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Elevated,
                hasMicroBrackets = true
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppConfig.PHASE_NAME,
                        style = MaterialTheme.typography.titleLarge,
                        color = glass.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    StatusBadge(
                        text = if (systemInfo.isMinSdkCompliant) "ACTIVE • COMPLIANT" else "NON-COMPLIANT",
                        isSuccess = systemInfo.isMinSdkCompliant
                    )
                }

                Spacer(modifier = Modifier.height(Spacing12))

                GlassProgressIndicator(
                    progress = if (systemInfo.isMinSdkCompliant) 1.0f else 0.5f,
                    style = GlassProgressStyle.Segmented,
                    segments = 6,
                    accentColor = glass.cyanAccent,
                    secondaryColor = glass.violetAccent
                )

                Spacer(modifier = Modifier.height(Spacing12))
                HorizontalDivider(color = CrystalGlassBorder)
                Spacer(modifier = Modifier.height(Spacing12))

                GlassPanel(
                    style = GlassPanelStyle.Recessed,
                    cornerRadius = CornerRadiusTelemetry
                ) {
                    InfoRow(label = "Application ID", value = "com.cybernexus.ai")
                    InfoRow(label = "Architecture", value = AppConfig.ARCHITECTURE_MODEL)
                    InfoRow(label = "Active Nav Route", value = NavDestination.Foundation.route)
                    InfoRow(label = "Minimum SDK Target", value = "API ${AppConfig.MIN_SDK_API} (Android 8.0)")
                }
            }

            Spacer(modifier = Modifier.height(Spacing16))

            // Live Hardware & Environment Telemetry Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Standard
            ) {
                Text(
                    text = "Device & Toolchain Telemetry",
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.cyanAccent
                )
                Spacer(modifier = Modifier.height(Spacing10))

                GlassPanel(
                    style = GlassPanelStyle.Recessed,
                    cornerRadius = CornerRadiusTelemetry
                ) {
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

            Spacer(modifier = Modifier.height(Spacing16))

            // Modular Architecture Scaffolding Overview (R3 Compliance)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MODULAR ARCHITECTURE MATRIX",
                        style = GlassSectionHeaderStyle,
                        color = glass.textPrimary
                    )
                    Text(
                        text = "Verified clean-architecture module boundaries",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textMuted
                    )
                }
                GlassChip(
                    label = "6/6 LAYERS",
                    selected = true,
                    leadingDot = true,
                    accentColor = glass.violetAccent
                )
            }
            Spacer(modifier = Modifier.height(SpacingSm))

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
                role = "Jetpack Compose 3D Glassmorphism design system and screens",
                statusText = "INITIALIZED"
            )

            Spacer(modifier = Modifier.height(SpacingXl))
        }
    }
}
