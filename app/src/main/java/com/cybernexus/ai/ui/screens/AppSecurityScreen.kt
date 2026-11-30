package com.cybernexus.ai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.ui.components.CyberMiniBadge
import com.cybernexus.ai.ui.components.GlassButton
import com.cybernexus.ai.ui.components.GlassButtonVariant
import com.cybernexus.ai.ui.components.GlassCard
import com.cybernexus.ai.ui.components.GlassChip
import com.cybernexus.ai.ui.components.GlassElevation
import com.cybernexus.ai.ui.components.GlassPanel
import com.cybernexus.ai.ui.components.GlassPanelStyle
import com.cybernexus.ai.ui.components.GlassTopBar
import com.cybernexus.ai.ui.components.cyberMicroGrid
import com.cybernexus.ai.ui.theme.BaseVoid
import com.cybernexus.ai.ui.theme.CyberViolet
import com.cybernexus.ai.ui.theme.CyberWarning
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.TextMutedTelemetry
import com.cybernexus.ai.ui.theme.TextPrimaryIcy

@Composable
fun AppSecurityScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf("All Packages") }
    var scanNotice by remember { mutableStateOf<String?>(null) }
    val scrollState = rememberScrollState()
    val tabScrollState = rememberScrollState()

    val tabs = listOf("All Packages", "High Privilege", "Sideloaded", "Sensor Access")

    val permissionVectors = listOf(
        "Accessibility Service Misuse" to "Monitors apps attempting keystroke logging or window overlay exploits",
        "SMS & Call Log Interception" to "Audits background read permissions for SMS OTP tokens and call metadata",
        "Full Device Storage Access" to "Scrutinizes broad READ_EXTERNAL_STORAGE and media file access",
        "Device Admin & Overlay Privileges" to "Flags SYSTEM_ALERT_WINDOW usage commonly leveraged in tapjacking"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 16.dp, backgroundColor = BaseVoid)
    ) {
        GlassTopBar(
            title = "App Security Review",
            subtitle = "Package Scrutiny & Permission Hygiene",
            onBackClick = { navigator.popBackStack() },
            statusBadge = {
                CyberMiniBadge(text = "PACKAGE GUARD", color = CyberWarning)
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(20.dp)
        ) {
            // Header card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Elevated,
                hasMicroBrackets = true,
                bracketColor = CyberWarning
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(Color(0x22F59E0B), CircleShape)
                            .border(1.dp, CyberWarning.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "📱", fontSize = 22.sp)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Installed Package Auditor",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimaryIcy
                        )
                        Text(
                            text = "Detect excessive permissions, dormant apps, and untrusted APK origins",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMutedTelemetry
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    CyberMiniBadge(text = "Phase 10 Core", color = CyberWarning)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(tabScrollState),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEach { tabName ->
                    GlassChip(
                        label = tabName,
                        selected = selectedTab == tabName,
                        onClick = { selectedTab = tabName },
                        leadingDot = selectedTab == tabName,
                        accentColor = ElectricCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Permission vectors card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Standard
            ) {
                Text(
                    text = "High-Risk Vector Inspection Matrix",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimaryIcy
                )
                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    permissionVectors.forEach { (vectorTitle, vectorDesc) ->
                        GlassPanel(
                            style = GlassPanelStyle.Recessed,
                            cornerRadius = 10.dp,
                            accentColor = ElectricCyan
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(text = "⚠️", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = vectorTitle,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = ElectricCyan
                                    )
                                    Text(
                                        text = vectorDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMutedTelemetry
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                GlassButton(
                    text = "Scan Installed Applications",
                    onClick = {
                        scanNotice = "Filter [$selectedTab]: Package surface inspection queued."
                    },
                    variant = GlassButtonVariant.Primary,
                    showLaserSweep = true
                )

                scanNotice?.let { notice ->
                    Spacer(modifier = Modifier.height(10.dp))
                    GlassPanel(
                        style = GlassPanelStyle.Recessed,
                        cornerRadius = 8.dp
                    ) {
                        Text(
                            text = notice,
                            style = MaterialTheme.typography.bodySmall,
                            color = ElectricCyan
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Scope Banner
            GlassPanel(
                style = GlassPanelStyle.Recessed,
                cornerRadius = 14.dp,
                accentColor = CyberViolet
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CyberMiniBadge(text = "Phase 2 UI Foundation", color = CyberViolet)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PackageManager Analysis Scope",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimaryIcy
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Live package signature validation and dynamic permission scanning will activate in Phase 10 (App Security Review). This screen defines the user interface and category filters.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMutedTelemetry
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
