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
import com.cybernexus.ai.ui.components.GlassElevation
import com.cybernexus.ai.ui.components.GlassPanel
import com.cybernexus.ai.ui.components.GlassPanelStyle
import com.cybernexus.ai.ui.components.GlassTopBar
import com.cybernexus.ai.ui.components.cyberMicroGrid
import com.cybernexus.ai.ui.theme.BaseVoid
import com.cybernexus.ai.ui.theme.CyberElectricBlue
import com.cybernexus.ai.ui.theme.CyberViolet
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.TextMutedTelemetry
import com.cybernexus.ai.ui.theme.TextPrimaryIcy

@Composable
fun ThreatConnectionScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var graphStatus by remember { mutableStateOf<String?>(null) }

    val correlationVectors = listOf(
        Triple("Vector 1: Inbound SMS Lure", "Fake delivery tracking link received via SMS", "💬 Smishing"),
        Triple("Vector 2: Deceptive Domain", "Domain hosted on disposable ASN registered 48h ago", "🔗 Malicious URL"),
        Triple("Vector 3: Dropper APK Attempt", "Redirect attempts to download an unverified package", "📱 Rogue Package")
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 16.dp, backgroundColor = BaseVoid)
    ) {
        GlassTopBar(
            title = "Threat Connection Engine",
            subtitle = "Cross-Vector Attack Graph Correlation",
            onBackClick = { navigator.popBackStack() },
            accentColor = CyberViolet,
            statusBadge = {
                CyberMiniBadge(text = "GRAPH AI", color = CyberViolet)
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
                bracketColor = CyberViolet
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(Color(0x227C3AED), CircleShape)
                            .border(1.dp, CyberViolet.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🌐", fontSize = 22.sp)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Multi-Vector Defense Graph",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimaryIcy
                        )
                        Text(
                            text = "Connect isolated indicators into unified threat intelligence",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMutedTelemetry
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    CyberMiniBadge(text = "Phase 11 Core", color = CyberViolet)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Attack Graph Topology Demonstration Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Standard
            ) {
                Text(
                    text = "Attack Vector Correlation Topology",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimaryIcy
                )
                Spacer(modifier = Modifier.height(12.dp))

                correlationVectors.forEachIndexed { index, (nodeTitle, nodeDesc, vectorType) ->
                    GlassPanel(
                        style = GlassPanelStyle.Recessed,
                        cornerRadius = 12.dp,
                        accentColor = ElectricCyan
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color(0x2200E5FF), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    color = ElectricCyan,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = nodeTitle,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = TextPrimaryIcy,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    CyberMiniBadge(text = vectorType, color = CyberElectricBlue)
                                }
                                Text(
                                    text = nodeDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMutedTelemetry
                                )
                            }
                        }
                    }

                    if (index < correlationVectors.lastIndex) {
                        Box(
                            modifier = Modifier
                                .padding(start = 28.dp)
                                .width(2.dp)
                                .height(18.dp)
                                .background(ElectricCyan.copy(alpha = 0.5f))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                GlassButton(
                    text = "Synthesize Threat Graph",
                    onClick = {
                        graphStatus = "3 correlation vectors linked into unified kill-chain topology."
                    },
                    variant = GlassButtonVariant.Primary,
                    showLaserSweep = true
                )

                graphStatus?.let { status ->
                    Spacer(modifier = Modifier.height(10.dp))
                    GlassPanel(
                        style = GlassPanelStyle.Recessed,
                        cornerRadius = 8.dp
                    ) {
                        Text(
                            text = status,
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
                        text = "Graph Engine Roadmap",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimaryIcy
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Automated cross-vector threat synthesis, graph database mapping, and correlation scoring will activate in Phase 11 (Threat Connection Engine). This screen models the defensive visual relationship nodes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMutedTelemetry
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
