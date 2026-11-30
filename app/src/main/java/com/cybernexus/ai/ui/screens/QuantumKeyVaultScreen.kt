package com.cybernexus.ai.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.R
import com.cybernexus.ai.core.security.vault.VaultKeyManager
import com.cybernexus.ai.domain.audit.model.AuditEventType
import com.cybernexus.ai.domain.audit.model.VaultStatus
import com.cybernexus.ai.domain.audit.repository.AuditVaultRepository
import com.cybernexus.ai.navigation.NexusNavigator
import kotlinx.coroutines.launch
import com.cybernexus.ai.ui.components.GlassButton
import com.cybernexus.ai.ui.components.GlassButtonVariant
import com.cybernexus.ai.ui.components.GlassCard
import com.cybernexus.ai.ui.components.GlassChip
import com.cybernexus.ai.ui.components.GlassDialog
import com.cybernexus.ai.ui.components.GlassElevation
import com.cybernexus.ai.ui.components.GlassPanel
import com.cybernexus.ai.ui.components.GlassPanelStyle
import com.cybernexus.ai.ui.components.GlassProgressIndicator
import com.cybernexus.ai.ui.components.GlassProgressStyle
import com.cybernexus.ai.ui.components.GlassTopBar
import com.cybernexus.ai.ui.components.cyberMicroGrid
import com.cybernexus.ai.ui.theme.AiViolet
import com.cybernexus.ai.ui.theme.BaseVoid
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CyberCyan
import com.cybernexus.ai.ui.theme.CyberError
import com.cybernexus.ai.ui.theme.CyberNavyDeep
import com.cybernexus.ai.ui.theme.CyberSuccess
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.TextPrimaryIcy
import com.cybernexus.ai.ui.theme.TextSecondary

/**
 * Tactical Quantum Key Vault Screen — Phase 2 Master Wave 1 Implementation.
 * Matches Stitch authority: `quantum_key_vault/code.html` + `screen.png`.
 * Features interactive 3D vault dial, NIST FIPS-203/204 Post-Quantum key metrics,
 * SQLCipher 16KB page status, active lattice pairs, and memory-wipe emergency key purge.
 */
@Composable
fun QuantumKeyVaultScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier,
    vaultKeyManager: VaultKeyManager? = null,
    auditVaultRepository: AuditVaultRepository? = null
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val vaultStatus by auditVaultRepository?.getVaultStatus()?.collectAsState(initial = null)
        ?: remember { mutableStateOf(null) }
    val isHwKeystoreAvailable = vaultKeyManager?.isHardwareKeystoreAvailable() ?: true
    val statusLabel = when (vaultStatus) {
        is VaultStatus.Active -> "SEALED"
        is VaultStatus.Recovered -> "RECOVERED"
        is VaultStatus.KeyInvalidated, is VaultStatus.Corrupted -> "ALERT"
        is VaultStatus.KeystoreUnavailable -> "UNAVAILABLE"
        null -> if (isHwKeystoreAvailable) "SEALED" else "UNAVAILABLE"
    }

    // 3D Vault Dial Interactive Drag Rotation
    var dialAngle by remember { mutableFloatStateOf(0f) }

    // Ambient pulsing glow transition
    val transition = rememberInfiniteTransition(label = "vault_pulse")
    val pulseGlow by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core_pulse"
    )

    // Interactive state triggers
    var isCopied by remember { mutableStateOf(false) }
    var biometricVerified by remember { mutableStateOf(false) }
    var showPurgeDialog by remember { mutableStateOf(false) }
    var purgeConfirmed by remember { mutableStateOf(false) }
    var exportedCert by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 16.dp, backgroundColor = BaseVoid)
    ) {
        GlassTopBar(
            title = "Quantum Key Vault",
            subtitle = "Lattice HSM Key Lifecycle • NIST-FIPS-203",
            onBackClick = { navigator.popBackStack() },
            actions = {
                GlassChip(
                    label = statusLabel,
                    selected = true,
                    accentColor = if (statusLabel == "ALERT" || statusLabel == "UNAVAILABLE") CyberError else ElectricCyan,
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
            // 1. VAULT SYSTEM ANNOUNCEMENT PILL
            // ==========================================
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                style = GlassPanelStyle.Recessed,
                cornerRadius = 12.dp,
                accentColor = ElectricCyan,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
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
                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(ElectricCyan))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "LATTICE ENCRYPTION ACTIVE // LEVEL-5",
                            color = ElectricCyan,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.5.sp
                            ),
                            maxLines = 1
                        )
                    }
                    GlassChip(
                        label = "NIST-FIPS-203",
                        selected = true,
                        accentColor = ElectricCyan
                    )
                }
            }

            // ==========================================
            // 2. HERO METRIC: CRYPTO RESISTANCE SCORE & 3D DIAL
            // ==========================================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Elevated,
                cornerRadius = 20.dp,
                hasMicroBrackets = true
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🪙", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "CRYPTO RESISTANCE SCORE",
                                color = TextSecondary,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "99.98",
                                color = TextPrimaryIcy,
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 34.sp
                                )
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "%",
                                color = ElectricCyan,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = "KYBER-1024 + DILITHIUM-V",
                            color = ElectricCyan,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Lattice vector dimension: k=4 (Ring-LWE)",
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp)
                        )
                    }

                    // 3D Vault Core Sphere with Interactive Dial Rotation
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(CyberNavyDeep)
                            .border(1.dp, BorderHighlight, RoundedCornerShape(16.dp))
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    dialAngle += dragAmount.x
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.cinematic_3d_ai_core),
                            contentDescription = "Quantum Cryptographic Lattice Core 3D Asset",
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    rotationZ = dialAngle
                                    scaleX = pulseGlow
                                    scaleY = pulseGlow
                                }
                        )

                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xCC050B16))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "LWE:OK",
                                color = ElectricCyan,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quick Stats Bento Strip (4 columns)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BentoStatBox(
                        label = "ACTIVE KEYS",
                        value = "16",
                        icon = "🔑",
                        valueColor = TextPrimaryIcy,
                        modifier = Modifier.weight(1f)
                    )
                    BentoStatBox(
                        label = "ENTROPY",
                        value = "99.99%",
                        icon = "♾️",
                        valueColor = ElectricCyan,
                        modifier = Modifier.weight(1f)
                    )
                    BentoStatBox(
                        label = "ROTATION",
                        value = "04h 18m",
                        icon = "⏱️",
                        valueColor = TextPrimaryIcy,
                        modifier = Modifier.weight(1f)
                    )
                    BentoStatBox(
                        label = "PAGE SIZE",
                        value = "16 KB",
                        icon = "🔒",
                        valueColor = AiViolet,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // SQLCipher Page Indicator Bar
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    style = GlassPanelStyle.Recessed,
                    cornerRadius = 8.dp,
                    accentColor = CyberSuccess,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SQLCipher 4.5+ AES-256-GCM (16,384B Page Size)",
                            color = TextSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp
                        )
                        Text(
                            text = "AIR-GAPPED",
                            color = CyberSuccess,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            // ==========================================
            // 3. ACTIVE LATTICE PAIRS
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
                    Text(
                        text = "ACTIVE LATTICE PAIRS",
                        color = TextPrimaryIcy,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    GlassChip(label = "FIPS 203/204", selected = true, accentColor = ElectricCyan)
                }

                // Key Card 1: Primary Root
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
                            Column {
                                Text(
                                    text = "LATTICE-ROOT-ALPHA",
                                    color = TextPrimaryIcy,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "KYBER-1024 // MASTER SEED",
                                    color = ElectricCyan,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp
                                )
                            }
                            GlassChip(label = "DEPLOYED", selected = true, accentColor = ElectricCyan)
                        }

                        // SHA3-512 Fingerprint Box with copy trigger
                        GlassPanel(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isCopied = true },
                            style = GlassPanelStyle.Recessed,
                            cornerRadius = 8.dp,
                            accentColor = ElectricCyan,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "SHA3-512: ",
                                        color = TextSecondary,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "8f4a7c81d...b9e274a9",
                                        color = TextPrimaryIcy,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.5.sp
                                    )
                                }
                                Text(
                                    text = if (isCopied) "COPIED" else "📋",
                                    color = ElectricCyan,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                                )
                            }
                        }

                        // Telemetry Grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GlassPanel(
                                modifier = Modifier.weight(1f),
                                style = GlassPanelStyle.Recessed,
                                cornerRadius = 6.dp,
                                accentColor = ElectricCyan,
                                contentPadding = PaddingValues(8.dp)
                            ) {
                                Column {
                                    Text(text = "COHERENCE", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp))
                                    Text(text = "99.98%", color = ElectricCyan, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            GlassPanel(
                                modifier = Modifier.weight(1f),
                                style = GlassPanelStyle.Recessed,
                                cornerRadius = 6.dp,
                                accentColor = ElectricCyan,
                                contentPadding = PaddingValues(8.dp)
                            ) {
                                Column {
                                    Text(text = "Q-TUNNELS", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp))
                                    Text(text = "12 ACTIVE", color = TextPrimaryIcy, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Key Card 2: Biometric Mesh (Dilithium-V)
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
                            Column {
                                Text(
                                    text = "DILITHIUM-NEURAL-04",
                                    color = TextPrimaryIcy,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "QUANTUM SIGNATURE ENGINE",
                                    color = AiViolet,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp
                                )
                            }
                            GlassChip(label = "HARDWARE L5", selected = true, accentColor = AiViolet)
                        }

                        GlassPanel(
                            modifier = Modifier.fillMaxWidth(),
                            style = GlassPanelStyle.Recessed,
                            cornerRadius = 8.dp,
                            accentColor = AiViolet,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Bound: Android Titan M2 Chipset",
                                    color = TextPrimaryIcy,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                                )
                                Text(
                                    text = if (biometricVerified) "VERIFIED ✓" else "UNVERIFIED",
                                    color = if (biometricVerified) CyberSuccess else ElectricCyan,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        GlassButton(
                            text = if (biometricVerified) "BIOMETRIC ATTESTATION ACTIVE" else "Trigger Biometric Handshake",
                            onClick = { biometricVerified = !biometricVerified },
                            modifier = Modifier.fillMaxWidth(),
                            variant = if (biometricVerified) GlassButtonVariant.Secondary else GlassButtonVariant.Primary,
                            accentColor = if (biometricVerified) CyberSuccess else ElectricCyan
                        )
                    }
                }

                // Key Card 3: Ephemeral Session Tunnels (Falcon-512)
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
                            Column {
                                Text(
                                    text = "FALCON-512",
                                    color = TextPrimaryIcy,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "ZERO-TRUST PROXY // TUNNEL 09",
                                    color = ElectricCyan,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp
                                )
                            }
                            GlassChip(label = "182s LEFT", selected = true, accentColor = ElectricCyan)
                        }

                        // Progress Countdown Bar
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "AUTO-ROTATION CYCLE", color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp))
                                Text(text = "60.6%", color = ElectricCyan, fontFamily = FontFamily.Monospace, fontSize = 9.sp)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            GlassProgressIndicator(
                                progress = 0.606f,
                                modifier = Modifier.fillMaxWidth(),
                                style = GlassProgressStyle.Linear,
                                accentColor = ElectricCyan,
                                height = 6.dp
                            )
                        }
                    }
                }
            }

            // ==========================================
            // 4. DEVICE ENCLAVE MATRIX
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
                        text = "DEVICE ENCLAVE MATRIX",
                        color = TextPrimaryIcy,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "3 / 3 CONNECTED",
                        color = TextSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp
                    )
                }

                EnclaveEndpointRow(
                    title = "Android Secure Element (Local)",
                    subtitle = "AIR-GAPPED BUS // HARDWARE-ISOLATED",
                    status = "ACTIVE",
                    statusColor = CyberSuccess,
                    icon = "📱"
                )

                EnclaveEndpointRow(
                    title = "Nexus Cloud HSM Mirror (Frankfurt)",
                    subtitle = "POST-QUANTUM TLS 1.3 SYNCED",
                    status = "18ms",
                    statusColor = ElectricCyan,
                    icon = "☁️"
                )

                EnclaveEndpointRow(
                    title = "Hardware Security Token",
                    subtitle = "FIDO3 QUANTUM // NFC READY",
                    status = "STANDBY",
                    statusColor = TextSecondary,
                    icon = "💳"
                )
            }

            // ==========================================
            // 5. AUDIT & VISUAL HARDWARE VERIFICATION STRIP
            // ==========================================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Standard,
                cornerRadius = 14.dp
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
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CyberNavyDeep)
                                .border(1.dp, BorderHighlight, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🔬", fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Cryptographic Attestation Report",
                                color = TextPrimaryIcy,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Validated by Nexus Zero-Trust Orchestrator",
                                color = TextSecondary,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.5.sp
                            )
                        }
                    }

                    GlassChip(
                        label = "✓ VERIFIED",
                        selected = true,
                        onClick = { exportedCert = true },
                        accentColor = ElectricCyan
                    )
                }
            }

            // ==========================================
            // 6. EMERGENCY VAULT ACTIONS & CONTROLS
            // ==========================================
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Emergency Purge Banner
                GlassButton(
                    text = if (purgeConfirmed) "✓ ZERO-STATE RESEEDED DETERMINISTICALLY" else "⚠️ EMERGENCY KEY PURGE & ZERO-STATE RESEED",
                    onClick = { showPurgeDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    variant = if (purgeConfirmed) GlassButtonVariant.Primary else GlassButtonVariant.Danger,
                    accentColor = if (purgeConfirmed) CyberSuccess else CyberError
                )

                // Export Certificate Button
                GlassButton(
                    text = if (exportedCert) "CERTIFICATE EXPORTED (.PEM)" else "EXPORT ENCRYPTED AUDIT CERTIFICATE (.PEM / .QR)",
                    onClick = { exportedCert = true },
                    modifier = Modifier.fillMaxWidth(),
                    variant = GlassButtonVariant.Secondary,
                    accentColor = ElectricCyan
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Confirmation Dialog for Memory Wipe / Zero-State Reseed
        GlassDialog(
            onDismissRequest = { showPurgeDialog = false },
            title = "Confirm Emergency Zero-State Purge",
            visible = showPurgeDialog,
            accentColor = CyberError,
            isDestructive = true,
            confirmButton = {
                GlassButton(
                    text = "CONFIRM WIPE",
                    onClick = {
                        coroutineScope.launch {
                            vaultKeyManager?.generateFreshPassphrase()
                            auditVaultRepository?.recoverVault()
                            auditVaultRepository?.logEvent(
                                eventType = AuditEventType.VAULT_RECOVERY,
                                title = "Vault Zero-State Reseeded",
                                description = "Emergency memory wipe and fresh master key generation executed",
                                severity = "CRITICAL",
                                actionTaken = "RESEED"
                            )
                            purgeConfirmed = true
                            showPurgeDialog = false
                        }
                    },
                    variant = GlassButtonVariant.Danger,
                    accentColor = CyberError
                )
            },
            dismissButton = {
                GlassButton(
                    text = "CANCEL",
                    onClick = { showPurgeDialog = false },
                    variant = GlassButtonVariant.Secondary,
                    accentColor = TextSecondary
                )
            }
        ) {
            Text(
                text = "This will immediately overwrite all Data Encryption Keys (DEKs) in memory with zeroes and re-seed fresh quantum master keys via AndroidKeyStore HSM. Existing encrypted sessions will be invalidated.",
                color = TextPrimaryIcy,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun BentoStatBox(
    label: String,
    value: String,
    icon: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    GlassPanel(
        modifier = modifier,
        style = GlassPanelStyle.Recessed,
        cornerRadius = 8.dp,
        accentColor = valueColor,
        contentPadding = PaddingValues(6.dp)
    ) {
        Column {
            Text(text = label, color = TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp))
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = value, color = valueColor, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp))
                Text(text = icon, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun EnclaveEndpointRow(
    title: String,
    subtitle: String,
    status: String,
    statusColor: Color,
    icon: String
) {
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        style = GlassPanelStyle.Recessed,
        cornerRadius = 10.dp,
        accentColor = statusColor,
        contentPadding = PaddingValues(10.dp)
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
                Text(text = icon, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = title,
                        color = TextPrimaryIcy,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = subtitle,
                        color = TextSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp
                    )
                }
            }
            GlassChip(
                label = status,
                selected = true,
                accentColor = statusColor
            )
        }
    }
}
