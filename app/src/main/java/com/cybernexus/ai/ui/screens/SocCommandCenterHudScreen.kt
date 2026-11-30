package com.cybernexus.ai.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.R
import com.cybernexus.ai.data.model.SystemInfo
import com.cybernexus.ai.navigation.NexusNavigator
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
 * Tactical SOC Command Center HUD Screen — Phase 2 Master Wave 1 Implementation.
 * Matches Stitch authority: `soc_command_center_hud/code.html` + `screen.png`.
 * Features 3D tilting telemetry gyroscope, 6-well tactical matrix HUD,
 * orbital threat ingest canvas, real-time interception stream, and DEFCON tier selector.
 */
@Composable
fun SocCommandCenterHudScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier,
    systemInfo: SystemInfo? = null
) {
    val scrollState = rememberScrollState()

    // 3D Telemetry Gyroscope Tilt State
    var dragTiltX by remember { mutableFloatStateOf(0f) }
    var dragTiltY by remember { mutableFloatStateOf(0f) }
    val animTiltX by animateFloatAsState(
        targetValue = (-dragTiltY / 20f).coerceIn(-18f, 18f),
        animationSpec = tween(120, easing = FastOutSlowInEasing),
        label = "hud_rot_x"
    )
    val animTiltY by animateFloatAsState(
        targetValue = (dragTiltX / 20f).coerceIn(-18f, 18f),
        animationSpec = tween(120, easing = FastOutSlowInEasing),
        label = "hud_rot_y"
    )

    // Orbital radar rotation transitions
    val transition = rememberInfiniteTransition(label = "hud_orbital_transition")
    val radarAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hud_radar_spin"
    )

    // DEFCON status selector state: 1, 2, 3
    var currentDefcon by remember { mutableStateOf(1) }

    // Orbital Ingest filter selection
    var selectedOrbitalFilter by remember { mutableStateOf("ALL VECTORS") }

    val density = LocalDensity.current.density

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 24.dp, backgroundColor = BaseVoid)
    ) {
        GlassTopBar(
            title = "CYBERNEXUS SOC",
            subtitle = if (systemInfo != null) "${systemInfo.model.uppercase()} • ANDROID ${systemInfo.androidVersion} • QUANTUM SOC" else "AI Command SOC • Quantum v4.1",
            onBackClick = { navigator.popBackStack() },
            actions = {
                // DEFCON Selector Pill
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(1, 2, 3).forEach { tier ->
                        val tierColor = when (tier) {
                            1 -> CyberError
                            2 -> Color(0xFFF59E0B)
                            else -> CyberSuccess
                        }
                        GlassChip(
                            label = "D$tier",
                            selected = currentDefcon == tier,
                            onClick = { currentDefcon = tier },
                            accentColor = tierColor
                        )
                    }
                }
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
            // 1. TOP TELEMETRY MATRIX HUD (6 WELLS)
            // ==========================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragTiltX = (dragTiltX + dragAmount.x).coerceIn(-330f, 330f)
                                dragTiltY = (dragTiltY + dragAmount.y).coerceIn(-330f, 330f)
                            },
                            onDragEnd = {
                                dragTiltX = 0f
                                dragTiltY = 0f
                            },
                            onDragCancel = {
                                dragTiltX = 0f
                                dragTiltY = 0f
                            }
                        )
                    }
                    .graphicsLayer {
                        rotationX = animTiltX
                        rotationY = animTiltY
                        cameraDistance = 14f * density
                    },
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Row 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HudStatWell(
                        title = "DEFENSE MATRIX",
                        value = "DEFCON $currentDefcon",
                        subtext = "0 Breaches / 348h",
                        valueColor = if (currentDefcon == 1) CyberError else ElectricCyan,
                        accentBarColor = if (currentDefcon == 1) CyberError else ElectricCyan,
                        modifier = Modifier.weight(1f)
                    )
                    HudStatWell(
                        title = "LATTICE INTEGRITY",
                        value = "99.98%",
                        subtext = "ML-KEM Kyber-1024",
                        valueColor = ElectricCyan,
                        accentBarColor = ElectricCyan,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Row 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HudStatWell(
                        title = "QUBIT COHERENCE",
                        value = "99.42%",
                        subtext = "1,024 QUB Coherent",
                        valueColor = AiViolet,
                        accentBarColor = AiViolet,
                        modifier = Modifier.weight(1f)
                    )
                    HudStatWell(
                        title = "NEUTRALIZED 24H",
                        value = "1.48M",
                        subtext = "0.00% False Positive",
                        valueColor = CyberSuccess,
                        accentBarColor = CyberSuccess,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Row 3
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HudStatWell(
                        title = "ENCLAVE NODES",
                        value = if (systemInfo != null) "API ${systemInfo.apiLevel}" else "48 / 48",
                        subtext = if (systemInfo != null) "${systemInfo.manufacturer.uppercase()} ${systemInfo.model.uppercase()}" else "Titan-M2 HSM Hardware",
                        valueColor = PrimaryCore,
                        accentBarColor = PrimaryCore,
                        modifier = Modifier.weight(1f)
                    )
                    HudStatWell(
                        title = "RESPONSE LATENCY",
                        value = "0.042µs",
                        subtext = "eBPF Quantum Kernel",
                        valueColor = ElectricCyan,
                        accentBarColor = ElectricCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ==========================================
            // 2. ORBITAL THREAT INGEST HUD
            // ==========================================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Elevated,
                cornerRadius = 18.dp,
                hasMicroBrackets = true
            ) {
                // Header Telemetry Info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🌐", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "GLOBAL THREAT ORBITAL INGEST",
                                    color = TextPrimaryIcy,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                GlassChip(label = "REALTIME", selected = true, accentColor = CyberError, leadingDot = true)
                            }
                            Text(
                                text = "AZIMUTH 41.8° POLAR TRACKING",
                                color = TextSecondary,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp
                            )
                        }
                    }

                    GlassChip(label = "L7 VECTOR", selected = true, accentColor = ElectricCyan)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Interactive Filters Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("ALL VECTORS", "BOTNETS", "DDoS L7", "QUANTUM EXPLOIT").forEach { filter ->
                        val isSelected = selectedOrbitalFilter == filter
                        GlassChip(
                            label = filter,
                            selected = isSelected,
                            onClick = { selectedOrbitalFilter = filter },
                            accentColor = ElectricCyan
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Center Orbital Map Canvas with 3D Earth
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberNavyDeep),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.cinematic_3d_earth),
                        contentDescription = "SOC Global Orbital Map",
                        modifier = Modifier.fillMaxSize().aspectRatio(1f)
                    )

                    // Concentric Animated Orbital Rings
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)

                        drawCircle(
                            color = ElectricCyan.copy(alpha = 0.25f),
                            radius = size.width * 0.40f,
                            center = center,
                            style = Stroke(width = 1.dp.toPx())
                        )
                        drawCircle(
                            color = AiViolet.copy(alpha = 0.25f),
                            radius = size.width * 0.26f,
                            center = center,
                            style = Stroke(width = 1.dp.toPx())
                        )

                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    ElectricCyan.copy(alpha = 0.2f),
                                    Color.Transparent
                                ),
                                center = center
                            ),
                            startAngle = radarAngle,
                            sweepAngle = 60f,
                            useCenter = true,
                            topLeft = Offset(size.width * 0.1f, size.height * 0.1f),
                            size = Size(size.width * 0.8f, size.height * 0.8f)
                        )
                    }

                    // Top Left Telemetry Overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xD9050B16))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Column {
                            Text(
                                text = "ORIGIN: EURASIA SECTOR-04",
                                color = TextSecondary,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp)
                            )
                            Text(
                                text = "184.22.91.0/24 [TERA-SYN]",
                                color = CyberError,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "INTERCEPTED 100% BY SEC-SHIELD",
                                color = ElectricCyan,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp)
                            )
                        }
                    }

                    // Bottom Right Telemetry Overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xD9050B16))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "APAC HIGH-SPEED LATTICE",
                                color = TextSecondary,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp)
                            )
                            Text(
                                text = "38,102 TOKENS / SEC",
                                color = AiViolet,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "KYBER-1024 RE-KEY: COMPLETED",
                                color = PrimaryCore,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Orbital Map Bottom Metrics Strip (4 metrics)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SubsurfaceCanvas.copy(alpha = 0.7f))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "INTERCEPT VELOCITY", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp))
                        Text(text = "4.89 Tbps", color = ElectricCyan, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        Text(text = "L7 Ingress Cleaned", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp))
                    }
                    Column {
                        Text(text = "BOT-SWARMS", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp))
                        Text(text = "12 QUENCHED", color = CyberError, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        Text(text = "DarkHydra Subnets", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp))
                    }
                    Column {
                        Text(text = "ZERO-DAYS", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp))
                        Text(text = "107 CACHED", color = PrimaryCore, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        Text(text = "eBPF Analysis", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp))
                    }
                    Column {
                        Text(text = "AUTONOMOUS", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp))
                        Text(text = "AIRGAP READY", color = AiViolet, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        Text(text = "Zero Jitter", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp))
                    }
                }
            }

            // ==========================================
            // 3. REAL-TIME INTERCEPTION STREAM TABLE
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Real-Time Interception Stream",
                            color = TextPrimaryIcy,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(ElectricCyan))
                    }
                    Text(
                        text = "BUFFER: STREAMING",
                        color = TextSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp
                    )
                }

                InterceptionRowCard(
                    timestamp = "14:38:08.921",
                    severity = "SEV-1",
                    sevColor = CyberError,
                    signature = "DarkHydra Infiltration Probe",
                    subSignature = "L7 Protocol Mimicry",
                    ipRegion = "45.134.22.18 [RU/EAST]",
                    hsmTarget = "TITAN-M2-NODE-04",
                    action = "AUTONOMOUS BLACKHOLE",
                    actionColor = ElectricCyan,
                    forensicHash = "0x8F9C...A12B"
                )

                InterceptionRowCard(
                    timestamp = "14:38:07.410",
                    severity = "SEV-2",
                    sevColor = AiViolet,
                    signature = "Kyber Key Degeneracy Probe",
                    subSignature = "Side-Channel Power Trace",
                    ipRegion = "185.220.101.5 [TOR/EXIT]",
                    hsmTarget = "KEY-RING-ALPHA",
                    action = "AIRGAP ISOLATION",
                    actionColor = AiViolet,
                    forensicHash = "0x3E11...F90D"
                )

                InterceptionRowCard(
                    timestamp = "14:38:05.109",
                    severity = "SEV-3",
                    sevColor = PrimaryCore,
                    signature = "Ping-Sweep Synflood",
                    subSignature = "Perimeter Port Sweep",
                    ipRegion = "103.21.244.0/22 [AP/HK]",
                    hsmTarget = "HONEYPOT-07",
                    action = "VOLUMETRIC ABSORB",
                    actionColor = CyberSuccess,
                    forensicHash = "0x77A2...C441"
                )
            }

            // ==========================================
            // 4. SCROLLING ALERT TICKER WITH CYAN GLOW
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
                            text = "SOC TICKER: ",
                            color = ElectricCyan,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Autonomous Defense ENGAGED • Quarantine Enclave 94.8% Health • All Nodes Synced",
                            color = TextPrimaryIcy,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "LIVE",
                        color = CyberSuccess,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun HudStatWell(
    title: String,
    value: String,
    subtext: String,
    valueColor: Color,
    accentBarColor: Color,
    modifier: Modifier = Modifier
) {
    GlassPanel(
        modifier = modifier,
        style = GlassPanelStyle.Recessed,
        cornerRadius = 12.dp,
        accentColor = accentBarColor,
        contentPadding = PaddingValues(10.dp)
    ) {
        Column {
            // Accent top mini-bar
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(2.dp)
                    .background(accentBarColor)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                color = TextSecondary,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = valueColor,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtext,
                color = TextSecondary.copy(alpha = 0.75f),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp)
            )
        }
    }
}

@Composable
private fun InterceptionRowCard(
    timestamp: String,
    severity: String,
    sevColor: Color,
    signature: String,
    subSignature: String,
    ipRegion: String,
    hsmTarget: String,
    action: String,
    actionColor: Color,
    forensicHash: String
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        elevation = GlassElevation.Standard,
        cornerRadius = 12.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = timestamp,
                        color = TextSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    GlassChip(label = severity, selected = true, accentColor = sevColor)
                }
                Text(
                    text = forensicHash,
                    color = TextSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp
                )
            }

            Text(
                text = signature,
                color = TextPrimaryIcy,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = subSignature,
                color = TextSecondary,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
            )

            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                style = GlassPanelStyle.Recessed,
                cornerRadius = 6.dp,
                accentColor = actionColor,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "SOURCE IP", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp))
                        Text(text = ipRegion, color = ElectricCyan, fontFamily = FontFamily.Monospace, fontSize = 9.sp)
                    }
                    Column {
                        Text(text = "TARGET HSM", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp))
                        Text(text = hsmTarget, color = TextPrimaryIcy, fontFamily = FontFamily.Monospace, fontSize = 9.sp)
                    }
                    GlassChip(label = action, selected = true, accentColor = actionColor)
                }
            }
        }
    }
}
