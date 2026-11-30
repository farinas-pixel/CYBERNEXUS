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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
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
import com.cybernexus.ai.ui.components.GlassElevation
import com.cybernexus.ai.ui.components.GlassPanel
import com.cybernexus.ai.ui.components.GlassPanelStyle
import com.cybernexus.ai.ui.components.GlassProgressIndicator
import com.cybernexus.ai.ui.components.GlassProgressStyle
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Adversary Simulation & Quantum Stress Testing Console Screen — Stitch Parity ('adversary_simulation_quantum_stress_testing_console')
 * Features an interactive rotating 3D lattice vector mesh under simulated stress, interactive stress dials,
 * real-time stress graph canvas, volumetric quantum core energy sphere ('cinematic_3d_ai_core'),
 * monospace terminal container with live simulated attacks, and adversary telemetry cards.
 */
@Composable
fun AdversarySimulationScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier
) {
    var isSimPaused by remember { mutableStateOf(false) }
    var stressLoadDial by remember { mutableFloatStateOf(74f) }
    var zeroDayInjected by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "sim_anim")
    val animWavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val meshRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mesh_rot"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 24.dp, backgroundColor = BaseVoid)
    ) {
        GlassTopBar(
            title = "Adversary War-Room",
            subtitle = if (isSimPaused) "SIMULATION PAUSED" else "LIVE EXECUTION // APT-99 SHADOW",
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
            // 1. EXECUTIVE SIMULATION HEADER HUD
            // ==========================================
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
                        text = "CYBERNEXUS // ADVERSARY SIMULATION MATRIX",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = ElectricCyan,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "PQC-STRESS-BENCH v4.2",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = AiViolet
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Quantum Stress-Testing & Adversary War-Room",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryIcy,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Tactical Control Triggers Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SimControlButton(
                        label = if (isSimPaused) "RESUME" else "PAUSE",
                        color = ElectricCyan,
                        onClick = { isSimPaused = !isSimPaused },
                        modifier = Modifier.weight(1f)
                    )
                    SimControlButton(
                        label = if (zeroDayInjected) "ZERO-DAY INJECTED" else "INJECT ZERO-DAYS",
                        color = if (zeroDayInjected) CyberError else PrimaryCore,
                        onClick = { zeroDayInjected = !zeroDayInjected },
                        modifier = Modifier.weight(1.2f)
                    )
                    SimControlButton(
                        label = "PURGE",
                        color = CyberError,
                        onClick = {
                            isSimPaused = false
                            zeroDayInjected = false
                            stressLoadDial = 50f
                        },
                        modifier = Modifier.weight(0.8f)
                    )
                }
            }

            // ==========================================
            // 2. 3D ROTATING LATTICE MESH & REAL-TIME STRESS GRAPH
            // ==========================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(SubsurfaceCanvas)
                    .cyberSpecularHighlight(cornerRadius = 20.dp)
                    .border(1.dp, DualLayerBorderBrush, RoundedCornerShape(20.dp))
                    .cyberMicroBrackets(bracketColor = ElectricCyan)
            ) {
                // Volumetric Core in background
                Image(
                    painter = painterResource(id = R.drawable.cinematic_3d_ai_core),
                    contentDescription = "Volumetric Quantum Core Energy Sphere",
                    modifier = Modifier
                        .size(200.dp)
                        .align(Alignment.Center)
                        .graphicsLayer {
                            rotationY = meshRotation
                            cameraDistance = 14f * density
                        }
                )

                // Canvas drawing rotating 3D lattice vector mesh & real-time stress graph
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val cx = w / 2f
                    val cy = h / 2f

                    // Draw stress waveform curve at bottom
                    val path = Path()
                    val waveY = h * 0.78f
                    val waveAmp = (stressLoadDial / 100f) * 28.dp.toPx()

                    path.moveTo(0f, waveY)
                    for (x in 0..w.toInt() step 6) {
                        val rad = ((x / w) * 4 * PI) + animWavePhase
                        val y = waveY + (sin(rad).toFloat() * waveAmp)
                        path.lineTo(x.toFloat(), y)
                    }

                    drawPath(
                        path = path,
                        color = if (zeroDayInjected) CyberError else ElectricCyan,
                        style = Stroke(width = 2.dp.toPx())
                    )

                    // Draw 3D rotating lattice wireframe rings
                    val ringRadius = 75.dp.toPx()
                    for (deg in 0 until 360 step 60) {
                        val angleRad = Math.toRadians((deg + meshRotation).toDouble())
                        val endX = cx + (cos(angleRad) * ringRadius).toFloat()
                        val endY = cy + (sin(angleRad) * ringRadius * 0.5f).toFloat()

                        drawLine(
                            color = AiViolet.copy(alpha = 0.45f),
                            start = Offset(cx, cy),
                            end = Offset(endX, endY),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                }

                // Overlay Status Badge
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LATTICE VECTOR MESH // ROTATING",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "RESILIENCE: 99.984%",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = CyberSuccess,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Stress Load Slider HUD Overlay
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, BaseVoid.copy(alpha = 0.94f))
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "STRESS LOAD DIAL",
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TextMutedTelemetry
                        )
                        Text(
                            text = "${stressLoadDial.toInt()}% STRESS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = if (stressLoadDial > 80f) CyberError else ElectricCyan
                        )
                    }

                    Slider(
                        value = stressLoadDial,
                        onValueChange = { stressLoadDial = it },
                        valueRange = 10f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = ElectricCyan,
                            activeTrackColor = if (stressLoadDial > 80f) CyberError else ElectricCyan,
                            inactiveTrackColor = SubsurfaceCanvas
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // ==========================================
            // 3. TELEMETRY BADGES & QUICK STATS
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SimStatPill("ADVERSARY", "APT-99 SHADOW", CyberError, Modifier.weight(1f))
                SimStatPill("ENTROPY DRAIN", "1.42 MB/s", ElectricCyan, Modifier.weight(1f))
                SimStatPill("KYBER PROBES", "14.8M NULL", AiViolet, Modifier.weight(1f))
            }

            // Cycle Progress Bar Card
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
                        text = "SIMULATION RUN PROGRESS [CYCLE 849/1000]",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TextMutedTelemetry
                    )
                    Text(
                        text = "87.4%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = ElectricCyan
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                GlassProgressIndicator(
                    progress = 0.874f,
                    modifier = Modifier.fillMaxWidth(),
                    style = GlassProgressStyle.Linear,
                    accentColor = ElectricCyan,
                    height = 6.dp
                )
            }

            // ==========================================
            // 4. MONOSPACE TERMINAL TELEMETRY CONTAINER
            // ==========================================
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                style = GlassPanelStyle.Recessed,
                cornerRadius = 14.dp,
                accentColor = ElectricCyan,
                contentPadding = PaddingValues(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "// ADVERSARY CONSOLE STRESS LOGS",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "[14:38:01] INJECT: Kyber-1024 polynomial perturbation matrix",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TextPrimaryIcy
                    )
                    Text(
                        text = "[14:38:04] PROBE: Lattice collision failure (Null syndrome returned)",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = CyberSuccess
                    )
                    Text(
                        text = "[14:38:09] DRAIN: 1.42 MB/s TRNG hardware entropy consumed",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = AiViolet
                    )
                    Text(
                        text = "[14:38:12] MITRE ATT&CK: T1068 Privilege escalation sandbox quarantined",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = if (zeroDayInjected) CyberError else CyberWarning
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SimControlButton(
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassButton(
        text = label,
        onClick = onClick,
        modifier = modifier,
        variant = if (color == CyberError) GlassButtonVariant.Danger else GlassButtonVariant.Secondary,
        accentColor = color
    )
}

@Composable
private fun SimStatPill(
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
        Column {
            Text(text = label, fontSize = 8.sp, fontFamily = FontFamily.Monospace, color = TextMutedTelemetry)
            Text(text = value, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = color, maxLines = 1)
        }
    }
}
