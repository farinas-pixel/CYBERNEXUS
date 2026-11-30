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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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
import com.cybernexus.ai.ui.components.cyberMicroBrackets
import com.cybernexus.ai.ui.components.cyberMicroGrid
import com.cybernexus.ai.ui.components.cyberSpecularHighlight
import com.cybernexus.ai.ui.theme.AiViolet
import com.cybernexus.ai.ui.theme.BaseVoid
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CrystalGlassBackground
import com.cybernexus.ai.ui.theme.CyberCyan
import com.cybernexus.ai.ui.theme.CyberError
import com.cybernexus.ai.ui.theme.CyberSuccess
import com.cybernexus.ai.ui.theme.CyberWarning
import com.cybernexus.ai.ui.theme.DualLayerBorderBrush
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.PrimaryCore
import com.cybernexus.ai.ui.theme.SubsurfaceCanvas
import com.cybernexus.ai.ui.theme.TextMutedTelemetry
import com.cybernexus.ai.ui.theme.TextPrimaryIcy

/**
 * Quantum Scan Threat Quarantine Screen — Stitch Parity ('quantum_scan_threat_quarantine')
 * Features an interactive 3D rotating containment chamber with radar sweep concentric rings,
 * 3D Crystal Shield visual, 4-phase lattice scan progress tracker, buffer/anomaly telemetry,
 * and quarantine action triggers (Purge vs Neutralize vs Release).
 */
@Composable
fun QuantumScanQuarantineScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier
) {
    var quarantineActionTaken by remember { mutableStateOf<String?>(null) }
    var areClampsLocked by remember { mutableStateOf(true) }

    val infiniteTransition = rememberInfiniteTransition(label = "scan_radar")
    val radarRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_rot"
    )

    val clampPulse by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "clamp_pulse"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 24.dp, backgroundColor = BaseVoid)
    ) {
        GlassTopBar(
            title = "Threat Quarantine",
            subtitle = if (quarantineActionTaken != null) "ACTION: $quarantineActionTaken" else "QUANTUM SCAN // 2 ISOLATED",
            onBackClick = { navigator.popBackStack() }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ==========================================
            // 1. SCAN STATUS & RADAR CONTAINMENT CHAMBER HERO
            // ==========================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(330.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(SubsurfaceCanvas)
                    .cyberSpecularHighlight(cornerRadius = 22.dp)
                    .border(1.dp, DualLayerBorderBrush, RoundedCornerShape(22.dp))
                    .cyberMicroBrackets(bracketColor = ElectricCyan)
            ) {
                // Radar Sweep Canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val maxR = 100.dp.toPx()

                    // Concentric scanner rings
                    drawCircle(color = ElectricCyan.copy(alpha = 0.15f), radius = maxR, center = Offset(cx, cy), style = Stroke(width = 1.dp.toPx()))
                    drawCircle(color = PrimaryCore.copy(alpha = 0.25f), radius = maxR * 0.75f, center = Offset(cx, cy), style = Stroke(width = 1.dp.toPx()))
                    drawCircle(color = AiViolet.copy(alpha = 0.35f), radius = maxR * 0.5f, center = Offset(cx, cy), style = Stroke(width = 1.5.dp.toPx()))

                    // Radar sweep cone line
                    val angleRad = Math.toRadians(radarRotation.toDouble())
                    val endX = cx + (Math.cos(angleRad) * maxR).toFloat()
                    val endY = cy + (Math.sin(angleRad) * maxR).toFloat()
                    drawLine(
                        color = ElectricCyan,
                        start = Offset(cx, cy),
                        end = Offset(endX, endY),
                        strokeWidth = 2.dp.toPx()
                    )
                }

                // Centered 3D Shield in Containment Chamber
                Image(
                    painter = painterResource(id = R.drawable.cinematic_3d_shield),
                    contentDescription = "Crystalline 3D Shield in Quarantine Chamber",
                    modifier = Modifier
                        .size(160.dp)
                        .align(Alignment.Center)
                        .graphicsLayer {
                            scaleX = clampPulse
                            scaleY = clampPulse
                        }
                )

                // Top Status Header Pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(BaseVoid.copy(alpha = 0.8f))
                            .border(1.dp, ElectricCyan.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(ElectricCyan)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "HUD REAL-TIME RADAR",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = ElectricCyan,
                            letterSpacing = 1.sp
                        )
                    }

                    Text(
                        text = "Q-CYC: 0x884F",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TextMutedTelemetry
                    )
                }

                // Percentage Readout Bottom Overlay
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, BaseVoid.copy(alpha = 0.94f))
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "99.4",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = ElectricCyan
                        )
                        Text(
                            text = "%",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = ElectricCyan
                        )
                    }
                    Text(
                        text = "QUANTUM DEEP SCAN ACTIVE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = TextPrimaryIcy,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Scanning 8,192 Lattice Nodes • 42ms ETA",
                        fontSize = 10.sp,
                        color = TextMutedTelemetry
                    )
                }
            }

            // Mini Telemetry Badges Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuarantinePill("BUFFER", "PURGED", CyberSuccess, Modifier.weight(1f))
                QuarantinePill("ENTROPY", "99.8%", PrimaryCore, Modifier.weight(1f))
                QuarantinePill("ANOMALIES", "2 ISOLATED", CyberError, Modifier.weight(1f))
            }

            // ==========================================
            // 2. ACTIVE SCAN PHASE INDICATOR (4 PHASES)
            // ==========================================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Elevated
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LATTICE SCAN PHASES",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = TextPrimaryIcy,
                        letterSpacing = 1.sp
                    )
                    GlassChip(
                        label = "PHASE 03/04",
                        selected = true,
                        accentColor = ElectricCyan
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ScanPhaseRow("Phase 1: Kernel Anomaly Check", "HASH: SHA3-512 VERIFIED", "COMPLETED", CyberSuccess)
                    ScanPhaseRow("Phase 2: Cryptographic Lattice Verification", "POST-QUANTUM RESISTANT", "COMPLETED", CyberSuccess)
                    ScanPhaseRow("Phase 3: Deep Neural Heuristics", "INSPECTING RUNTIME PAYLOADS", "78% LIVE", ElectricCyan)
                    ScanPhaseRow("Phase 4: Enclave Seal & Attestation", "HARDWARE ATTRIBUTION", "PENDING", TextMutedTelemetry)
                }
            }

            // ==========================================
            // 3. QUARANTINE ACTION TRIGGERS (PURGE VS NEUTRALIZE VS RELEASE)
            // ==========================================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Elevated,
                hasMicroBrackets = true
            ) {
                Text(
                    text = "QUARANTINE ACTION PROTOCOLS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = ElectricCyan,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Immediate action required for 2 isolated anomalies in ring-0 memory segment.",
                    fontSize = 11.sp,
                    color = TextMutedTelemetry
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassButton(
                        text = "PURGE THREAT",
                        onClick = { quarantineActionTaken = "PURGED MEMORY" },
                        modifier = Modifier.weight(1f),
                        variant = GlassButtonVariant.Danger,
                        accentColor = CyberError
                    )

                    GlassButton(
                        text = "NEUTRALIZE",
                        onClick = { quarantineActionTaken = "NEUTRALIZED IN SANDBOX" },
                        modifier = Modifier.weight(1f),
                        variant = GlassButtonVariant.Primary,
                        accentColor = ElectricCyan
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                GlassButton(
                    text = "RELEASE (WHITELIST)",
                    onClick = { quarantineActionTaken = "RELEASED (WHITELISTED)" },
                    modifier = Modifier.fillMaxWidth(),
                    variant = GlassButtonVariant.Secondary,
                    accentColor = TextMutedTelemetry
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun QuarantinePill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    GlassPanel(
        modifier = modifier,
        style = GlassPanelStyle.Recessed,
        cornerRadius = 8.dp,
        accentColor = color,
        contentPadding = PaddingValues(8.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(text = label, fontSize = 8.sp, fontFamily = FontFamily.Monospace, color = TextMutedTelemetry)
            Text(text = value, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = color)
        }
    }
}

@Composable
private fun ScanPhaseRow(
    title: String,
    subtitle: String,
    status: String,
    statusColor: Color
) {
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        style = GlassPanelStyle.Recessed,
        cornerRadius = 8.dp,
        accentColor = statusColor,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = TextPrimaryIcy)
                Text(text = subtitle, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = TextMutedTelemetry)
            }
            GlassChip(
                label = status,
                selected = true,
                accentColor = statusColor
            )
        }
    }
}
