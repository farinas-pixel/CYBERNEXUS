package com.cybernexus.ai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.core.config.AppConfig
import com.cybernexus.ai.data.model.SystemInfo
import com.cybernexus.ai.navigation.NavDestination
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.ui.components.CyberFeatureCard
import com.cybernexus.ai.ui.components.CyberGlassCard
import com.cybernexus.ai.ui.components.CyberMiniBadge
import com.cybernexus.ai.ui.components.CyberStatusChip
import com.cybernexus.ai.ui.components.CyberTopBar
import com.cybernexus.ai.ui.theme.CyberCyan
import com.cybernexus.ai.ui.theme.CyberElectricBlue
import com.cybernexus.ai.ui.theme.CyberGradientBackground
import com.cybernexus.ai.ui.theme.CyberNavyCard
import com.cybernexus.ai.ui.theme.CyberNavyDeep
import com.cybernexus.ai.ui.theme.CyberSuccess
import com.cybernexus.ai.ui.theme.CyberViolet
import com.cybernexus.ai.ui.theme.CyberWarning
import com.cybernexus.ai.ui.theme.GlassBorder
import com.cybernexus.ai.ui.theme.TextPrimary
import com.cybernexus.ai.ui.theme.TextSecondary

@Composable
fun DashboardScreen(
    navigator: NexusNavigator,
    systemInfo: SystemInfo,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CyberGradientBackground)
    ) {
        CyberTopBar(
            title = "Nexus Command Centre",
            subtitle = AppConfig.APP_TAGLINE,
            actionIcon = {
                // Diagnostics shortcut
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(CyberNavyCard)
                        .border(1.dp, GlassBorder, CircleShape)
                        .clickable { navigator.navigate(NavDestination.Foundation) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "⚙️", fontSize = 16.sp)
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            // Welcome & Master Shield Header
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(Color(0x2200E5FF), CircleShape)
                            .border(1.5.dp, CyberCyan.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🛡️", fontSize = 28.sp)
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Command Workspace",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = CyberCyan,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Operator Nexus Active",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                    }

                    CyberStatusChip(text = "Online", isOperational = true)
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Hardware telemetry bar (Authentic Phase 1 Data)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CyberNavyDeep)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Device Hardware",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "${systemInfo.manufacturer.uppercase()} ${systemInfo.model}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Platform SDK",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "API ${systemInfo.apiLevel} (${systemInfo.androidVersion})",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = CyberCyan
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Section: Intelligence & Analysis Modules
            Text(
                text = "Intelligence & Threat Defense",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                ),
                modifier = Modifier.padding(bottom = 6.dp)
            )

            CyberFeatureCard(
                title = "Link Intelligence",
                description = "Deep heuristic URL analysis, redirect-chain inspection & domain verification",
                badgeText = "Phase 4",
                badgeColor = CyberCyan,
                iconIndicator = "🔗",
                onClick = { navigator.navigate(NavDestination.LinkIntelligence) }
            )

            CyberFeatureCard(
                title = "Message Intelligence",
                description = "SMS & chat threat analysis detecting smishing, OTP phishing & urgency lures",
                badgeText = "Phase 5",
                badgeColor = CyberElectricBlue,
                iconIndicator = "💬",
                onClick = { navigator.navigate(NavDestination.MessageIntelligence) }
            )

            CyberFeatureCard(
                title = "QR Shield",
                description = "Visual quishing inspection, malicious payload sanitization & URL preview",
                badgeText = "Phase 6",
                badgeColor = CyberViolet,
                iconIndicator = "📷",
                onClick = { navigator.navigate(NavDestination.QrShield) }
            )

            CyberFeatureCard(
                title = "Opportunity X-Ray",
                description = "Autonomous audit of recruitment, investment and prize offers for fraud signatures",
                badgeText = "Phase 7",
                badgeColor = CyberWarning,
                iconIndicator = "🔍",
                onClick = { navigator.navigate(NavDestination.OpportunityXRay) }
            )

            CyberFeatureCard(
                title = "Nexus AI Assistant",
                description = "Conversational cyber-defense advisor powered by defensive intelligence",
                badgeText = "Phase 8",
                badgeColor = CyberCyan,
                iconIndicator = "🤖",
                onClick = { navigator.navigate(NavDestination.NexusAssistant) }
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Section: Device Security & Telemetry
            Text(
                text = "Device Security & Platform Audits",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                ),
                modifier = Modifier.padding(bottom = 6.dp)
            )

            CyberFeatureCard(
                title = "Privacy Guardian",
                description = "Clipboard surveillance detection, sensor auditing & tracker blocking",
                badgeText = "Phase 9",
                badgeColor = CyberSuccess,
                iconIndicator = "🛡️",
                onClick = { navigator.navigate(NavDestination.PrivacyGuardian) }
            )

            CyberFeatureCard(
                title = "App Security Review",
                description = "Package scrutiny, dangerous permission tracking & sideloaded APK auditing",
                badgeText = "Phase 10",
                badgeColor = CyberWarning,
                iconIndicator = "📱",
                onClick = { navigator.navigate(NavDestination.AppSecurity) }
            )

            CyberFeatureCard(
                title = "Threat Connection Engine",
                description = "Multi-vector correlation linking related attacks across links, apps and SMS",
                badgeText = "Phase 11",
                badgeColor = CyberViolet,
                iconIndicator = "🌐",
                onClick = { navigator.navigate(NavDestination.ThreatConnection) }
            )

            CyberFeatureCard(
                title = "Activity & Security Alerts",
                description = "Encrypted local security log, event notifications & audit timeline",
                badgeText = "Phase 12",
                badgeColor = CyberCyan,
                iconIndicator = "📋",
                onClick = { navigator.navigate(NavDestination.ActivityHistory) }
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Bottom Diagnostics Navigation Card
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { navigator.navigate(NavDestination.Foundation) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Phase 1 Diagnostics & Specifications",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Inspect original clean architecture layers, unit test targets, and hardware baseline.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    CyberMiniBadge(text = "Engineering", color = CyberCyan)
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
