package com.cybernexus.ai.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.TextMutedTelemetry
import com.cybernexus.ai.ui.theme.TextPrimaryIcy
import com.cybernexus.ai.ui.theme.TextSecondary
import kotlinx.coroutines.launch

/**
 * Field Tablet Console Screen — Executive Field Ops Authority.
 * Authority: `executive_field_tablet_console_1` & `_2/code.html` + `screen.png`.
 * Real 3D Crystal Glassmorphism, Starlink Defense Mesh, 3D Shield Attestation stage,
 * rapid containment override, regional RF radar nodes, and hardware enclave telemetry.
 */
@Composable
fun FieldTabletConsoleScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier,
    auditVaultRepository: AuditVaultRepository? = null
) {
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    var isAirgapActive by remember { mutableStateOf(false) }
    var isPerimeterLocked by remember { mutableStateOf(true) }
    var actionNotice by remember { mutableStateOf<String?>(null) }

    val infiniteTransition = rememberInfiniteTransition(label = "field_radar_spin")
    val radarAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_angle"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 16.dp, backgroundColor = BaseVoid)
    ) {
        GlassTopBar(
            title = "Field Tablet Console",
            subtitle = "Starlink Tactical Defense Mesh // Titan-07",
            onBackClick = { navigator.popBackStack() },
            actions = {
                GlassChip(
                    label = if (isAirgapActive) "AIRGAP ENGAGED" else "STARLINK 14MS",
                    selected = true,
                    leadingDot = true,
                    accentColor = if (isAirgapActive) CyberError else ElectricCyan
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
            // Top Status Ribbon
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Standard
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "HARDWARE ENCLAVE",
                            color = TextSecondary,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
                        )
                        Text(
                            text = "TITANIUM YUBI-KEY: SEALED",
                            color = ElectricCyan,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    GlassButton(
                        text = if (isAirgapActive) "DISENGAGE" else "DEFCON 2 OVERRIDE",
                        onClick = {
                            isAirgapActive = !isAirgapActive
                            actionNotice = if (isAirgapActive) "Rapid Containment Armed: Local radio severed." else "Local radio reconnected."
                            coroutineScope.launch {
                                auditVaultRepository?.logEvent(
                                    eventType = AuditEventType.AIR_GAPPED_MODE_TOGGLE,
                                    title = if (isAirgapActive) "FIELD_AIRGAP_SEVERED" else "FIELD_AIRGAP_RESTORED",
                                    description = "Field Operator triggered rapid containment toggle on Titan-07 node."
                                )
                            }
                        },
                        variant = GlassButtonVariant.Danger,
                        accentColor = CyberError,
                        modifier = Modifier.width(172.dp)
                    )
                }
            }

            // Central 3D Tactical Shield Radar Stage
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Elevated,
                hasMicroBrackets = true
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "REGIONAL AIR-GAP DEFENSE MATRIX",
                        color = TextPrimaryIcy,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "GEO: 37.7749° N, 122.4194° W // CIPHER: KYBER-1024 PQC-L5",
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3D Shield Hero with Rotating Radar Overlay
                    Box(
                        modifier = Modifier
                            .size(200.dp)
                            .clip(CircleShape)
                            .background(CyberNavyDeep)
                            .border(1.dp, ElectricCyan.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.cinematic_3d_shield),
                            contentDescription = "Tactical Shield",
                            modifier = Modifier.size(150.dp),
                            contentScale = ContentScale.Fit
                        )

                        // Radar sweep line overlay
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationZ = radarAngle }
                                .border(1.dp, ElectricCyan.copy(alpha = 0.15f), CircleShape)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CyberMiniBadge(text = "CRYPTO-BARRIER ACTIVE", color = ElectricCyan)
                        CyberMiniBadge(text = "100% INTEGRITY", color = CyberSuccess)
                    }
                }
            }

            // Tactical Field Nodes
            val fieldNodes = listOf(
                Triple("QUARANTINE_SECTOR_09", "HOST: 192.168.4.112 [ISOLATED]", CyberError),
                Triple("ORBITAL UPLINK #44", "DOWNLINK: 840 MB/s FIXED", ElectricCyan),
                Triple("DRONE PERIMETER ECHO", "PATROLLING // 82% BATT", AiViolet)
            )

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Standard
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "FIELD SENSOR & TELEMETRY NODES",
                        color = TextPrimaryIcy,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )

                    fieldNodes.forEach { (nodeName, nodeDetail, color) ->
                        GlassPanel(
                            style = GlassPanelStyle.Recessed,
                            cornerRadius = 8.dp,
                            accentColor = color
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = nodeName, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(text = nodeDetail, color = TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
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
            }

            // Tactical Toggles
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Standard
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "FIELD ISOLATION CONTROLS",
                        color = TextPrimaryIcy,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )

                    GlassPanel(
                        style = GlassPanelStyle.Recessed,
                        cornerRadius = 10.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Autonomous Perimeter Lock", color = TextPrimaryIcy, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text(text = "Rejects unauthorized Bluetooth/NFC beacons", color = TextMutedTelemetry, fontSize = 10.sp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            GlassSwitch(
                                checked = isPerimeterLocked,
                                onCheckedChange = { isPerimeterLocked = it },
                                contentDescription = "Autonomous Perimeter Lock"
                            )
                        }
                    }
                }
            }

            actionNotice?.let { notice ->
                GlassPanel(
                    style = GlassPanelStyle.Recessed,
                    cornerRadius = 10.dp,
                    accentColor = CyberSuccess
                ) {
                    Text(
                        text = notice,
                        color = CyberSuccess,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
