package com.cybernexus.ai.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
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
import com.cybernexus.ai.ui.theme.CyberElectricBlue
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
 * Dark Web Breach Intelligence & Zero-Day Containment Screen — Phase 3 Master Implementation.
 * Matches Stitch authority: `dark_web_breach_intelligence_zero_day_containment/code.html` + `screen.png`.
 * Features genuine 3D Crystal Glassmorphism, 3D interactive threat radar globe with coordinate hotspots,
 * interactive incident timeline scrubber, 3D Holographic Global Threat Earth, glass breach cards with crimson
 * risk badges, leak metadata inspector, and zero-day containment slider.
 */
@Composable
fun DarkWebBreachScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current.density

    // Interactive 3D Earth Globe Gyro/Drag State
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    val animatedRotX by animateFloatAsState(
        targetValue = (-dragY / 15f).coerceIn(-22f, 22f),
        animationSpec = tween(150, easing = FastOutSlowInEasing),
        label = "globe_rot_x"
    )
    val animatedRotY by animateFloatAsState(
        targetValue = (dragX / 15f).coerceIn(-22f, 22f),
        animationSpec = tween(150, easing = FastOutSlowInEasing),
        label = "globe_rot_y"
    )

    // Animated Radar Sweep and Breach Indicator Pulses
    val infiniteTransition = rememberInfiniteTransition(label = "darkweb_sweep_transition")
    val radarSweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_sweep"
    )
    val breachPulse by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breach_pulse"
    )

    // Containment Level & Scrubber States
    var containmentPercent by remember { mutableFloatStateOf(92.4f) }
    var timelineScrubberMinutes by remember { mutableFloatStateOf(4f) }
    var isAirgapActive by remember { mutableStateOf(false) }
    var isRatchetActive by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 24.dp, backgroundColor = BaseVoid)
    ) {
        // Sticky Header with Top Bar
        GlassTopBar(
            title = "Dark Web Breach Intel",
            subtitle = "Zero-Day Containment Center",
            onBackClick = { navigator.popBackStack() },
            actions = {
                GlassChip(
                    label = "DEFCON 1",
                    selected = true,
                    accentColor = CyberError,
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
            // 1. TOP INCIDENT WARNING & CONTROL STRIP
            // ==========================================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Elevated,
                cornerRadius = 18.dp,
                hasMicroBrackets = true,
                bracketColor = CyberError
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GlassChip(label = "DEFCON 1 ACTIVE", selected = true, accentColor = CyberError, leadingDot = true)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "INC-2025-0899X",
                            color = CyberError,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }

                    Text(
                        text = "CVE-2025-QUANTUM-LEAK",
                        color = ElectricCyan,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "CRITICAL BREACH INTELLIGENCE // ZERO-DAY POST-QUANTUM EXFILTRATION",
                    color = TextPrimaryIcy,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Quick Triage Badges Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassPanel(
                        modifier = Modifier.weight(1f),
                        style = GlassPanelStyle.Recessed,
                        cornerRadius = 8.dp,
                        accentColor = CyberError,
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        Column {
                            Text(text = "CVSS v4.0", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp))
                            Text(text = "9.9 CRITICAL", color = CyberError, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }

                    GlassPanel(
                        modifier = Modifier.weight(1f),
                        style = GlassPanelStyle.Recessed,
                        cornerRadius = 8.dp,
                        accentColor = ElectricCyan,
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        Column {
                            Text(text = "DETECT DELTA", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp))
                            Text(text = "T+ 00:04:18", color = ElectricCyan, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace))
                        }
                    }

                    GlassPanel(
                        modifier = Modifier.weight(1f),
                        style = GlassPanelStyle.Recessed,
                        cornerRadius = 8.dp,
                        accentColor = AiViolet,
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        Column {
                            Text(text = "ATTESTATION", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp))
                            Text(text = "QUARANTINED", color = AiViolet, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Rapid Command Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassButton(
                        text = if (isAirgapActive) "AIR-GAP ACTIVE" else "AIR-GAP NODES",
                        onClick = { isAirgapActive = !isAirgapActive },
                        modifier = Modifier.weight(1f),
                        variant = if (isAirgapActive) GlassButtonVariant.Secondary else GlassButtonVariant.Danger,
                        accentColor = if (isAirgapActive) CyberSuccess else CyberError
                    )

                    GlassButton(
                        text = if (isRatchetActive) "RATCHET EXECUTED" else "RE-ENCRYPT RATCHET",
                        onClick = { isRatchetActive = !isRatchetActive },
                        modifier = Modifier.weight(1f),
                        variant = if (isRatchetActive) GlassButtonVariant.Secondary else GlassButtonVariant.Primary,
                        accentColor = if (isRatchetActive) CyberSuccess else ElectricCyan
                    )
                }
            }

            // ==========================================
            // 2. 3D THREAT RADAR GLOBE HERO STAGE
            // ==========================================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Elevated,
                cornerRadius = 20.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🛰️", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Holographic Global Threat Radar",
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    GlassChip(label = "HOTSPOTS ACTIVE", selected = true, accentColor = CyberError)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 3D Earth Globe with Gyro Tilt + Radar Overlay
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragX = (dragX + dragAmount.x).coerceIn(-300f, 300f)
                                    dragY = (dragY + dragAmount.y).coerceIn(-300f, 300f)
                                },
                                onDragEnd = {
                                    dragX = 0f
                                    dragY = 0f
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // Ambient glow backdrop
                    Box(
                        modifier = Modifier
                            .size(240.dp)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        CyberError.copy(alpha = 0.2f),
                                        ElectricCyan.copy(alpha = 0.12f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    // Canvas Radar Sweep Cone & Concentric Reticles
                    Box(
                        modifier = Modifier
                            .size(240.dp)
                            .drawBehind {
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val radius = size.minDimension / 2f - 10f

                                // Outer radar border
                                drawCircle(
                                    color = ElectricCyan.copy(alpha = 0.4f),
                                    radius = radius,
                                    center = center,
                                    style = Stroke(width = 1.5f)
                                )
                                drawCircle(
                                    color = CyberError.copy(alpha = 0.3f),
                                    radius = radius * 0.7f,
                                    center = center,
                                    style = Stroke(width = 1f)
                                )
                                drawCircle(
                                    color = AiViolet.copy(alpha = 0.25f),
                                    radius = radius * 0.45f,
                                    center = center,
                                    style = Stroke(width = 1f)
                                )

                                // Coordinate Hotspot Breach Markers (Pulsing Crimson)
                                val hotspot1 = Offset(center.x + radius * 0.4f, center.y - radius * 0.35f)
                                val hotspot2 = Offset(center.x - radius * 0.5f, center.y + radius * 0.2f)
                                val hotspot3 = Offset(center.x + radius * 0.15f, center.y + radius * 0.45f)

                                listOf(hotspot1, hotspot2, hotspot3).forEach { pt ->
                                    drawCircle(
                                        color = CyberError.copy(alpha = 0.4f * breachPulse),
                                        radius = 12f * breachPulse,
                                        center = pt
                                    )
                                    drawCircle(
                                        color = CyberError,
                                        radius = 4.5f,
                                        center = pt
                                    )
                                }
                            }
                    )

                    // 3D Holographic Earth Asset with Tilt
                    Image(
                        painter = painterResource(id = R.drawable.cinematic_3d_earth),
                        contentDescription = "3D Holographic Global Threat Earth",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(190.dp)
                            .graphicsLayer {
                                rotationX = animatedRotX
                                rotationY = animatedRotY
                                cameraDistance = 16f * density
                            }
                    )

                    // Overlay HUD Tags
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(CyberNavyDeep.copy(alpha = 0.85f))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "TOR ONION RELAY // ACTIVE EXFIL",
                            color = CyberError,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(CyberNavyDeep.copy(alpha = 0.85f))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "RADAR SWEEP: 360° ZULU",
                            color = ElectricCyan,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Incident Timeline Scrubber
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "INCIDENT TIMELINE SCRUBBER",
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            fontSize = 10.sp
                        )
                    )
                    Text(
                        text = "T+ ${timelineScrubberMinutes.toInt()}m 18s",
                        color = ElectricCyan,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }

                Slider(
                    value = timelineScrubberMinutes,
                    onValueChange = { timelineScrubberMinutes = it },
                    valueRange = 0f..30f,
                    colors = SliderDefaults.colors(
                        thumbColor = ElectricCyan,
                        activeTrackColor = ElectricCyan,
                        inactiveTrackColor = CyberNavyCard
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "T-0 (Ingress)", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp))
                    Text(text = "T+15m (Lateral)", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp))
                    Text(text = "T+30m (Containment)", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp))
                }
            }

            // ==========================================
            // 3. ZERO-DAY KILLCHAIN CONTAINMENT SLIDER
            // ==========================================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Standard
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Zero-Day Killchain Neutralization",
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${containmentPercent.toInt()}% MITIGATED",
                        color = ElectricCyan,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 4-Step Progression
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StepBadge(step = "1. INGRESS", result = "100% TRACED", color = ElectricCyan, modifier = Modifier.weight(1f))
                    StepBadge(step = "2. REPLAY", result = "100% DRAINED", color = ElectricCyan, modifier = Modifier.weight(1f))
                    StepBadge(step = "3. PENETRATE", result = "85% TRAPPED", color = AiViolet, modifier = Modifier.weight(1f))
                    StepBadge(step = "4. EXFIL", result = "BLOCKED", color = CyberSuccess, modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Containment enforcement slider
                Slider(
                    value = containmentPercent,
                    onValueChange = { containmentPercent = it },
                    valueRange = 0f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = ElectricCyan,
                        activeTrackColor = ElectricCyan,
                        inactiveTrackColor = CyberNavyCard
                    )
                )
            }

            // ==========================================
            // 4. DARKNET TELEMETRY & COMPROMISED ARTIFACTS
            // ==========================================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Standard
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🕳️", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Darknet Telemetry // Tor Live",
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    GlassChip(label = "TOR / I2P LIVE", selected = true, accentColor = CyberError)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Actor & Relay info block
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(BaseVoid)
                        .padding(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "TARGET THREAT ACTOR", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp))
                            Text(text = "APT-41 [GHOST_CIPHER]", color = CyberError, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "ONION RELAY ROUTE", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp))
                            Text(text = "z7d..kx92.onion:9050", color = ElectricCyan, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontFamily = FontFamily.Monospace))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "AUCTION ROOM", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp))
                            Text(text = "Dread/#cyber-vault-leaks", color = TextPrimary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "INTERCEPT CONFIDENCE", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp))
                            Text(text = "99.2% RE-IDENTIFIED", color = CyberSuccess, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Ransom Escrow Timer Block
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CyberNavyDeep)
                        .border(1.dp, CyberError.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "RANSOM ESCROW DEADLINE",
                                color = CyberError,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "DEMAND: 120 XMR",
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp)
                            )
                        }

                        Text(
                            text = "01:55:42",
                            color = CyberError,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Compromised Artifacts List
                Text(
                    text = "COMPROMISED ARTIFACTS (4 KEYSETS AT RISK)",
                    color = TextSecondary,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        fontSize = 10.sp
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                val artifacts = listOf(
                    ArtifactItem("root-ca-kyber-pqc.pem", "PQC Lattice Ca Key", "14.2 MB Exfiltrated", "EXPOSED", CyberError),
                    ArtifactItem("api_gateway_jwt_secret", "OAuth Token Seed", "Epoch +1 Swapped", "RATCHETED", ElectricCyan),
                    ArtifactItem("enclave_telemetry_stream", "Stream Auth v4", "Zero-Trust Nullified", "REVOKED", AiViolet),
                    ArtifactItem("db_cust_shard_salt_09", "Cryptographic Salt", "Shuffled in RAM", "ISOLATED", CyberSuccess)
                )

                artifacts.forEach { item ->
                    GlassPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        style = GlassPanelStyle.Recessed,
                        cornerRadius = 8.dp,
                        accentColor = item.statusColor,
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    color = ElectricCyan,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "${item.type} • ${item.detail}",
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp)
                                )
                            }
                            GlassChip(label = item.status, selected = true, accentColor = item.statusColor)
                        }
                    }
                }
            }

            // ==========================================
            // 5. AUTONOMOUS COUNTERMEASURE SWARMS & REVOCATION
            // ==========================================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Standard
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🤖", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Autonomous Swarm Defenses",
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Text(
                        text = "SWARM ACTIVE",
                        color = CyberSuccess,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                val swarms = listOf(
                    Triple("Swarm Alpha: RAM Scramble", "Ring-0 address randomization forced across 84 core compute nodes", "ACTIVE"),
                    Triple("Swarm Beta: Key Invalidate", "342 Dilithium asymmetric lattice keys purged and regenerated in hardware", "EXECUTED"),
                    Triple("Swarm Gamma: Honey-Trap", "Redirecting 1,489 exfiltration packets to a high-latency synthetic sandbox", "POISONING")
                )

                swarms.forEach { (title, desc, status) ->
                    val statusCol = if (status == "POISONING") CyberError else if (status == "EXECUTED") AiViolet else ElectricCyan
                    GlassPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        style = GlassPanelStyle.Recessed,
                        cornerRadius = 8.dp,
                        accentColor = statusCol,
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = desc,
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            GlassChip(
                                label = status,
                                selected = true,
                                accentColor = statusCol
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Global Bearer Token Revocation Indicator
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    style = GlassPanelStyle.Recessed,
                    cornerRadius = 10.dp,
                    accentColor = CyberSuccess,
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "GLOBAL TOKEN PURGE",
                                color = TextSecondary,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
                            )
                            Text(
                                text = "4,820 TOKENS SEVERED",
                                color = ElectricCyan,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        GlassChip(label = "100% COMPLETE", selected = true, accentColor = CyberSuccess)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun StepBadge(
    step: String,
    result: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    GlassPanel(
        modifier = modifier,
        style = GlassPanelStyle.Recessed,
        cornerRadius = 8.dp,
        accentColor = color,
        contentPadding = PaddingValues(6.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(text = step, color = color, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold))
            Text(text = result, color = TextPrimary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp))
        }
    }
}

private data class ArtifactItem(
    val name: String,
    val type: String,
    val detail: String,
    val status: String,
    val statusColor: Color
)
