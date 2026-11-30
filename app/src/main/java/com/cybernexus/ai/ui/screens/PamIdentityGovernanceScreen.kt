package com.cybernexus.ai.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.R
import com.cybernexus.ai.domain.audit.model.AuditEventType
import com.cybernexus.ai.domain.audit.repository.AuditVaultRepository
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.ui.components.CyberMiniBadge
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
import com.cybernexus.ai.ui.theme.CyberError
import com.cybernexus.ai.ui.theme.CyberNavyDeep
import com.cybernexus.ai.ui.theme.CyberSuccess
import com.cybernexus.ai.ui.theme.CyberWarning
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.TextPrimaryIcy
import com.cybernexus.ai.ui.theme.TextSecondary
import kotlinx.coroutines.launch

/**
 * Zero-Trust PAM Identity Governance Console.
 * Authority: `zero_trust_pam_identity_governance` code.html + screen.png.
 * Real 3D Crystal Glassmorphism, 3D Shield Hero, JIT ephemeral elevation monitoring,
 * continuous keystroke biometric verification, and emergency session revocation.
 */
@Composable
fun PamIdentityGovernanceScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier,
    auditVaultRepository: AuditVaultRepository? = null
) {
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    var keystrokeEnabled by remember { mutableStateOf(true) }
    var merkleProofsEnabled by remember { mutableStateOf(true) }
    var stepUpBiometricsEnabled by remember { mutableStateOf(true) }
    var airGapCliEnabled by remember { mutableStateOf(true) }
    var allSessionsRevoked by remember { mutableStateOf(false) }
    var statusFeedback by remember { mutableStateOf<String?>(null) }

    val infiniteTransition = rememberInfiniteTransition(label = "pam_pulse")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.10f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pam_glow"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 16.dp, backgroundColor = BaseVoid)
    ) {
        GlassTopBar(
            title = "PAM Governance",
            subtitle = "Zero-Trust Privilege Management",
            onBackClick = { navigator.popBackStack() },
            actions = {
                GlassChip(
                    label = if (allSessionsRevoked) "SESSIONS ZEROIZED" else "JIT ENCLAVES: 3",
                    selected = true,
                    leadingDot = true,
                    accentColor = if (allSessionsRevoked) CyberWarning else ElectricCyan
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
            // Hero PAM Overview Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Elevated,
                hasMicroBrackets = true
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "EPHEMERAL PRIVILEGE // RING-0 JIT",
                                color = ElectricCyan,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Identity Enclave Posture",
                                color = TextPrimaryIcy,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        // 3D Shield Hero Thumbnail
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CyberNavyDeep)
                                .border(1.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.cinematic_3d_shield),
                                contentDescription = "PAM Shield",
                                modifier = Modifier
                                    .size(46.dp)
                                    .graphicsLayer {
                                        scaleX = pulseGlow
                                        scaleY = pulseGlow
                                    },
                                contentScale = ContentScale.Fit
                            )
                        }
                    }

                    // KPI Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        PamMetric(label = "RISK INDEX", value = "0.003 (Low)", color = CyberSuccess)
                        PamMetric(label = "MAX LEASE", value = "15m Ephemeral", color = ElectricCyan)
                        PamMetric(label = "ATTESTATION", value = "Dilithium-5", color = AiViolet)
                        PamMetric(label = "STATUS", value = if (allSessionsRevoked) "LOCKED" else "OPTIMAL", color = if (allSessionsRevoked) CyberWarning else CyberSuccess)
                    }
                }
            }

            // Active Privileged Sessions Deck
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Standard
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "ACTIVE PRIVILEGED SESSIONS",
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    )

                    if (allSessionsRevoked) {
                        GlassPanel(
                            style = GlassPanelStyle.Recessed,
                            cornerRadius = 8.dp,
                            accentColor = CyberWarning
                        ) {
                            Text(
                                text = "ALL EPHEMERAL SESSIONS TERMINATED & ZEROIZED",
                                color = CyberWarning,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        PamSessionItem(
                            user = "dr.chen@cybernexus",
                            target = "prod-k8s-master-01",
                            role = "15m Ring-0 Shell",
                            badgeText = "ACTIVE",
                            badgeColor = CyberSuccess
                        )

                        PamSessionItem(
                            user = "e.vance@cybernexus",
                            target = "vault-hsm-primary",
                            role = "Read-Only HSM Audit",
                            badgeText = "ACTIVE",
                            badgeColor = CyberSuccess
                        )

                        PamSessionItem(
                            user = "external-auditor-99",
                            target = "bastion-dmz-02",
                            role = "Read Audit Shell",
                            badgeText = "SUSPENDED",
                            badgeColor = CyberError
                        )
                    }
                }
            }

            // Zero-Trust Security Policies Switches
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Standard
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "ZERO-TRUST GOVERNANCE POLICIES",
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    )

                    PolicyToggleItem(
                        title = "Continuous Keystroke Dynamics",
                        subtitle = "ML cadence match on every syscall",
                        checked = keystrokeEnabled,
                        onCheckedChange = { keystrokeEnabled = it }
                    )

                    PolicyToggleItem(
                        title = "Strict Merkle Root Syscall Proofs",
                        subtitle = "Hardware hash chain verification",
                        checked = merkleProofsEnabled,
                        onCheckedChange = { merkleProofsEnabled = it }
                    )

                    PolicyToggleItem(
                        title = "Step-Up Biometric Attestation",
                        subtitle = "Dynamic challenge for critical nodes",
                        checked = stepUpBiometricsEnabled,
                        onCheckedChange = { stepUpBiometricsEnabled = it },
                        accentColor = AiViolet
                    )

                    PolicyToggleItem(
                        title = "Air-Gap Privileged CLI",
                        subtitle = "Sever external hops during elevation",
                        checked = airGapCliEnabled,
                        onCheckedChange = { airGapCliEnabled = it },
                        accentColor = AiViolet
                    )
                }
            }

            // Real-Time Syscall Terminal Stream
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Standard
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "REAL-TIME SYSCALL AUDIT STREAM",
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    )

                    GlassPanel(
                        style = GlassPanelStyle.Recessed,
                        cornerRadius = 8.dp
                    ) {
                        Text(
                            text = """
[14:52:01] JIT_GRANT: dr.chen@cybernexus granted 15m Ring-0 shell via FIDO2 #9842
[14:52:18] KEYSTROKE_VERIFY: Cadence matched e.vance profile (99.7% confidence)
[14:52:33] ANOMALY_BLOCKED: external-auditor-99 attempted unauthorized 'cat /etc/shadow'
[14:52:45] EPHEMERAL_PURGE: cert-k8s-sub-44 expired & zeroized across cluster
                            """.trimIndent(),
                            color = TextPrimaryIcy,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            // Emergency Revoke Action Button
            GlassButton(
                text = if (allSessionsRevoked) "RESTORE NORMAL PAM POSTURE" else "EMERGENCY REVOKE ALL SESSIONS",
                onClick = {
                    allSessionsRevoked = !allSessionsRevoked
                    statusFeedback = if (allSessionsRevoked) {
                        "Emergency revocation executed. 3 ephemeral sessions terminated."
                    } else {
                        "Governance sessions restored to standard JIT mode."
                    }
                    coroutineScope.launch {
                        auditVaultRepository?.logEvent(
                            eventType = AuditEventType.TAMPER_CHECK,
                            title = "EMERGENCY_REVOKE_SESSIONS",
                            description = "Emergency revocation of all active ephemeral PAM sessions triggered"
                        )
                    }
                },
                variant = if (allSessionsRevoked) GlassButtonVariant.Primary else GlassButtonVariant.Danger,
                accentColor = if (allSessionsRevoked) CyberSuccess else CyberError,
                showLaserSweep = !allSessionsRevoked
            )

            // Feedback Banner
            statusFeedback?.let { msg ->
                GlassPanel(
                    style = GlassPanelStyle.Recessed,
                    cornerRadius = 8.dp,
                    accentColor = CyberSuccess
                ) {
                    Text(
                        text = msg,
                        color = CyberSuccess,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PamMetric(label: String, value: String, color: Color) {
    Column {
        Text(
            text = label,
            color = TextSecondary,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
        Text(
            text = value,
            color = color,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun PamSessionItem(
    user: String,
    target: String,
    role: String,
    badgeText: String,
    badgeColor: Color
) {
    GlassPanel(
        style = GlassPanelStyle.Recessed,
        cornerRadius = 8.dp,
        accentColor = badgeColor
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user,
                    color = TextPrimaryIcy,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                )
                Text(
                    text = "$target • $role",
                    color = TextSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CyberMiniBadge(text = badgeText, color = badgeColor)
        }
    }
}

@Composable
private fun PolicyToggleItem(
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
                    color = TextPrimaryIcy,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                )
                Text(
                    text = subtitle,
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 10.sp
                    )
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
