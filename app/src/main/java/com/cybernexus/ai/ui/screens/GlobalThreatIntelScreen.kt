package com.cybernexus.ai.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.R
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.ui.components.GlassButton
import com.cybernexus.ai.ui.components.GlassButtonVariant
import com.cybernexus.ai.ui.components.GlassCard
import com.cybernexus.ai.ui.components.GlassChip
import com.cybernexus.ai.ui.components.GlassElevation
import com.cybernexus.ai.ui.components.GlassPanel
import com.cybernexus.ai.ui.components.GlassPanelStyle
import com.cybernexus.ai.ui.components.GlassTopBar
import com.cybernexus.ai.ui.components.cyberMicroGrid
import com.cybernexus.ai.ui.theme.AiViolet
import com.cybernexus.ai.ui.theme.BaseVoid
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CyberCyan
import com.cybernexus.ai.ui.theme.CyberError
import com.cybernexus.ai.ui.theme.CyberNavyCard
import com.cybernexus.ai.ui.theme.CyberNavyDeep
import com.cybernexus.ai.ui.theme.CyberSuccess
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.GlassBorder
import com.cybernexus.ai.ui.theme.PrimaryCore
import com.cybernexus.ai.ui.theme.SubsurfaceCanvas
import com.cybernexus.ai.ui.theme.TextPrimary
import com.cybernexus.ai.ui.theme.TextPrimaryIcy
import com.cybernexus.ai.ui.theme.TextSecondary

/**
 * Tactical Global Threat Intel Screen — Phase 2 Master Wave 1 Implementation.
 * Matches Stitch authority: `global_threat_intel/code.html` + `screen.png`.
 * Features interactive 3D threat globe canvas with live telemetry,
 * incident vector filtering, Sev-1..Sev-3 tactical threat feed, and real-time ticker stream.
 */
@Composable
fun GlobalThreatIntelScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val filterScrollState = rememberScrollState()

    // Rotating globe and radar sweep animation
    val infiniteTransition = rememberInfiniteTransition(label = "globe_radar_transition")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "globe_radar_sweep"
    )
    val syncRotateAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sync_rotate"
    )

    // Interactive Node HUD state
    var selectedNodeName by remember { mutableStateOf("RADAR TELEMETRY STREAM") }
    var selectedNodeStatus by remember { mutableStateOf("Tap map nodes to focus quantum radar sweep") }

    // Vector Filter category state: "all", "nation", "botnets", "ransomware", "quantum"
    var activeFilter by remember { mutableStateOf("all") }

    // Countermeasure deployed states
    var deployedThreats by remember { mutableStateOf(setOf<String>()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 24.dp, backgroundColor = BaseVoid)
    ) {
        GlassTopBar(
            title = "Global Threat Intel",
            subtitle = "Planetary Threat Vector Map",
            onBackClick = { navigator.popBackStack() },
            actions = {
                GlassChip(
                    label = "DEFCON 1",
                    selected = true,
                    accentColor = ElectricCyan,
                    leadingDot = true
                )
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ==========================================
            // 1. INTERACTIVE HOLOGRAPHIC RADAR HERO DISPLAY
            // ==========================================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Elevated,
                cornerRadius = 20.dp,
                hasMicroBrackets = true
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CyberNavyDeep),
                    contentAlignment = Alignment.Center
                ) {
                    // Globe 3D Background Render
                    Image(
                        painter = painterResource(id = R.drawable.cinematic_3d_earth),
                        contentDescription = "Holographic 3D Global Earth",
                        modifier = Modifier
                            .fillMaxSize()
                            .aspectRatio(1f)
                    )

                    // Concentric Radar Overlay & Sweep Canvas
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)

                        // Rings
                        drawCircle(
                            color = ElectricCyan.copy(alpha = 0.2f),
                            radius = size.width * 0.42f,
                            center = center,
                            style = Stroke(width = 1.dp.toPx())
                        )
                        drawCircle(
                            color = ElectricCyan.copy(alpha = 0.28f),
                            radius = size.width * 0.28f,
                            center = center,
                            style = Stroke(width = 1.dp.toPx())
                        )
                        drawCircle(
                            color = ElectricCyan.copy(alpha = 0.35f),
                            radius = size.width * 0.16f,
                            center = center,
                            style = Stroke(width = 1.dp.toPx())
                        )

                        // Conic Radar Sweep
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    ElectricCyan.copy(alpha = 0.22f),
                                    Color.Transparent
                                ),
                                center = center
                            ),
                            startAngle = sweepAngle,
                            sweepAngle = 60f,
                            useCenter = true,
                            topLeft = Offset(size.width * 0.08f, size.height * 0.08f),
                            size = Size(size.width * 0.84f, size.height * 0.84f)
                        )
                    }

                    // Top-Left Telemetry Coordinates Overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xCC050B16))
                            .border(0.75.dp, GlassBorder, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(ElectricCyan))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "SAT-RADAR // ORBIT-09",
                                    color = ElectricCyan,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Text(
                                text = "LAT 35.6762° N // LON 139.6503° E",
                                color = TextSecondary,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.5.sp
                            )
                        }
                    }

                    // Top-Right Synchronized Status Pill
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xCC050B16))
                            .border(0.75.dp, GlassBorder, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🛰️", fontSize = 10.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "SYNCHRONIZED",
                                color = ElectricCyan,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    // Interactive Node Points Overlay
                    // Tokyo Node (Top-Right of center)
                    MapNodeButton(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(start = 120.dp, bottom = 40.dp),
                        nodeColor = ElectricCyan,
                        label = "TOKYO [LIVE]",
                        onClick = {
                            selectedNodeName = "TOKYO GRID ALPHA // 99.98% CLEAN"
                            selectedNodeStatus = "SECURE // LOW PING (14ms) // HONEYPOT-07 READY"
                        }
                    )

                    // Frankfurt Node (Center-Top)
                    MapNodeButton(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(end = 20.dp, bottom = 70.dp),
                        nodeColor = PrimaryCore,
                        label = "FRANKFURT",
                        onClick = {
                            selectedNodeName = "FRANKFURT HUB-01 // SHIELD LEVEL 4"
                            selectedNodeStatus = "ACTIVE REPEL // SEV-1 BRUTE FORCE DEFENDED"
                        }
                    )

                    // Silicon Valley Node (Left-Center)
                    MapNodeButton(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(end = 130.dp, top = 20.dp),
                        nodeColor = AiViolet,
                        label = "SILICON VALLEY",
                        onClick = {
                            selectedNodeName = "SV QUANTUM GATEWAY // ZERO LATENCY"
                            selectedNodeStatus = "INTERCEPTING // POST-QUANTUM LATTICE ACTIVE"
                        }
                    )

                    // London Node (Top-Left of Center)
                    MapNodeButton(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(end = 60.dp, bottom = 85.dp),
                        nodeColor = CyberCyan,
                        label = "LONDON [LIVE]",
                        onClick = {
                            selectedNodeName = "LONDON SECURE RELAY // DEFCON 1"
                            selectedNodeStatus = "DEFCON 1 READY // CLEAR // ZERO PACKET LOSS"
                        }
                    )

                    // Floating Node Telemetry Toast / HUD at bottom of globe
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xD90A1528))
                            .border(1.dp, BorderHighlight, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedNodeName,
                                    color = ElectricCyan,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                )
                                Text(
                                    text = selectedNodeStatus,
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                    maxLines = 1
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(SubsurfaceCanvas)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "LIVE FEED",
                                    color = TextPrimaryIcy,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Active Incursions Strip
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SubsurfaceCanvas.copy(alpha = 0.7f))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(ElectricCyan))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ACTIVE INCURSION INTERCEPTIONS",
                                color = TextSecondary,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Text(
                            text = "2 RESOLVED NOW",
                            color = ElectricCyan,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    IncursionItemRow(
                        title = "DDoS Swarm: Pacific Rim",
                        badgeText = "INTERCEPTED 100%",
                        badgeColor = ElectricCyan,
                        icon = "🌪️"
                    )

                    IncursionItemRow(
                        title = "Zero-Day Polymorphic Strain",
                        badgeText = "QUARANTINED",
                        badgeColor = AiViolet,
                        icon = "🛡️"
                    )
                }
            }

            // ==========================================
            // 2. GLOBAL THREAT INDEX CARD
            // ==========================================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Elevated,
                cornerRadius = 16.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "THREAT INDEX TELEMETRY",
                                color = ElectricCyan,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "• GLOBAL AVG",
                                color = TextSecondary,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "DEFCON 1 // LOW",
                            color = TextPrimaryIcy,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Global cyber attack matrix quiescent. Quantum heuristic firewall baseline nominal across all 12 zones.",
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Circular Ring Meter Canvas (12/100)
                    Box(
                        modifier = Modifier.size(76.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 6.dp.toPx()
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val radius = (size.width - strokeWidth) / 2f

                            // Track
                            drawCircle(
                                color = CyberNavyDeep,
                                radius = radius,
                                center = center,
                                style = Stroke(width = strokeWidth)
                            )

                            // Value arc: 12% = 0.12 * 360 = 43.2 deg
                            drawArc(
                                color = ElectricCyan,
                                startAngle = -90f,
                                sweepAngle = 43.2f,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "12",
                                color = ElectricCyan,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "/100",
                                color = TextSecondary,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp)
                            )
                        }
                    }
                }
            }

            // ==========================================
            // 3. INTERACTIVE VECTOR FILTER PILLS
            // ==========================================
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FILTER INCIDENT VECTORS",
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    )
                    Text(
                        text = "5 ACTIVE FILTERS",
                        color = ElectricCyan,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(filterScrollState),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChipButton(
                        text = "All Vectors",
                        icon = "🌊",
                        isSelected = activeFilter == "all",
                        onClick = { activeFilter = "all" }
                    )
                    FilterChipButton(
                        text = "Nation-State",
                        icon = "🚩",
                        isSelected = activeFilter == "nation",
                        onClick = { activeFilter = "nation" }
                    )
                    FilterChipButton(
                        text = "Botnets",
                        icon = "🕸️",
                        isSelected = activeFilter == "botnets",
                        onClick = { activeFilter = "botnets" }
                    )
                    FilterChipButton(
                        text = "Ransomware",
                        icon = "🔒",
                        isSelected = activeFilter == "ransomware",
                        onClick = { activeFilter = "ransomware" }
                    )
                    FilterChipButton(
                        text = "Quantum Crypto",
                        icon = "⚛️",
                        isSelected = activeFilter == "quantum",
                        onClick = { activeFilter = "quantum" }
                    )
                }
            }

            // ==========================================
            // 4. TACTICAL THREAT FEED CARDS
            // ==========================================
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Tactical Threat Feed",
                            color = TextPrimaryIcy,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        GlassChip(label = "3", selected = true, accentColor = ElectricCyan)
                    }

                    Text(
                        text = "⚡ Auto-Mitigate All",
                        color = ElectricCyan,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp
                        ),
                        modifier = Modifier.clickable {
                            deployedThreats = setOf("DarkHydra", "QuantumProbe", "GhostLotus")
                        }
                    )
                }

                // Threat 1: Critical Ransomware
                if (activeFilter == "all" || activeFilter == "ransomware") {
                    TacticalThreatCard(
                        severity = "SEV 1 // HIGH",
                        sevColor = CyberError,
                        tid = "TID: 884-APTX",
                        title = "DarkHydra Infiltration Protocol",
                        description = "Attempted brute TLS injection against Frankfurt core financial exchange database mirror.",
                        col1Label = "ORIGIN",
                        col1Val = "194.26.29.112",
                        col2Label = "NODE TARGET",
                        col2Val = "EU-CENTRAL-1",
                        col3Label = "LATENCY",
                        col3Val = "1.2ms",
                        actionLabel = if (deployedThreats.contains("DarkHydra")) "COUNTERMEASURE ACTIVE" else "Deploy Counter-Payload",
                        isDeployed = deployedThreats.contains("DarkHydra"),
                        onActionClick = {
                            deployedThreats = deployedThreats + "DarkHydra"
                        }
                    )
                }

                // Threat 2: Quantum Cryptanalysis Probe
                if (activeFilter == "all" || activeFilter == "quantum") {
                    TacticalThreatCard(
                        severity = "SEV 2 // MEDIUM",
                        sevColor = AiViolet,
                        tid = "TID: 902-QBRK",
                        title = "Quantum Lattice Probe (Shor Sim)",
                        description = "Entanglement verification anomalies reported in transatlantic sub-sea transit cable 4.",
                        col1Label = "METHOD",
                        col1Val = "Kyber-1024",
                        col2Label = "ISOLATION",
                        col2Val = "AIR-GAPPED",
                        col3Label = "CONFIDENCE",
                        col3Val = "99.4%",
                        actionLabel = if (deployedThreats.contains("QuantumProbe")) "KEYS ROTATED" else "Re-Seed Keys",
                        isDeployed = deployedThreats.contains("QuantumProbe"),
                        onActionClick = {
                            deployedThreats = deployedThreats + "QuantumProbe"
                        }
                    )
                }

                // Threat 3: Nation-State Reconnaissance
                if (activeFilter == "all" || activeFilter == "nation") {
                    TacticalThreatCard(
                        severity = "SEV 3 // LOW",
                        sevColor = ElectricCyan,
                        tid = "TID: 611-ACTR",
                        title = "GhostLotus DNS Syn-Flood Recon",
                        description = "Distributed ping sweep against Tokyo perimeter gateways; completely absorbed by Honeypot-7.",
                        col1Label = "DECOY",
                        col1Val = "HONEYPOT-07",
                        col2Label = "CAPTURE RATE",
                        col2Val = "100% (4.2GB)",
                        col3Label = "STATUS",
                        col3Val = "BLACKHOLED",
                        actionLabel = if (deployedThreats.contains("GhostLotus")) "SUBNET BLACKHOLED" else "Blackhole Subnet",
                        isDeployed = deployedThreats.contains("GhostLotus"),
                        onActionClick = {
                            deployedThreats = deployedThreats + "GhostLotus"
                        }
                    )
                }
            }

            // ==========================================
            // 5. REAL-TIME THREAT STREAM TELEMETRY TICKER
            // ==========================================
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                style = GlassPanelStyle.Recessed,
                cornerRadius = 10.dp,
                accentColor = ElectricCyan,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(ElectricCyan))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "INTEL TICKER: ",
                            color = TextSecondary,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Syncing 42,910 autonomous defensive agents across 91 cloud zones...",
                            color = TextPrimaryIcy,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "100% OK",
                        color = ElectricCyan,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MapNodeButton(
    modifier: Modifier = Modifier,
    nodeColor: Color,
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(nodeColor)
                    .border(2.dp, Color.White.copy(alpha = 0.5f), CircleShape)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xD90A1528))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = label,
                    color = nodeColor,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
private fun IncursionItemRow(
    title: String,
    badgeText: String,
    badgeColor: Color,
    icon: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0x66080E19))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = icon, fontSize = 12.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                color = TextPrimaryIcy,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(badgeColor.copy(alpha = 0.15f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = badgeText,
                color = badgeColor,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp
                )
            )
        }
    }
}

@Composable
private fun FilterChipButton(
    text: String,
    icon: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    GlassChip(
        label = "$icon $text",
        selected = isSelected,
        onClick = onClick,
        accentColor = ElectricCyan
    )
}

@Composable
private fun TacticalThreatCard(
    severity: String,
    sevColor: Color,
    tid: String,
    title: String,
    description: String,
    col1Label: String,
    col1Val: String,
    col2Label: String,
    col2Val: String,
    col3Label: String,
    col3Val: String,
    actionLabel: String,
    isDeployed: Boolean,
    onActionClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        elevation = GlassElevation.Standard,
        cornerRadius = 14.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassChip(label = severity, selected = true, accentColor = sevColor)
                Text(
                    text = tid,
                    color = TextSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp
                )
            }

            Text(
                text = title,
                color = TextPrimaryIcy,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )

            Text(
                text = description,
                color = TextSecondary,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
            )

            // 3-Column Telemetry Well
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                style = GlassPanelStyle.Recessed,
                cornerRadius = 8.dp,
                accentColor = ElectricCyan,
                contentPadding = PaddingValues(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = col1Label, color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp))
                        Text(text = col1Val, color = TextPrimaryIcy, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                    }
                    Column {
                        Text(text = col2Label, color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp))
                        Text(text = col2Val, color = ElectricCyan, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                    }
                    Column {
                        Text(text = col3Label, color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp))
                        Text(text = col3Val, color = TextPrimaryIcy, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                    }
                }
            }

            // Action Button
            GlassButton(
                text = if (isDeployed) "✓ $actionLabel" else "⚡ $actionLabel",
                onClick = onActionClick,
                modifier = Modifier.fillMaxWidth(),
                variant = if (isDeployed) GlassButtonVariant.Secondary else GlassButtonVariant.Primary,
                accentColor = if (isDeployed) CyberSuccess else ElectricCyan
            )
        }
    }
}
