package com.cybernexus.ai.ui.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.R
import com.cybernexus.ai.core.config.AppConfig
import com.cybernexus.ai.navigation.NavDestination
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.ui.components.GlassButton
import com.cybernexus.ai.ui.components.GlassButtonVariant
import com.cybernexus.ai.ui.components.GlassCard
import com.cybernexus.ai.ui.components.GlassChip
import com.cybernexus.ai.ui.components.GlassElevation
import com.cybernexus.ai.ui.components.GlassPanel
import com.cybernexus.ai.ui.components.GlassPanelStyle
import com.cybernexus.ai.ui.components.cyberMicroGrid
import com.cybernexus.ai.ui.components.cyberSpecularHighlight
import com.cybernexus.ai.ui.components.glassAmbientShadow
import com.cybernexus.ai.ui.theme.AiViolet
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CornerRadiusHero
import com.cybernexus.ai.ui.theme.CornerRadiusMedium
import com.cybernexus.ai.ui.theme.CyberGlass
import com.cybernexus.ai.ui.theme.CyberGlassMotion
import com.cybernexus.ai.ui.theme.CyberSuccess
import com.cybernexus.ai.ui.theme.DualLayerBorderBrush
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.GlassSectionHeaderStyle
import com.cybernexus.ai.ui.theme.Spacing12
import com.cybernexus.ai.ui.theme.Spacing16
import com.cybernexus.ai.ui.theme.SpacingSm
import com.cybernexus.ai.ui.theme.SpacingXl
import com.cybernexus.ai.ui.theme.SpacingXs
import com.cybernexus.ai.ui.theme.TextSecondary

/**
 * CYBERNEXUS AI — Launch & Welcome Splash Screen.
 * Upgraded to Real 3D Crystal Glassmorphism:
 * - 3D Crystal Shield breathing pulse animation (`cinematic_3d_shield`)
 * - Volumetric multi-layer backlighting glow (Electric Cyan & AI Violet)
 * - Deep void background (#050B16) with tactical micro-grid sub-surface (`cyberMicroGrid`)
 */
@Composable
fun SplashScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val glass = CyberGlass

    val infiniteTransition = rememberInfiniteTransition(label = "shield_breathing_transition")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = CyberGlassMotion.AMBIENT_PULSE_MS,
                easing = CyberGlassMotion.StandardEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shield_pulse_scale"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = CyberGlassMotion.AMBIENT_PULSE_MS,
                easing = CyberGlassMotion.StandardEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse_alpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 16.dp, backgroundColor = glass.canvasBackdrop)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = SpacingXl, vertical = SpacingXl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(Spacing16))

            // 3D Crystal Shield with Volumetric Multi-Layer Backlighting & Orbital Glass Frame
            Box(
                modifier = Modifier
                    .size(176.dp)
                    .scale(pulseScale),
                contentAlignment = Alignment.Center
            ) {
                // Volumetric ambient glow outer halo
                Box(
                    modifier = Modifier
                        .size(168.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    glass.cyanAccent.copy(alpha = glowAlpha),
                                    glass.violetAccent.copy(alpha = glowAlpha * 0.5f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Outer 3D Glass Orbital Ring
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .glassAmbientShadow(
                            elevation = GlassElevation.Hero,
                            cornerRadius = 72.dp,
                            glowColor = glass.cyanAccent
                        )
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    glass.subsurfaceWell.copy(alpha = 0.72f),
                                    glass.canvasBackdrop.copy(alpha = 0.85f)
                                )
                            )
                        )
                        .border(1.25.dp, DualLayerBorderBrush, CircleShape)
                        .cyberSpecularHighlight(
                            highlightColor = BorderHighlight,
                            cornerRadius = 72.dp
                        )
                )

                // High-resolution 3D Crystal Shield
                Image(
                    painter = painterResource(id = R.drawable.cinematic_3d_shield),
                    contentDescription = "CyberNexus 3D Crystal Shield",
                    modifier = Modifier.size(130.dp)
                )
            }

            Spacer(modifier = Modifier.height(SpacingXl))

            // Branding & Tagline
            Text(
                text = AppConfig.APP_NAME,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    letterSpacing = 1.sp
                ),
                color = glass.textPrimary
            )

            Spacer(modifier = Modifier.height(SpacingSm))

            Text(
                text = AppConfig.APP_TAGLINE,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                ),
                color = ElectricCyan,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = Spacing16)
            )

            Spacer(modifier = Modifier.height(Spacing16))

            Row(
                horizontalArrangement = Arrangement.spacedBy(SpacingSm, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassChip(
                    label = "Android 8.0+ Ready",
                    selected = true,
                    leadingDot = true,
                    accentColor = CyberSuccess
                )
                GlassChip(
                    label = "3D Glassmorphism",
                    selected = true,
                    accentColor = AiViolet
                )
            }

            Spacer(modifier = Modifier.height(SpacingXl))

            // Platform Summary Hero Card with Recessed Security Enclave Well
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Hero,
                cornerRadius = CornerRadiusHero,
                hasMicroBrackets = true
            ) {
                Text(
                    text = "AUTONOMOUS DEFENSE MATRIX",
                    style = GlassSectionHeaderStyle,
                    color = glass.cyanAccent
                )
                Spacer(modifier = Modifier.height(SpacingXs))
                Text(
                    text = "Autonomous Cyber-Defense & Threat Intelligence",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = glass.textPrimary
                )
                Spacer(modifier = Modifier.height(SpacingSm))
                Text(
                    text = "A multi-vector defensive intelligence engine designed to protect links, messages, credentials, privacy, and opportunities with hardware enclave attestation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(Spacing12))
                GlassPanel(
                    style = GlassPanelStyle.Recessed,
                    cornerRadius = CornerRadiusMedium
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(SpacingSm)
                    ) {
                        GlassChip(
                            label = "Hardware Enclave",
                            selected = true,
                            leadingDot = true,
                            accentColor = glass.cyanAccent,
                            modifier = Modifier.weight(1f)
                        )
                        GlassChip(
                            label = "Zero-Cloud Vault",
                            selected = true,
                            leadingDot = true,
                            accentColor = glass.violetAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(SpacingXl))

            // Action Buttons
            GlassButton(
                text = "Enter Nexus Command Centre",
                onClick = { navigator.navigate(NavDestination.Dashboard) },
                variant = GlassButtonVariant.Primary,
                showLaserSweep = true
            )

            Spacer(modifier = Modifier.height(Spacing12))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing12)
            ) {
                GlassButton(
                    text = "Sign In",
                    onClick = { navigator.navigate(NavDestination.Login) },
                    variant = GlassButtonVariant.Secondary,
                    modifier = Modifier.weight(1f)
                )

                GlassButton(
                    text = "Register",
                    onClick = { navigator.navigate(NavDestination.Register) },
                    variant = GlassButtonVariant.Secondary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(Spacing16))

            GlassButton(
                text = "View Phase 1 Hardware Telemetry & Architecture Specs",
                onClick = { navigator.navigate(NavDestination.Foundation) },
                variant = GlassButtonVariant.Ghost
            )

            Spacer(modifier = Modifier.height(SpacingXl))
        }
    }
}
