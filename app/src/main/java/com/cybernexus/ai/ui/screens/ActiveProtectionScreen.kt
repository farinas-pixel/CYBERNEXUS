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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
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
import com.cybernexus.ai.ui.components.GlassButton
import com.cybernexus.ai.ui.components.GlassButtonVariant
import com.cybernexus.ai.ui.components.GlassCard
import com.cybernexus.ai.ui.components.GlassChip
import com.cybernexus.ai.ui.components.GlassElevation
import com.cybernexus.ai.ui.components.GlassPanel
import com.cybernexus.ai.ui.components.GlassPanelStyle
import com.cybernexus.ai.ui.components.GlassSwitch
import com.cybernexus.ai.ui.components.GlassTopBar
import com.cybernexus.ai.ui.components.cyberMicroGrid
import com.cybernexus.ai.ui.theme.AiViolet
import com.cybernexus.ai.ui.theme.BaseVoid
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CyberCyan
import com.cybernexus.ai.ui.theme.CyberNavyCard
import com.cybernexus.ai.ui.theme.CyberNavyDeep
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.PrimaryCore
import com.cybernexus.ai.ui.theme.SubsurfaceCanvas
import com.cybernexus.ai.ui.theme.TextPrimaryIcy
import com.cybernexus.ai.ui.theme.TextSecondary

/**
 * Tactical Active Protection Screen — Phase 2 Master Wave 1 Implementation.
 * Matches Stitch authority: `active_protection/code.html` + `screen.png`.
 * Features genuine 3D Crystal Glassmorphism, gyroscopic touch tilt rig,
 * rotating concentric vector rings, holographic sweep cone, and live heuristics controls.
 */
@Composable
fun ActiveProtectionScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier,
    systemInfo: SystemInfo? = null
) {
    val scrollState = rememberScrollState()

    // Gyroscopic/touch drag tilt state
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    val animatedRotX by animateFloatAsState(
        targetValue = (-dragY / 15f).coerceIn(-22f, 22f),
        animationSpec = tween(150, easing = FastOutSlowInEasing),
        label = "shield_rot_x"
    )
    val animatedRotY by animateFloatAsState(
        targetValue = (dragX / 15f).coerceIn(-22f, 22f),
        animationSpec = tween(150, easing = FastOutSlowInEasing),
        label = "shield_rot_y"
    )

    // Animated vector ring rotations
    val infiniteTransition = rememberInfiniteTransition(label = "shield_ring_transition")
    val ringAngleClockwise by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_clockwise"
    )
    val ringAngleCounterClockwise by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_counter_clockwise"
    )
    val radarSweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_sweep"
    )

    // Heuristics switch states
    var zeroDayEnabled by remember { mutableStateOf(true) }
    var neuralDefenseEnabled by remember { mutableStateOf(true) }
    var satelliteGuardEnabled by remember { mutableStateOf(true) }
    var packetShieldEnabled by remember { mutableStateOf(true) }

    // Instant Quantum Scan trigger state
    var scanState by remember { mutableStateOf("READY") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 16.dp, backgroundColor = BaseVoid)
    ) {
        // Sticky Header with Top Bar
        GlassTopBar(
            title = "Active Protection",
            subtitle = "Autonomous Quantum Defense",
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
            // 1. TOP HOLOGRAPHIC SHIELD RIG STATION
            // ==========================================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Elevated,
                cornerRadius = 20.dp,
                hasMicroBrackets = true
            ) {
                // Station Sub-bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(CyberCyan)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "QUANTUM SHIELD ONLINE",
                            color = ElectricCyan,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp,
                                fontSize = 11.sp
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SubsurfaceCanvas)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "SEC-ID #NX-904",
                            color = TextSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Interactive 3D Shield Viewport with Gyroscopic / Touch Drag Tilt
                val density = LocalDensity.current.density
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragX = (dragX + dragAmount.x).coerceIn(-330f, 330f)
                                    dragY = (dragY + dragAmount.y).coerceIn(-330f, 330f)
                                },
                                onDragEnd = {
                                    dragX = 0f
                                    dragY = 0f
                                },
                                onDragCancel = {
                                    dragX = 0f
                                    dragY = 0f
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // Concentric Animated Vector Rings & Conic Sweep
                    Canvas(
                        modifier = Modifier
                            .size(250.dp)
                            .graphicsLayer {
                                rotationX = animatedRotX * 0.4f
                                rotationY = animatedRotY * 0.4f
                                cameraDistance = 12f * density
                            }
                    ) {
                        val center = Offset(size.width / 2f, size.height / 2f)

                        // Outer Cyan Ring (Clockwise)
                        drawCircle(
                            color = ElectricCyan.copy(alpha = 0.25f),
                            radius = size.width * 0.46f,
                            center = center,
                            style = Stroke(
                                width = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 16f), ringAngleClockwise)
                            )
                        )

                        // Inner Violet Ring (Counter-Clockwise)
                        drawCircle(
                            color = AiViolet.copy(alpha = 0.35f),
                            radius = size.width * 0.39f,
                            center = center,
                            style = Stroke(
                                width = 1.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(24f, 20f), ringAngleCounterClockwise)
                            )
                        )

                        // Holographic Radar Sweep Arc
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    ElectricCyan.copy(alpha = 0.18f),
                                    Color.Transparent
                                ),
                                center = center
                            ),
                            startAngle = radarSweepAngle,
                            sweepAngle = 70f,
                            useCenter = true,
                            topLeft = Offset(size.width * 0.1f, size.height * 0.1f),
                            size = Size(size.width * 0.8f, size.height * 0.8f)
                        )
                    }

                    // Genuine 3D Crystal Shield Asset with Tilt Rig
                    Box(
                        modifier = Modifier
                            .size(190.dp)
                            .graphicsLayer {
                                rotationX = animatedRotX
                                rotationY = animatedRotY
                                cameraDistance = 14f * density
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.cinematic_3d_shield),
                            contentDescription = "Quantum AI Shield 3D Asset",
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Floating Metric Overlay Badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 6.dp, end = 12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xCC080E19))
                            .border(1.dp, BorderHighlight, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🛡️", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "99.98%",
                                color = ElectricCyan,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "INTEGRITY",
                                color = TextSecondary,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Telemetry Readout Deck (3 Columns)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TelemetryDeckItem(
                        label = "CORE LOAD",
                        value = "18.4%",
                        status = "NOMINAL",
                        valueColor = ElectricCyan,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryDeckItem(
                        label = "FLUX DENSITY",
                        value = "4.2 TF",
                        status = "STABLE",
                        valueColor = PrimaryCore,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryDeckItem(
                        label = "DEFCON TIER",
                        value = "TIER-1",
                        status = "LOCKED",
                        valueColor = AiViolet,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ==========================================
            // 2. LIVE TACTICAL TELEMETRY METRICS ROW
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Metric 1: Neutralized Threats
                GlassCard(
                    modifier = Modifier.weight(1f),
                    elevation = GlassElevation.Elevated,
                    cornerRadius = 14.dp,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🛡️", fontSize = 14.sp)
                        GlassChip(label = "+18%", selected = true, accentColor = ElectricCyan)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "14,892",
                        color = TextPrimaryIcy,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "NEUTRALIZED",
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // Mini Sparkline Canvas
                    Canvas(modifier = Modifier.fillMaxWidth().height(16.dp)) {
                        val path = Path().apply {
                            moveTo(0f, size.height * 0.8f)
                            lineTo(size.width * 0.25f, size.height * 0.65f)
                            lineTo(size.width * 0.5f, size.height * 0.85f)
                            lineTo(size.width * 0.75f, size.height * 0.35f)
                            lineTo(size.width, size.height * 0.1f)
                        }
                        drawPath(
                            path = path,
                            color = ElectricCyan,
                            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                // Metric 2: Neural Latency
                GlassCard(
                    modifier = Modifier.weight(1f),
                    elevation = GlassElevation.Elevated,
                    cornerRadius = 14.dp,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "⚡", fontSize = 14.sp)
                        GlassChip(label = "-0.2ms", selected = true, accentColor = PrimaryCore)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "0.8ms",
                        color = TextPrimaryIcy,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "NEURAL SPEED",
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // Mini Pulse Waveform Canvas
                    Canvas(modifier = Modifier.fillMaxWidth().height(16.dp)) {
                        val path = Path().apply {
                            moveTo(0f, size.height * 0.5f)
                            lineTo(size.width * 0.35f, size.height * 0.5f)
                            lineTo(size.width * 0.45f, 0f)
                            lineTo(size.width * 0.55f, size.height)
                            lineTo(size.width * 0.65f, size.height * 0.3f)
                            lineTo(size.width * 0.75f, size.height * 0.5f)
                            lineTo(size.width, size.height * 0.5f)
                        }
                        drawPath(
                            path = path,
                            color = PrimaryCore,
                            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                // Metric 3: Encrypted Q-Tunnels
                GlassCard(
                    modifier = Modifier.weight(1f),
                    elevation = GlassElevation.Elevated,
                    cornerRadius = 14.dp,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🌐", fontSize = 14.sp)
                        GlassChip(label = "100%", selected = true, accentColor = AiViolet)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "48",
                        color = TextPrimaryIcy,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Q-TUNNELS",
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // Micro Signal Bars
                    Row(
                        modifier = Modifier.fillMaxWidth().height(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Box(modifier = Modifier.width(3.dp).height(6.dp).background(AiViolet.copy(alpha = 0.5f), RoundedCornerShape(1.dp)))
                        Box(modifier = Modifier.width(3.dp).height(9.dp).background(AiViolet.copy(alpha = 0.65f), RoundedCornerShape(1.dp)))
                        Box(modifier = Modifier.width(3.dp).height(12.dp).background(AiViolet.copy(alpha = 0.8f), RoundedCornerShape(1.dp)))
                        Box(modifier = Modifier.width(3.dp).height(16.dp).background(AiViolet, RoundedCornerShape(1.dp)))
                    }
                }
            }

            // ==========================================
            // 3. BIOMETRIC INSTANT QUANTUM SCAN CTA RAIL
            // ==========================================
            GlassButton(
                text = "INSTANT QUANTUM SCAN • $scanState",
                onClick = {
                    scanState = if (scanState == "READY") "SCANNING..." else "VERIFIED 100%"
                },
                modifier = Modifier.fillMaxWidth(),
                variant = GlassButtonVariant.Primary,
                isLoading = scanState == "SCANNING...",
                accentColor = ElectricCyan,
                showLaserSweep = true
            )

            // ==========================================
            // 4. SHIELD HEURISTICS MATRIX (FROSTED LIST)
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
                        text = "Shield Heuristics Matrix",
                        color = TextPrimaryIcy,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "ALL NODES ARMED",
                        color = ElectricCyan,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    )
                }

                HeuristicToggleCard(
                    title = "Zero-Day Heuristics",
                    subtitle = "Kernel anomaly predictor & synthetic patcher",
                    badge = "L4",
                    badgeColor = ElectricCyan,
                    icon = "🐛",
                    checked = zeroDayEnabled,
                    onCheckedChange = { zeroDayEnabled = it }
                )

                HeuristicToggleCard(
                    title = "Autonomous Neural Defense",
                    subtitle = "Real-time polymorphic threat synthesis",
                    badge = "AI",
                    badgeColor = PrimaryCore,
                    icon = "🧠",
                    checked = neuralDefenseEnabled,
                    onCheckedChange = { neuralDefenseEnabled = it }
                )

                HeuristicToggleCard(
                    title = "Satellite Uplink Guard",
                    subtitle = "Starlink orbital routing encryption handshake",
                    badge = "ORBIT",
                    badgeColor = AiViolet,
                    icon = "🛰️",
                    checked = satelliteGuardEnabled,
                    onCheckedChange = { satelliteGuardEnabled = it }
                )

                HeuristicToggleCard(
                    title = "Deep Packet Decryption Shield",
                    subtitle = "On-the-fly encrypted payload quarantine",
                    badge = "TLS 1.3",
                    badgeColor = ElectricCyan,
                    icon = "🔐",
                    checked = packetShieldEnabled,
                    onCheckedChange = { packetShieldEnabled = it }
                )
            }

            // ==========================================
            // 5. AUTONOMOUS CONTAINMENT LOG LIVE FEED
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
                        text = "Autonomous Containment Log",
                        color = TextPrimaryIcy,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "LIVE FEED",
                        color = TextSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp
                    )
                }

                ContainmentLogItem(
                    threatName = "ShadowLeak.Trojan.Gen",
                    ipAddress = "194.26.29.112",
                    port = "PORT 8443",
                    timeAgo = "0.14s ago",
                    actionLabel = "AUTO-PURGED",
                    actionColor = ElectricCyan
                )

                ContainmentLogItem(
                    threatName = "SSH Quantum Brute-Force",
                    ipAddress = "45.134.22.8",
                    port = "PORT 22",
                    timeAgo = "1.82s ago",
                    actionLabel = "CONTAINED",
                    actionColor = AiViolet
                )

                ContainmentLogItem(
                    threatName = "DNS Exfiltration Vector",
                    ipAddress = "185.220.101.5",
                    port = "PORT 53",
                    timeAgo = "4.61s ago",
                    actionLabel = "AUTO-PURGED",
                    actionColor = PrimaryCore
                )
            }

            // ==========================================
            // 6. GLOBAL SECOPS OPERATOR NOTICE
            // ==========================================
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                style = GlassPanelStyle.Recessed,
                cornerRadius = 12.dp,
                accentColor = ElectricCyan,
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElectricCyan.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🛡️", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        val deviceTag = if (systemInfo != null) {
                            "${systemInfo.manufacturer.uppercase()} ${systemInfo.model.uppercase()} // API ${systemInfo.apiLevel} (${systemInfo.supportedAbis})"
                        } else {
                            "Nexus Autonomy Core v4.19.8"
                        }
                        Text(
                            text = deviceTag,
                            color = TextPrimaryIcy,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (systemInfo != null) "Verified hardware enclave compliant (Android ${systemInfo.androidVersion}). 0 interventions required." else "Zero operator interventions required in the last 72 hours.",
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun TelemetryDeckItem(
    label: String,
    value: String,
    status: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    GlassPanel(
        modifier = modifier,
        style = GlassPanelStyle.Recessed,
        cornerRadius = 10.dp,
        accentColor = valueColor,
        contentPadding = PaddingValues(vertical = 8.dp, horizontal = 6.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                color = TextSecondary,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                color = valueColor,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = status,
                color = TextSecondary.copy(alpha = 0.7f),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp)
            )
        }
    }
}

@Composable
private fun HeuristicToggleCard(
    title: String,
    subtitle: String,
    badge: String,
    badgeColor: Color,
    icon: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        elevation = GlassElevation.Standard,
        cornerRadius = 14.dp,
        contentPadding = PaddingValues(14.dp)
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
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = icon, fontSize = 18.sp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = title,
                            color = TextPrimaryIcy,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        GlassChip(label = badge, selected = true, accentColor = badgeColor)
                    }
                    Text(
                        text = subtitle,
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            GlassSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                accentColor = ElectricCyan,
                contentDescription = title
            )
        }
    }
}

@Composable
private fun ContainmentLogItem(
    threatName: String,
    ipAddress: String,
    port: String,
    timeAgo: String,
    actionLabel: String,
    actionColor: Color
) {
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        style = GlassPanelStyle.Recessed,
        cornerRadius = 12.dp,
        accentColor = actionColor,
        contentPadding = PaddingValues(12.dp)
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
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(CyberNavyCard),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "⚠️", fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = threatName,
                        color = TextPrimaryIcy,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "$ipAddress • $port",
                            color = TextSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "($timeAgo)",
                            color = TextSecondary.copy(alpha = 0.6f),
                            fontSize = 9.sp
                        )
                    }
                }
            }

            GlassChip(
                label = actionLabel,
                selected = true,
                accentColor = actionColor
            )
        }
    }
}
