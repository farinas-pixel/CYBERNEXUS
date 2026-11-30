package com.cybernexus.ai.ui.screens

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.R
import com.cybernexus.ai.data.model.SystemInfo
import com.cybernexus.ai.data.model.UserProfile
import com.cybernexus.ai.navigation.NavDestination
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.navigation.rememberNexusNavigator
import com.cybernexus.ai.ui.components.CyberFeatureCard
import com.cybernexus.ai.ui.components.CyberMiniBadge
import com.cybernexus.ai.ui.components.CyberTextButton
import com.cybernexus.ai.ui.components.GlassCard
import com.cybernexus.ai.ui.components.GlassChip
import com.cybernexus.ai.ui.components.GlassElevation
import com.cybernexus.ai.ui.components.GlassIconButton
import com.cybernexus.ai.ui.components.GlassPanel
import com.cybernexus.ai.ui.components.GlassPanelStyle
import com.cybernexus.ai.ui.components.GlassTopBar
import com.cybernexus.ai.ui.components.cyberMicroGrid
import com.cybernexus.ai.ui.components.cyberSpecularHighlight
import com.cybernexus.ai.ui.components.glassAmbientShadow
import com.cybernexus.ai.ui.components.glassInnerDepth
import com.cybernexus.ai.ui.theme.AiViolet
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CornerRadiusHero
import com.cybernexus.ai.ui.theme.CornerRadiusLarge
import com.cybernexus.ai.ui.theme.CornerRadiusMedium
import com.cybernexus.ai.ui.theme.CornerRadiusPill
import com.cybernexus.ai.ui.theme.CornerRadiusTelemetry
import com.cybernexus.ai.ui.theme.CrystalGlassBorder
import com.cybernexus.ai.ui.theme.CyberCyan
import com.cybernexus.ai.ui.theme.CyberElectricBlue
import com.cybernexus.ai.ui.theme.CyberError
import com.cybernexus.ai.ui.theme.CyberGlass
import com.cybernexus.ai.ui.theme.CyberGlassMotion
import com.cybernexus.ai.ui.theme.CyberNavyDeep
import com.cybernexus.ai.ui.theme.CyberSuccess
import com.cybernexus.ai.ui.theme.CyberViolet
import com.cybernexus.ai.ui.theme.CyberWarning
import com.cybernexus.ai.ui.theme.CybernexusTheme
import com.cybernexus.ai.ui.theme.DualLayerBorderBrush
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.GlassNavBarBottomMargin
import com.cybernexus.ai.ui.theme.GlassNavBarHeight
import com.cybernexus.ai.ui.theme.GlassSectionHeaderStyle
import com.cybernexus.ai.ui.theme.GlassVioletBorderBrush
import com.cybernexus.ai.ui.theme.MonospaceTelemetryStyle
import com.cybernexus.ai.ui.theme.PrimaryCore
import com.cybernexus.ai.ui.theme.ScreenPaddingHorizontal
import com.cybernexus.ai.ui.theme.ScreenPaddingVertical
import com.cybernexus.ai.ui.theme.Spacing12
import com.cybernexus.ai.ui.theme.Spacing16
import com.cybernexus.ai.ui.theme.Spacing2Xs
import com.cybernexus.ai.ui.theme.SpacingMd
import com.cybernexus.ai.ui.theme.SpacingSm
import com.cybernexus.ai.ui.theme.SpacingXl
import com.cybernexus.ai.ui.theme.SpacingXs
import com.cybernexus.ai.ui.theme.TouchTargetMin
import kotlin.math.cos
import kotlin.math.sin

/**
 * CYBERNEXUS AI — Main Command Centre Dashboard Screen.
 * Upgraded to Real 3D Crystal Glassmorphism:
 * - 3D Global Threat Earth module with high-res render (`cinematic_3d_earth`)
 * - Authentic hardware telemetry wells from [SystemInfo] (Model, API Level, ABIs)
 * - Quick Action Tactical Security Grid (Active Protection, Threat Intel, SOC HUD, Key Vault)
 * - DEFCON 1 // SECURE status pill
 * - Level 0 Base Void micro-grid background (`cyberMicroGrid`)
 * - WCAG 2.2 SC 2.5.8 compliant interactive touch targets (>= 48dp x 48dp)
 */
@Composable
fun DashboardScreen(
    navigator: NexusNavigator,
    systemInfo: SystemInfo,
    userProfile: UserProfile? = null,
    isDemoMode: Boolean = false,
    onSignOut: (() -> Unit)? = null,
    onExitDemo: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val glass = CyberGlass

    val earthAuraTransition = rememberInfiniteTransition(label = "earth_orbital_aura")
    val earthGlowAlpha by earthAuraTransition.animateFloat(
        initialValue = 0.16f,
        targetValue = 0.36f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = CyberGlassMotion.AMBIENT_PULSE_MS,
                easing = CyberGlassMotion.StandardEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "earth_glow_alpha"
    )

    val operatorName = when {
        !userProfile?.displayName.isNullOrBlank() -> userProfile.displayName
        !userProfile?.email.isNullOrBlank() -> userProfile.email.substringBefore("@")
        else -> "Nexus Operator"
    }

    val operatorEmail = userProfile?.email?.ifBlank { "Authenticated Session" } ?: "Active Local Shield"

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 16.dp, backgroundColor = glass.canvasBackdrop)
    ) {
        GlassTopBar(
            title = "CYBERNEXUS AI",
            subtitle = if (isDemoMode) "Command Center • Demo" else "Command Center",
            statusBadge = {
                GlassChip(
                    label = "DEFCON 1",
                    selected = true,
                    leadingDot = true,
                    accentColor = glass.cyanAccent
                )
            },
            actions = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isDemoMode) {
                        CyberTextButton(
                            text = "Exit Demo",
                            onClick = { (onExitDemo ?: onSignOut)?.invoke() },
                            color = CyberWarning,
                            modifier = Modifier.semantics {
                                contentDescription = "Exit guest demo mode and return to security sign in"
                            }
                        )
                        Spacer(modifier = Modifier.width(SpacingXs))
                    } else if (onSignOut != null) {
                        CyberTextButton(
                            text = "Sign Out",
                            onClick = onSignOut,
                            color = CyberWarning,
                            modifier = Modifier.semantics {
                                contentDescription = "Sign out of active operator session"
                            }
                        )
                        Spacer(modifier = Modifier.width(SpacingXs))
                    }

                    // Diagnostics shortcut (WCAG 2.2 SC 2.5.8 compliant >= 48dp x 48dp)
                    GlassIconButton(
                        onClick = { navigator.navigate(NavDestination.Foundation) },
                        contentDescription = "Platform Diagnostics and Foundation Specifications",
                        size = TouchTargetMin,
                        accentColor = glass.cyanAccent
                    ) {
                        Canvas(modifier = Modifier.size(18.dp)) {
                            val rOuter = size.minDimension * 0.36f
                            val rInner = size.minDimension * 0.16f
                            drawCircle(
                                color = glass.cyanAccent,
                                radius = rOuter,
                                center = center,
                                style = Stroke(width = 1.6.dp.toPx())
                            )
                            drawCircle(
                                color = glass.textPrimary,
                                radius = rInner,
                                center = center,
                                style = Stroke(width = 1.5.dp.toPx())
                            )
                            for (i in 0 until 6) {
                                val angle = Math.toRadians((i * 60).toDouble())
                                val start = Offset(
                                    x = center.x + (rOuter * 0.92f * cos(angle)).toFloat(),
                                    y = center.y + (rOuter * 0.92f * sin(angle)).toFloat()
                                )
                                val end = Offset(
                                    x = center.x + (size.minDimension * 0.48f * cos(angle)).toFloat(),
                                    y = center.y + (size.minDimension * 0.48f * sin(angle)).toFloat()
                                )
                                drawLine(
                                    color = glass.cyanAccent,
                                    start = start,
                                    end = end,
                                    strokeWidth = 1.8.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = ScreenPaddingHorizontal, vertical = ScreenPaddingVertical),
            verticalArrangement = Arrangement.spacedBy(Spacing16)
        ) {
            if (isDemoMode) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = GlassElevation.Elevated,
                    cornerRadius = CornerRadiusLarge,
                    borderBrush = GlassVioletBorderBrush,
                    bracketColor = CyberWarning,
                    hasMicroBrackets = true
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassChip(
                            label = "DEMO MODE",
                            selected = true,
                            leadingDot = true,
                            accentColor = CyberWarning
                        )
                        if (onExitDemo != null || onSignOut != null) {
                            CyberTextButton(
                                text = "Exit Demo",
                                onClick = { (onExitDemo ?: onSignOut)?.invoke() },
                                color = CyberWarning
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(SpacingSm))
                    Text(
                        text = "DEMO MODE // SYNTHETIC SAMPLE TELEMETRY",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CyberWarning
                    )
                    Spacer(modifier = Modifier.height(Spacing2Xs))
                    Text(
                        text = "In-memory demonstration session. Live cloud credentials and persistent Firebase write operations are restricted.",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textMuted
                    )
                }
            }

            // ==========================================
            // 1. MASTER SHIELD HERO CARD (Operator & Hardware Telemetry)
            // ==========================================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Hero,
                cornerRadius = CornerRadiusHero,
                hasMicroBrackets = true
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 3D Glass Shield Avatar Medallion
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .glassAmbientShadow(
                                elevation = GlassElevation.Elevated,
                                cornerRadius = 29.dp,
                                glowColor = glass.cyanAccent
                            )
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        glass.cyanAccent.copy(alpha = 0.24f),
                                        glass.violetAccent.copy(alpha = 0.14f),
                                        glass.subsurfaceWell
                                    )
                                )
                            )
                            .border(1.25.dp, DualLayerBorderBrush, CircleShape)
                            .cyberSpecularHighlight(
                                highlightColor = BorderHighlight,
                                cornerRadius = 29.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🛡️", fontSize = 28.sp)
                    }

                    Spacer(modifier = Modifier.width(SpacingMd))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = operatorEmail,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = glass.cyanAccent,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(Spacing2Xs))
                        Text(
                            text = operatorName,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = glass.textPrimary
                            )
                        )
                    }

                    GlassChip(
                        label = "Verified",
                        selected = true,
                        leadingDot = true,
                        accentColor = CyberSuccess
                    )
                }

                Spacer(modifier = Modifier.height(SpacingMd))

                // Hardware Telemetry Wells (Authentic SystemInfo Data)
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    style = GlassPanelStyle.Recessed,
                    cornerRadius = CornerRadiusTelemetry,
                    contentPadding = PaddingValues(horizontal = Spacing12, vertical = SpacingSm)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Device Hardware",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.textMuted
                            )
                            Text(
                                text = "${systemInfo.manufacturer.uppercase()} ${systemInfo.model}",
                                style = MonospaceTelemetryStyle,
                                color = glass.textPrimary
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Platform SDK",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.textMuted
                            )
                            Text(
                                text = "API ${systemInfo.apiLevel} (${systemInfo.androidVersion})",
                                style = MonospaceTelemetryStyle,
                                color = glass.cyanAccent
                            )
                        }
                    }
                }
            }

            // ==========================================
            // 2. 3D GLOBAL THREAT EARTH MODULE CARD
            // ==========================================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Hero,
                cornerRadius = CornerRadiusLarge,
                hasMicroBrackets = true,
                onClick = { navigator.navigate(NavDestination.GlobalThreatIntel) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "GLOBAL THREAT SURVEILLANCE",
                                color = glass.cyanAccent,
                                style = GlassSectionHeaderStyle.copy(fontSize = 10.sp)
                            )
                            Spacer(modifier = Modifier.width(SpacingSm))
                            GlassChip(
                                label = "LIVE",
                                selected = true,
                                leadingDot = true,
                                accentColor = CyberSuccess
                            )
                        }
                        Spacer(modifier = Modifier.height(SpacingXs))
                        Text(
                            text = "Planetary Threat Ingest",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = glass.textPrimary
                        )
                        Spacer(modifier = Modifier.height(Spacing2Xs))
                        Text(
                            text = "Real-time DDoS trajectories, zero-day incursions, and 12-zone quantum lattice monitoring.",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textMuted
                        )
                    }

                    Spacer(modifier = Modifier.width(Spacing12))

                    // Recessed 3D Earth Glass Viewport
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(CornerRadiusMedium))
                            .background(CyberNavyDeep)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        glass.cyanAccent.copy(alpha = earthGlowAlpha),
                                        glass.violetAccent.copy(alpha = earthGlowAlpha * 0.5f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .border(1.dp, DualLayerBorderBrush, RoundedCornerShape(CornerRadiusMedium))
                            .glassInnerDepth(cornerRadius = CornerRadiusMedium, isRecessed = true)
                            .cyberSpecularHighlight(
                                highlightColor = BorderHighlight,
                                cornerRadius = CornerRadiusMedium
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.cinematic_3d_earth),
                            contentDescription = "Planetary 3D Earth",
                            modifier = Modifier
                                .fillMaxSize()
                                .aspectRatio(1f)
                        )
                    }
                }
            }

            // ==========================================
            // 3. QUICK ACTION TACTICAL SECURITY GRID
            // ==========================================
            Column(verticalArrangement = Arrangement.spacedBy(SpacingSm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TACTICAL SECURITY CONSOLES",
                        style = GlassSectionHeaderStyle,
                        color = glass.textPrimary
                    )
                    GlassChip(
                        label = "WAVE 1",
                        selected = true,
                        leadingDot = true,
                        accentColor = glass.cyanAccent
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpacingSm)
                ) {
                    TacticalQuickActionCard(
                        title = "Active Protection",
                        icon = "🛡️",
                        tag = "SHIELD",
                        tagColor = ElectricCyan,
                        onClick = { navigator.navigate(NavDestination.ActiveProtection) },
                        modifier = Modifier.weight(1f)
                    )
                    TacticalQuickActionCard(
                        title = "Threat Intel",
                        icon = "🌐",
                        tag = "RADAR",
                        tagColor = PrimaryCore,
                        onClick = { navigator.navigate(NavDestination.GlobalThreatIntel) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpacingSm)
                ) {
                    TacticalQuickActionCard(
                        title = "SOC Command HUD",
                        icon = "⚡",
                        tag = "MATRIX",
                        tagColor = CyberError,
                        onClick = { navigator.navigate(NavDestination.SocCommandCenterHud) },
                        modifier = Modifier.weight(1f)
                    )
                    TacticalQuickActionCard(
                        title = "Quantum Key Vault",
                        icon = "🔒",
                        tag = "LATTICE",
                        tagColor = AiViolet,
                        onClick = { navigator.navigate(NavDestination.QuantumKeyVault) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ==========================================
            // 3B. ADVANCED QUANTUM & THREAT CONSOLES (Phase 3 Wave 2)
            // ==========================================
            Column(verticalArrangement = Arrangement.spacedBy(SpacingSm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ADVANCED QUANTUM & THREAT CONSOLES",
                        style = GlassSectionHeaderStyle,
                        color = glass.textPrimary
                    )
                    GlassChip(
                        label = "WAVE 2",
                        selected = true,
                        leadingDot = true,
                        accentColor = glass.violetAccent
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpacingSm)
                ) {
                    TacticalQuickActionCard(
                        title = "Quantum AI Core",
                        icon = "⚛️",
                        tag = "CORE",
                        tagColor = ElectricCyan,
                        onClick = { navigator.navigate(NavDestination.QuantumAiCore) },
                        modifier = Modifier.weight(1f)
                    )
                    TacticalQuickActionCard(
                        title = "Kill Chain Graph",
                        icon = "🕸️",
                        tag = "GRAPH",
                        tagColor = CyberError,
                        onClick = { navigator.navigate(NavDestination.KillChainAttackGraph) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpacingSm)
                ) {
                    TacticalQuickActionCard(
                        title = "Dark Web Breach",
                        icon = "🛰️",
                        tag = "RADAR",
                        tagColor = CyberWarning,
                        onClick = { navigator.navigate(NavDestination.DarkWebBreach) },
                        modifier = Modifier.weight(1f)
                    )
                    TacticalQuickActionCard(
                        title = "Adversary Sim",
                        icon = "⚔️",
                        tag = "STRESS",
                        tagColor = AiViolet,
                        onClick = { navigator.navigate(NavDestination.AdversarySimulation) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpacingSm)
                ) {
                    TacticalQuickActionCard(
                        title = "Zero Trust Gov",
                        icon = "🛡️",
                        tag = "POLICY",
                        tagColor = CyberSuccess,
                        onClick = { navigator.navigate(NavDestination.ZeroTrustSettings) },
                        modifier = Modifier.weight(1f)
                    )
                    TacticalQuickActionCard(
                        title = "Key Lifecycle",
                        icon = "🔑",
                        tag = "HSM",
                        tagColor = PrimaryCore,
                        onClick = { navigator.navigate(NavDestination.CryptographicKeyLifecycle) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpacingSm)
                ) {
                    TacticalQuickActionCard(
                        title = "Threat Quarantine",
                        icon = "☣️",
                        tag = "ISOLATION",
                        tagColor = CyberWarning,
                        onClick = { navigator.navigate(NavDestination.QuantumScanQuarantine) },
                        modifier = Modifier.weight(1f)
                    )
                    TacticalQuickActionCard(
                        title = "Nexus AI Hero",
                        icon = "🤖",
                        tag = "VOICE",
                        tagColor = ElectricCyan,
                        onClick = { navigator.navigate(NavDestination.NexusAssistant) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ==========================================
            // 3C. ENTERPRISE & ENCLAVE CONSOLES (Phase 4 Tactical)
            // ==========================================
            Column(verticalArrangement = Arrangement.spacedBy(SpacingSm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ENTERPRISE & ENCLAVE CONSOLES",
                        style = GlassSectionHeaderStyle,
                        color = glass.textPrimary
                    )
                    GlassChip(
                        label = "PHASE 4",
                        selected = true,
                        leadingDot = true,
                        accentColor = glass.cyanAccent
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpacingSm)
                ) {
                    TacticalQuickActionCard(
                        title = "Executive Audit",
                        icon = "📊",
                        tag = "COMPLIANCE",
                        tagColor = CyberCyan,
                        onClick = { navigator.navigate(NavDestination.ExecutiveCompliance) },
                        modifier = Modifier.weight(1f)
                    )
                    TacticalQuickActionCard(
                        title = "Field Tablet",
                        icon = "📱",
                        tag = "TACTICAL",
                        tagColor = ElectricCyan,
                        onClick = { navigator.navigate(NavDestination.FieldTabletConsole) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpacingSm)
                ) {
                    TacticalQuickActionCard(
                        title = "Mesh Topology",
                        icon = "🌐",
                        tag = "LATTICE",
                        tagColor = AiViolet,
                        onClick = { navigator.navigate(NavDestination.GlobalMeshTopology) },
                        modifier = Modifier.weight(1f)
                    )
                    TacticalQuickActionCard(
                        title = "Enclave Seal",
                        icon = "🛡️",
                        tag = "TITAN-M2",
                        tagColor = PrimaryCore,
                        onClick = { navigator.navigate(NavDestination.EnclaveOnboarding) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpacingSm)
                ) {
                    TacticalQuickActionCard(
                        title = "Biometric Attest",
                        icon = "🧬",
                        tag = "FIDO2",
                        tagColor = CyberSuccess,
                        onClick = { navigator.navigate(NavDestination.NeuralBiometricAttestation) },
                        modifier = Modifier.weight(1f)
                    )
                    TacticalQuickActionCard(
                        title = "Remediation",
                        icon = "🔬",
                        tag = "FORENSICS",
                        tagColor = CyberError,
                        onClick = { navigator.navigate(NavDestination.ThreatForensicRemediation) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpacingSm)
                ) {
                    TacticalQuickActionCard(
                        title = "PAM Identity",
                        icon = "🏛️",
                        tag = "GOVERNANCE",
                        tagColor = CyberWarning,
                        onClick = { navigator.navigate(NavDestination.PamIdentityGovernance) },
                        modifier = Modifier.weight(1f)
                    )
                    Box(modifier = Modifier.weight(1f))
                }
            }

            // ==========================================
            // 4. INTELLIGENCE & THREAT DEFENSE
            // ==========================================
            Column(verticalArrangement = Arrangement.spacedBy(SpacingSm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "INTELLIGENCE & THREAT DEFENSE",
                        style = GlassSectionHeaderStyle,
                        color = glass.textPrimary
                    )
                    GlassChip(
                        label = "5 ENGINES",
                        selected = true,
                        leadingDot = true,
                        accentColor = glass.cyanAccent
                    )
                }

                CyberFeatureCard(
                    title = "Link Intelligence",
                    description = "Deep heuristic URL analysis, redirect-chain inspection & domain verification",
                    badgeText = "Phase 4",
                    badgeColor = CyberCyan,
                    iconIndicator = "🔗",
                    onClick = { navigator.navigate(NavDestination.LinkIntelligence) }
                )

                CyberFeatureCard(
                    title = "Message Intelligence",
                    description = "SMS & chat threat analysis detecting smishing, OTP phishing & urgency lures",
                    badgeText = "Phase 5",
                    badgeColor = CyberElectricBlue,
                    iconIndicator = "💬",
                    onClick = { navigator.navigate(NavDestination.MessageIntelligence) }
                )

                CyberFeatureCard(
                    title = "QR Shield",
                    description = "Visual quishing inspection, malicious payload sanitization & URL preview",
                    badgeText = "Phase 6",
                    badgeColor = CyberViolet,
                    iconIndicator = "📷",
                    onClick = { navigator.navigate(NavDestination.QrShield) }
                )

                CyberFeatureCard(
                    title = "Opportunity X-Ray",
                    description = "Autonomous audit of recruitment, investment and prize offers for fraud signatures",
                    badgeText = "Phase 7",
                    badgeColor = CyberWarning,
                    iconIndicator = "🔍",
                    onClick = { navigator.navigate(NavDestination.OpportunityXRay) }
                )

                CyberFeatureCard(
                    title = "Nexus AI Assistant",
                    description = "Conversational cyber-defense advisor powered by defensive intelligence",
                    badgeText = "Phase 8",
                    badgeColor = CyberCyan,
                    iconIndicator = "🤖",
                    onClick = { navigator.navigate(NavDestination.NexusAssistant) }
                )
            }

            // ==========================================
            // 5. DEVICE SECURITY & PLATFORM AUDITS
            // ==========================================
            Column(verticalArrangement = Arrangement.spacedBy(SpacingSm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DEVICE SECURITY & PLATFORM AUDITS",
                        style = GlassSectionHeaderStyle,
                        color = glass.textPrimary
                    )
                    GlassChip(
                        label = "4 AUDITS",
                        selected = true,
                        leadingDot = true,
                        accentColor = CyberSuccess
                    )
                }

                CyberFeatureCard(
                    title = "Privacy Guardian",
                    description = "Clipboard surveillance detection, sensor auditing & tracker blocking",
                    badgeText = "Phase 9",
                    badgeColor = CyberSuccess,
                    iconIndicator = "🛡️",
                    onClick = { navigator.navigate(NavDestination.PrivacyGuardian) }
                )

                CyberFeatureCard(
                    title = "App Security Review",
                    description = "Package scrutiny, dangerous permission tracking & sideloaded APK auditing",
                    badgeText = "Phase 10",
                    badgeColor = CyberWarning,
                    iconIndicator = "📱",
                    onClick = { navigator.navigate(NavDestination.AppSecurity) }
                )

                CyberFeatureCard(
                    title = "Threat Connection Engine",
                    description = "Multi-vector correlation linking related attacks across links, apps and SMS",
                    badgeText = "Phase 11",
                    badgeColor = CyberViolet,
                    iconIndicator = "🌐",
                    onClick = { navigator.navigate(NavDestination.ThreatConnection) }
                )

                CyberFeatureCard(
                    title = "Activity & Security Alerts",
                    description = "Encrypted local security log, event notifications & audit timeline",
                    badgeText = "Phase 12",
                    badgeColor = CyberCyan,
                    iconIndicator = "📋",
                    onClick = { navigator.navigate(NavDestination.ActivityHistory) }
                )
            }

            // ==========================================
            // 6. PLATFORM DIAGNOSTICS & SPECIFICATIONS
            // ==========================================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Standard,
                cornerRadius = CornerRadiusLarge,
                onClick = { navigator.navigate(NavDestination.Foundation) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Phase 1 Diagnostics & Specifications",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = glass.textPrimary
                        )
                        Spacer(modifier = Modifier.height(SpacingXs))
                        Text(
                            text = "Inspect original clean architecture layers, unit test targets, and hardware baseline.",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textMuted
                        )
                    }
                    Spacer(modifier = Modifier.width(SpacingSm))
                    GlassChip(
                        label = "Engineering",
                        selected = true,
                        accentColor = glass.cyanAccent
                    )
                }
            }

            // Bottom clearance for floating GlassNavigationBar + system nav insets
            Spacer(
                modifier = Modifier
                    .navigationBarsPadding()
                    .height(GlassNavBarHeight + GlassNavBarBottomMargin + SpacingXl)
            )
        }
    }
}

@Composable
private fun TacticalQuickActionCard(
    title: String,
    icon: String,
    tag: String,
    tagColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = CyberGlass
    GlassCard(
        modifier = modifier,
        elevation = GlassElevation.Elevated,
        cornerRadius = 14.dp,
        hasMicroBrackets = true,
        bracketColor = tagColor,
        onClick = onClick
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(SpacingSm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(CornerRadiusPill))
                        .background(glass.subsurfaceWell)
                        .border(0.75.dp, CrystalGlassBorder, RoundedCornerShape(CornerRadiusPill))
                        .glassInnerDepth(cornerRadius = CornerRadiusPill, isRecessed = true),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = icon, fontSize = 16.sp)
                }
                CyberMiniBadge(text = tag, color = tagColor)
            }
            Text(
                text = title,
                color = glass.textPrimary,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

// ==========================================
// Compose Previews (Scoped Mock Telemetry)
// ==========================================

private val PreviewSystemInfo = SystemInfo(
    manufacturer = "Google",
    model = "Pixel 9 Pro",
    androidVersion = "16",
    apiLevel = 36,
    codeName = "Baklava",
    supportedAbis = "arm64-v8a",
    isMinSdkCompliant = true
)

private val PreviewUserProfile = UserProfile(
    uid = "preview-operator-001",
    email = "sentinel@cybernexus.ai",
    displayName = "CyberSentinel"
)

@Preview(name = "DashboardScreen Authenticated Preview", showBackground = true, backgroundColor = 0xFF050B16)
@Composable
fun DashboardScreenPreview() {
    CybernexusTheme {
        val navigator = rememberNexusNavigator(NavDestination.Dashboard)
        DashboardScreen(
            navigator = navigator,
            systemInfo = PreviewSystemInfo,
            userProfile = PreviewUserProfile,
            onSignOut = {}
        )
    }
}

@Preview(name = "DashboardScreen Unauthenticated Preview", showBackground = true, backgroundColor = 0xFF050B16)
@Composable
fun DashboardScreenUnauthenticatedPreview() {
    CybernexusTheme {
        val navigator = rememberNexusNavigator(NavDestination.Dashboard)
        DashboardScreen(
            navigator = navigator,
            systemInfo = PreviewSystemInfo,
            userProfile = null,
            onSignOut = null
        )
    }
}
