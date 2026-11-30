package com.cybernexus.ai.ui.screens

import androidx.compose.animation.core.LinearEasing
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
import com.cybernexus.ai.ui.theme.CyberError
import com.cybernexus.ai.ui.theme.CyberNavyDeep
import com.cybernexus.ai.ui.theme.CyberSuccess
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.TextPrimary
import com.cybernexus.ai.ui.theme.TextPrimaryIcy
import com.cybernexus.ai.ui.theme.TextSecondary
import kotlinx.coroutines.launch

/**
 * Global Mesh Satellite Topology Screen.
 * Authority: `global_mesh_satellite_topology/code.html` + `screen.png`.
 * Real 3D Crystal Glassmorphism, 3D Earth Constellation Hub, LEO ISL laser links,
 * QKD quantum key distribution bitrate, and ground station synchronization.
 */
@Composable
fun GlobalMeshTopologyScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier,
    auditVaultRepository: AuditVaultRepository? = null
) {
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val infiniteTransition = rememberInfiniteTransition(label = "orbit_spin")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 24.dp, backgroundColor = BaseVoid)
    ) {
        GlassTopBar(
            title = "Global Mesh Topology",
            subtitle = "LEO-Constellation-Nexus-7 // QKD-Bus-v4",
            onBackClick = { navigator.popBackStack() },
            actions = {
                GlassChip(
                    label = "ENTANGLED 99.99%",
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
            // Hero 3D Earth Satellite Constellation Stage
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Elevated,
                hasMicroBrackets = true
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "ORBITAL QUANTUM KEY DISTRIBUTION MESH",
                        color = TextPrimaryIcy,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "84 LEO SATELLITES // 248 LASER INTERLINKS // KYBER-1024 ATTESTED",
                        color = ElectricCyan,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.5.sp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3D Earth Hero with Orbital Vector Ring
                    Box(
                        modifier = Modifier
                            .size(200.dp)
                            .clip(CircleShape)
                            .background(CyberNavyDeep)
                            .border(1.dp, ElectricCyan.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.cinematic_3d_earth),
                            contentDescription = "3D Global Mesh Earth",
                            modifier = Modifier.size(150.dp),
                            contentScale = ContentScale.Fit
                        )

                        // Orbital Satellite Nodes Ring
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationZ = orbitAngle }
                                .border(1.dp, AiViolet.copy(alpha = 0.3f), CircleShape)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Tactical Action Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassButton(
                            text = "LASER REALIGN",
                            onClick = {
                                statusMessage = "Laser Re-Alignment synchronized across 84 orbital nodes."
                            },
                            modifier = Modifier.weight(1f),
                            variant = GlassButtonVariant.Primary,
                            accentColor = ElectricCyan
                        )

                        GlassButton(
                            text = "AIR-GAP ISOLATE",
                            onClick = {
                                statusMessage = "Air-gap isolation engaged for orbital ground downlink."
                                coroutineScope.launch {
                                    auditVaultRepository?.logEvent(
                                        eventType = AuditEventType.AIR_GAPPED_MODE_TOGGLE,
                                        title = "ORBITAL_AIRGAP_TRIGGERED",
                                        description = "Satellite mesh downlink severed by operator command."
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f),
                            variant = GlassButtonVariant.Danger,
                            accentColor = CyberError
                        )
                    }

                    statusMessage?.let { msg ->
                        Spacer(modifier = Modifier.height(10.dp))
                        GlassPanel(
                            modifier = Modifier.fillMaxWidth(),
                            style = GlassPanelStyle.Recessed,
                            accentColor = CyberSuccess,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(text = msg, color = CyberSuccess, fontSize = 11.sp)
                        }
                    }
                }
            }

            // 4 Telemetry Metrics
            val metrics = listOf(
                Pair("MESH THROUGHPUT", "184.6 Tbps") to "0 drops recorded (100% capacity)",
                Pair("LEO CONSTELLATION", "84 / 84 Nodes") to "100% Interlock Ring-0",
                Pair("QUANTUM QKD RATE", "42.8 Mbps") to "Bell-State Entangled Pairs",
                Pair("TRANSIT LATENCY", "18.4 ms") to "-64% vs Terrestrial Fiber"
            )

            metrics.chunked(2).forEach { rowMetrics ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowMetrics.forEach { (meta, desc) ->
                        GlassCard(
                            modifier = Modifier.weight(1f),
                            elevation = GlassElevation.Standard,
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = meta.first,
                                    color = ElectricCyan,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = meta.second,
                                    color = TextPrimaryIcy,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = desc, color = TextSecondary, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }

            // Ground Hubs List
            val hubs = listOf(
                Triple("SVALBARD STATION", "82.5° N // 4.2 Tbps Downlink", "SYNCED"),
                Triple("GUAM RELAY", "13.4° N // 2.8 Tbps Downlink", "SYNCED"),
                Triple("ASCENSION ISLAND", "7.9° S // 3.1 Tbps Downlink", "SYNCED"),
                Triple("TOKYO DEFENSE GATEWAY", "35.6° N // 5.6 Tbps Downlink", "SYNCED")
            )

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Standard,
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "GROUND SYNCHRONIZATION HUBS",
                        color = TextPrimaryIcy,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )

                    hubs.forEach { (hubName, hubDetail, hubStatus) ->
                        GlassPanel(
                            modifier = Modifier.fillMaxWidth(),
                            style = GlassPanelStyle.Recessed,
                            cornerRadius = 8.dp,
                            accentColor = CyberSuccess,
                            contentPadding = PaddingValues(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = hubName, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    Text(text = hubDetail, color = TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                }
                                GlassChip(
                                    label = hubStatus,
                                    selected = true,
                                    accentColor = CyberSuccess,
                                    leadingDot = true
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
