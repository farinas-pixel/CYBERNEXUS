package com.cybernexus.ai.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.domain.privacy.model.PrivacySettings
import com.cybernexus.ai.domain.privacy.repository.PrivacyGuardianRepository
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.ui.components.CyberMiniBadge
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
import com.cybernexus.ai.ui.theme.CyberSuccess
import com.cybernexus.ai.ui.theme.DualLayerBorderBrush
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.PrimaryCore
import com.cybernexus.ai.ui.theme.SubsurfaceCanvas
import com.cybernexus.ai.ui.theme.TextMutedTelemetry
import com.cybernexus.ai.ui.theme.TextPrimaryIcy
import kotlinx.coroutines.launch

/**
 * Settings Zero-Trust Governance Screen — Stitch Parity ('settings_zero_trust_governance')
 * Features interactive 3D Titan M2 Enclave Chip model with live cryptographic pulse,
 * operator clearance pill, policy switches (Biometric Quantum Auth, Continuous Verification,
 * Autonomous Quarantine, Encrypted Memory Pinning), and Post-Quantum algorithm matrix (Kyber/Falcon/SPHINCS+),
 * preserving all defensive controls from PrivacyGuardianScreen.
 */
@Composable
fun ZeroTrustSettingsScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier,
    repository: PrivacyGuardianRepository? = null
) {
    val coroutineScope = rememberCoroutineScope()
    val repoSettings by repository?.settingsFlow?.collectAsState(initial = repository.getSettings())
        ?: remember { mutableStateOf(PrivacySettings()) }

    // Fallback local state if repository is null
    var localBiometricQuantumAuth by remember { mutableStateOf(true) }
    var localContinuousVerification by remember { mutableStateOf(true) }
    var localAutonomousQuarantine by remember { mutableStateOf(true) }
    var localEncryptedMemoryPinning by remember { mutableStateOf(true) }
    var localStrictlyLocalExecution by remember { mutableStateOf(true) }
    var localAuditVaultLogging by remember { mutableStateOf(true) }
    var localSelectedAlgorithm by remember { mutableStateOf("Kyber-1024") }

    val biometricQuantumAuth = if (repository != null) repoSettings.biometricQuantumAuth else localBiometricQuantumAuth
    val continuousVerification = if (repository != null) repoSettings.continuousVerification else localContinuousVerification
    val autonomousQuarantine = if (repository != null) repoSettings.autonomousQuarantine else localAutonomousQuarantine
    val encryptedMemoryPinning = if (repository != null) repoSettings.encryptedMemoryPinning else localEncryptedMemoryPinning
    val strictlyLocalExecution = if (repository != null) repoSettings.strictlyLocalExecution else localStrictlyLocalExecution
    val auditVaultLogging = if (repository != null) repoSettings.auditVaultLogging else localAuditVaultLogging
    val selectedAlgorithm = if (repository != null) repoSettings.selectedAlgorithm else localSelectedAlgorithm

    val onBiometricQuantumAuthChange: (Boolean) -> Unit = { enabled ->
        if (repository != null) coroutineScope.launch { repository.updateBiometricQuantumAuth(enabled) }
        else localBiometricQuantumAuth = enabled
    }
    val onContinuousVerificationChange: (Boolean) -> Unit = { enabled ->
        if (repository != null) coroutineScope.launch { repository.updateContinuousVerification(enabled) }
        else localContinuousVerification = enabled
    }
    val onAutonomousQuarantineChange: (Boolean) -> Unit = { enabled ->
        if (repository != null) coroutineScope.launch { repository.updateAutonomousQuarantine(enabled) }
        else localAutonomousQuarantine = enabled
    }
    val onEncryptedMemoryPinningChange: (Boolean) -> Unit = { enabled ->
        if (repository != null) coroutineScope.launch { repository.updateEncryptedMemoryPinning(enabled) }
        else localEncryptedMemoryPinning = enabled
    }
    val onStrictlyLocalExecutionChange: (Boolean) -> Unit = { enabled ->
        if (repository != null) coroutineScope.launch { repository.updateStrictlyLocalExecution(enabled) }
        else localStrictlyLocalExecution = enabled
    }
    val onAuditVaultLoggingChange: (Boolean) -> Unit = { enabled ->
        if (repository != null) coroutineScope.launch { repository.updateAuditVaultLogging(enabled) }
        else localAuditVaultLogging = enabled
    }
    val onAlgorithmSelect: (String) -> Unit = { algo ->
        if (repository != null) coroutineScope.launch { repository.updateSelectedAlgorithm(algo) }
        else localSelectedAlgorithm = algo
    }

    val infiniteTransition = rememberInfiniteTransition(label = "enclave_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 24.dp, backgroundColor = BaseVoid)
    ) {
        GlassTopBar(
            title = "Zero Trust Governance",
            subtitle = "TITAN M2 SEALED // LVL-5 CLEARANCE",
            onBackClick = { navigator.popBackStack() },
            statusBadge = {
                CyberMiniBadge(text = "ENCLAVE ARMED", color = ElectricCyan)
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ==========================================
            // 1. TOP IDENTITY & ENCLAVE ATTESTATION CARD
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SubsurfaceCanvas)
                                .border(1.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🛡️", fontSize = 22.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "SecOps Principal // Node-09",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = ElectricCyan
                            )
                            Text(
                                text = "DR. A. VANCE",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryIcy
                            )
                            Text(
                                text = "LVL-5 QUANTUM CLEARANCE",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = AiViolet,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        GlassChip(
                            label = "ENCLAVE ARMED",
                            selected = true,
                            leadingDot = true,
                            accentColor = ElectricCyan
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "256-BIT ENTROPY",
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TextMutedTelemetry
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Interactive 3D Titan M2 Enclave Chip Visual Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BaseVoid)
                        .border(1.dp, DualLayerBorderBrush, RoundedCornerShape(12.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f

                        // Draw chip circuit grid traces
                        for (i in -4..4) {
                            val x = cx + (i * 26.dp.toPx())
                            drawLine(
                                color = ElectricCyan.copy(alpha = 0.18f),
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        // Central Cryptographic Core Pulse
                        drawCircle(
                            color = ElectricCyan.copy(alpha = pulseAlpha * 0.4f),
                            radius = 36.dp.toPx(),
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            color = AiViolet.copy(alpha = 0.8f),
                            radius = 20.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "TITAN M2",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = TextPrimaryIcy
                        )
                        Text(
                            text = "CRYPTO PULSE ACTIVE",
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            color = ElectricCyan
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Attestation Pill
                GlassPanel(
                    style = GlassPanelStyle.Recessed,
                    cornerRadius = 8.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TITAN M2 // ATTESTED & SEALED",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TextPrimaryIcy
                        )
                        Text(
                            text = "0x9F4A...E882",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = ElectricCyan
                        )
                    }
                }
            }

            // ==========================================
            // 2. RAPID ZERO-TRUST GOVERNANCE SWITCHES
            // ==========================================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Elevated,
                hasMicroBrackets = true
            ) {
                Text(
                    text = "RAPID ZERO-TRUST DEFENSE POLICIES",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = ElectricCyan,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GovernanceSwitchRow(
                        title = "Biometric Quantum Auth",
                        subtitle = "Lattice-key pairing on hardware sensor touch",
                        checked = biometricQuantumAuth,
                        onCheckedChange = onBiometricQuantumAuthChange
                    )

                    GovernanceSwitchRow(
                        title = "Continuous Verification",
                        subtitle = "Strictness Score: 99.98% runtime enforcement",
                        checked = continuousVerification,
                        onCheckedChange = onContinuousVerificationChange
                    )

                    GovernanceSwitchRow(
                        title = "Autonomous Quarantine",
                        subtitle = "Instantly air-gap anomalies without human delay",
                        checked = autonomousQuarantine,
                        onCheckedChange = onAutonomousQuarantineChange,
                        accentColor = AiViolet
                    )

                    GovernanceSwitchRow(
                        title = "Encrypted Memory Pinning",
                        subtitle = "Zero unencrypted heap exposure across threads",
                        checked = encryptedMemoryPinning,
                        onCheckedChange = onEncryptedMemoryPinningChange
                    )

                    GovernanceSwitchRow(
                        title = "Strictly Local Execution",
                        subtitle = "Confidential data never crosses outbound network",
                        checked = strictlyLocalExecution,
                        onCheckedChange = onStrictlyLocalExecutionChange
                    )

                    GovernanceSwitchRow(
                        title = "Audit Vault SQLCipher Logging",
                        subtitle = "Append-only cryptographic audit trail in secure storage",
                        checked = auditVaultLogging,
                        onCheckedChange = onAuditVaultLoggingChange,
                        accentColor = AiViolet
                    )
                }
            }

            // ==========================================
            // 3. POST-QUANTUM CRYPTOGRAPHY LATTICE SELECTOR
            // ==========================================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Elevated,
                hasMicroBrackets = true,
                bracketColor = AiViolet
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "POST-QUANTUM CRYPTOGRAPHY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = TextPrimaryIcy,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "NIST LEVEL 5",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = PrimaryCore
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Kyber-1024", "Falcon-512", "SPHINCS+").forEach { algo ->
                        val isSelected = selectedAlgorithm == algo
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) ElectricCyan.copy(alpha = 0.2f) else SubsurfaceCanvas)
                                .border(
                                    1.dp,
                                    if (isSelected) ElectricCyan else BaseVoid.copy(alpha = 0.5f),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onAlgorithmSelect(algo) }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = algo,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (isSelected) ElectricCyan else TextPrimaryIcy
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isSelected) "ACTIVE ML-KEM" else "STANDBY",
                                    fontSize = 8.sp,
                                    color = if (isSelected) CyberSuccess else TextMutedTelemetry
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun GovernanceSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accentColor: Color = ElectricCyan
) {
    GlassPanel(
        style = GlassPanelStyle.Recessed,
        cornerRadius = 10.dp,
        accentColor = accentColor
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimaryIcy
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = TextMutedTelemetry
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            GlassSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                accentColor = accentColor,
                contentDescription = title
            )
        }
    }
}
