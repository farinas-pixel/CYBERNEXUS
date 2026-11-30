package com.cybernexus.ai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.domain.privacy.model.PrivacySettings
import com.cybernexus.ai.domain.privacy.repository.PrivacyGuardianRepository
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.ui.components.CyberGlassCard
import com.cybernexus.ai.ui.components.CyberMiniBadge
import com.cybernexus.ai.ui.components.CyberPrimaryButton
import com.cybernexus.ai.ui.components.CyberStatusChip
import com.cybernexus.ai.ui.components.CyberTopBar
import com.cybernexus.ai.ui.theme.CyberCyan
import com.cybernexus.ai.ui.theme.CyberGradientBackground
import com.cybernexus.ai.ui.theme.CyberNavyCard
import com.cybernexus.ai.ui.theme.CyberSuccess
import com.cybernexus.ai.ui.theme.CyberViolet
import com.cybernexus.ai.ui.theme.GlassBorder
import com.cybernexus.ai.ui.theme.TextPrimary
import com.cybernexus.ai.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun PrivacyGuardianScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier,
    repository: PrivacyGuardianRepository? = null
) {
    val coroutineScope = rememberCoroutineScope()
    val repoSettings by repository?.settingsFlow?.collectAsState(initial = repository.getSettings())
        ?: remember { mutableStateOf(PrivacySettings()) }

    var localClipboardGuard by remember { mutableStateOf(true) }
    var localTrackerBlocking by remember { mutableStateOf(true) }
    var localLocationObfuscation by remember { mutableStateOf(false) }
    var localSensorAccessNotice by remember { mutableStateOf(true) }

    val clipboardGuard = if (repository != null) repoSettings.clipboardGuard else localClipboardGuard
    val trackerBlocking = if (repository != null) repoSettings.trackerBlocking else localTrackerBlocking
    val locationObfuscation = if (repository != null) repoSettings.locationObfuscation else localLocationObfuscation
    val sensorAccessNotice = if (repository != null) repoSettings.sensorAccessNotice else localSensorAccessNotice

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CyberGradientBackground)
    ) {
        CyberTopBar(
            title = "Privacy Guardian",
            subtitle = "Tracker Defense & Telemetry Leak Auditing",
            onBackClick = { navigator.popBackStack() }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(20.dp)
        ) {
            // Header card
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(Color(0x2210B981), CircleShape)
                            .border(1.dp, CyberSuccess.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🛡️", fontSize = 22.sp)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Privacy Shield Vector",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Halt silent telemetry harvesting and background tracker pinging",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    CyberMiniBadge(text = "Phase 9 Core", color = CyberSuccess)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Defensive Toggles
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Defensive Privacy Controls",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                PrivacyFeatureRow(
                    title = "Clipboard Snooping Guard",
                    description = "Alerts when background apps read sensitive copied passkeys or tokens",
                    enabled = clipboardGuard,
                    onClick = {
                        if (repository != null) coroutineScope.launch { repository.updateClipboardGuard(!clipboardGuard) }
                        else localClipboardGuard = !localClipboardGuard
                    }
                )

                PrivacyFeatureRow(
                    title = "Third-Party Ad Tracker Blocker",
                    description = "Disables device advertising ID broadcast and tracker SDK beacons",
                    enabled = trackerBlocking,
                    onClick = {
                        if (repository != null) coroutineScope.launch { repository.updateTrackerBlocking(!trackerBlocking) }
                        else localTrackerBlocking = !localTrackerBlocking
                    }
                )

                PrivacyFeatureRow(
                    title = "Coarse Location Masking",
                    description = "Reduces geolocation precision for non-navigation background tasks",
                    enabled = locationObfuscation,
                    onClick = {
                        if (repository != null) coroutineScope.launch { repository.updateLocationObfuscation(!locationObfuscation) }
                        else localLocationObfuscation = !localLocationObfuscation
                    }
                )

                PrivacyFeatureRow(
                    title = "Hardware Sensor Access Notifications",
                    description = "Instant notification whenever microphone, camera, or sensors activate",
                    enabled = sensorAccessNotice,
                    onClick = {
                        if (repository != null) coroutineScope.launch { repository.updateSensorAccessNotice(!sensorAccessNotice) }
                        else localSensorAccessNotice = !localSensorAccessNotice
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                CyberPrimaryButton(
                    text = "Audit Device Privacy Surface",
                    onClick = { /* Phase 9 Audit Hook */ }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Scope Banner
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = CyberNavyCard.copy(alpha = 0.5f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CyberMiniBadge(text = "Phase 2 UI Foundation", color = CyberViolet)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sensor Security Roadmap",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Live AppOps monitoring, Android permission usage listeners, and local DNS sinkholing will implement in Phase 9 (Privacy Guardian). This screen establishes the protective configuration UI.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun PrivacyFeatureRow(
    title: String,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(shape)
            .background(CyberNavyCard)
            .border(1.dp, GlassBorder, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            CyberStatusChip(
                text = if (enabled) "ARMED" else "STANDBY",
                isOperational = enabled,
                activeColor = CyberSuccess
            )
        }
    }
}
