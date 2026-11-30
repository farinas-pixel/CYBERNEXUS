package com.cybernexus.ai.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.core.security.vault.VaultKeyManager
import com.cybernexus.ai.domain.audit.model.AuditEventType
import com.cybernexus.ai.domain.audit.repository.AuditVaultRepository
import com.cybernexus.ai.navigation.NexusNavigator
import kotlinx.coroutines.launch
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
import com.cybernexus.ai.ui.theme.CyberCyan
import com.cybernexus.ai.ui.theme.CyberError
import com.cybernexus.ai.ui.theme.CyberSuccess
import com.cybernexus.ai.ui.theme.DualLayerBorderBrush
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.PrimaryCore
import com.cybernexus.ai.ui.theme.SubsurfaceCanvas
import com.cybernexus.ai.ui.theme.TextMutedTelemetry
import com.cybernexus.ai.ui.theme.TextPrimaryIcy
import kotlin.math.cos
import kotlin.math.sin

/**
 * Cryptographic Key Lifecycle & Quantum HSM Cluster Manager Screen — Stitch Parity ('cryptographic_key_lifecycle_hsm_manager')
 * Features an interactive 3D rotating cylinder safe lock with tumbler pins, 3D holographic security seal,
 * 256-bit entropy meter, telemetry ribbons, and multi-tier cryptographic key lifecycle table.
 */
@Composable
fun CryptographicKeyLifecycleScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier,
    vaultKeyManager: VaultKeyManager? = null,
    auditVaultRepository: AuditVaultRepository? = null
) {
    val coroutineScope = rememberCoroutineScope()
    var cylinderRotation by remember { mutableFloatStateOf(0f) }
    var isZeroized by remember { mutableStateOf(false) }
    var isRotatingKeys by remember { mutableStateOf(false) }

    val animatedCylinderAngle by animateFloatAsState(
        targetValue = cylinderRotation,
        animationSpec = tween(200, easing = LinearEasing),
        label = "cylinder_rot"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 24.dp, backgroundColor = BaseVoid)
    ) {
        GlassTopBar(
            title = "Key Lifecycle HSM",
            subtitle = if (isZeroized) "ZEROIZED // MEMORY WIPED" else "FIPS 140-3 LEVEL 4 // RE-RATIFIED",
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
            // 1. CONTEXT & HEADER BAR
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
                        text = "HARDWARE SECURITY MODULE // HSM-CLUSTER-EU01 & US04",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = ElectricCyan,
                        letterSpacing = 1.sp,
                        modifier = Modifier.weight(1f)
                    )
                    GlassChip(
                        label = "FIPS 140-3 LVL 4",
                        selected = true,
                        accentColor = ElectricCyan
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Cryptographic Key Lifecycle & Quantum HSM Cluster",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryIcy,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "QUANTUM TRNG ENTROPY: 99.994%",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = CyberSuccess
                    )
                    Text(
                        text = "SUITE: KYBER-1024 / DILITHIUM-5",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = AiViolet
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Master Action Controls Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    KeyActionButton(
                        label = if (isRotatingKeys) "ROTATING..." else "ROTATE KEYS",
                        color = ElectricCyan,
                        onClick = {
                            isRotatingKeys = true
                            cylinderRotation += 90f
                            coroutineScope.launch {
                                vaultKeyManager?.generateFreshPassphrase()
                                auditVaultRepository?.logEvent(
                                    eventType = AuditEventType.INTEGRITY_ATTESTATION,
                                    title = "Cryptographic Key Rotated",
                                    description = "Master DEK rotation triggered via Cryptographic Key Lifecycle Console",
                                    severity = "INFO",
                                    actionTaken = "ROTATE"
                                )
                                isRotatingKeys = false
                            }
                        },
                        modifier = Modifier.weight(1.1f)
                    )
                    KeyActionButton(
                        label = "PKCS#11 MANIFEST",
                        color = PrimaryCore,
                        onClick = { cylinderRotation += 45f },
                        modifier = Modifier.weight(1.2f)
                    )
                    KeyActionButton(
                        label = if (isZeroized) "ZEROIZED" else "ZEROIZE HSM",
                        color = CyberError,
                        onClick = {
                            isZeroized = !isZeroized
                            if (isZeroized) {
                                coroutineScope.launch {
                                    vaultKeyManager?.generateFreshPassphrase()
                                    auditVaultRepository?.recoverVault()
                                    auditVaultRepository?.logEvent(
                                        eventType = AuditEventType.VAULT_RECOVERY,
                                        title = "HSM Zeroized",
                                        description = "Emergency HSM zeroization and memory wipe executed",
                                        severity = "CRITICAL",
                                        actionTaken = "ZEROIZE"
                                    )
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ==========================================
            // 2. INTERACTIVE 3D KEY-VAULT CYLINDER LOCK
            // ==========================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(SubsurfaceCanvas)
                    .cyberSpecularHighlight(cornerRadius = 20.dp)
                    .border(1.dp, DualLayerBorderBrush, RoundedCornerShape(20.dp))
                    .cyberMicroBrackets(bracketColor = ElectricCyan)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            cylinderRotation += dragAmount.x * 0.5f
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f

                    // Outer cylinder safe rim
                    drawCircle(
                        color = ElectricCyan.copy(alpha = 0.2f),
                        radius = 110.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = PrimaryCore.copy(alpha = 0.45f),
                        radius = 95.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(width = 3.dp.toPx())
                    )
                    drawCircle(
                        color = BaseVoid,
                        radius = 75.dp.toPx(),
                        center = Offset(cx, cy)
                    )

                    // Draw rotating cylinder dial notches and tumbler pins
                    for (deg in 0 until 360 step 30) {
                        val angleRad = Math.toRadians((deg + animatedCylinderAngle).toDouble())
                        val outerX = cx + (cos(angleRad) * 92.dp.toPx()).toFloat()
                        val outerY = cy + (sin(angleRad) * 92.dp.toPx()).toFloat()
                        val innerX = cx + (cos(angleRad) * 80.dp.toPx()).toFloat()
                        val innerY = cy + (sin(angleRad) * 80.dp.toPx()).toFloat()

                        drawLine(
                            color = if (deg % 90 == 0) ElectricCyan else AiViolet.copy(alpha = 0.6f),
                            start = Offset(innerX, innerY),
                            end = Offset(outerX, outerY),
                            strokeWidth = if (deg % 90 == 0) 3.dp.toPx() else 1.5.dp.toPx()
                        )
                    }

                    // Inner Core Dial
                    drawCircle(
                        color = AiViolet.copy(alpha = 0.3f),
                        radius = 45.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = if (isZeroized) CyberError else ElectricCyan,
                        radius = 45.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🔒",
                        fontSize = 24.sp
                    )
                    Text(
                        text = if (isZeroized) "ZEROED" else "${(animatedCylinderAngle % 360).toInt()}°",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = if (isZeroized) CyberError else ElectricCyan
                    )
                }

                // Overlay hints
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(BaseVoid.copy(alpha = 0.88f))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "DRAG TO ROTATE HSM CYLINDER TUMBLER",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TextMutedTelemetry
                    )
                    Text(
                        text = "FIPS SEAL: INTACT",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = CyberSuccess
                    )
                }
            }

            // ==========================================
            // 3. TELEMETRY METRICS RIBBON
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HsmMetricPill("TOTAL KEYS", "842,910", ElectricCyan, Modifier.weight(1f))
                HsmMetricPill("VELOCITY", "24h Cycle", AiViolet, Modifier.weight(1f))
                HsmMetricPill("UTILIZATION", "42.1%", CyberSuccess, Modifier.weight(1f))
            }

            // ==========================================
            // 4. FROSTED GLASS KEY TABLE
            // ==========================================
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ACTIVE ENCLAVE MANAGED KEYS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = TextMutedTelemetry,
                    letterSpacing = 1.sp
                )

                val managedKeys = listOf(
                    Triple("KEY-FIPS-001 // Kyber-1024", "Ephemeral Session • 256-bit Entropy • Slot 0", CyberSuccess),
                    Triple("KEY-FIPS-002 // Dilithium-5", "Device Root Attestation • Sealed in Titan M2", ElectricCyan),
                    Triple("KEY-FIPS-003 // AES-256-GCM", "Audit Vault SQLCipher • Auto-Ratcheting", AiViolet),
                    Triple("KEY-FIPS-004 // SPHINCS+", "Stateless Backup Signature • Standby", PrimaryCore)
                )

                managedKeys.forEach { (name, details, color) ->
                    GlassPanel(
                        modifier = Modifier.fillMaxWidth(),
                        style = GlassPanelStyle.Recessed,
                        cornerRadius = 12.dp,
                        accentColor = color,
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = name,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimaryIcy,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = details,
                                    fontSize = 10.sp,
                                    color = TextMutedTelemetry
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun KeyActionButton(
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
private fun HsmMetricPill(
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
            Text(text = value, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = color, maxLines = 1)
        }
    }
}
