package com.cybernexus.ai.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cybernexus.ai.ui.theme.AiViolet
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CyberGlassMotion
import com.cybernexus.ai.ui.theme.CybernexusTheme
import com.cybernexus.ai.ui.theme.DisabledSlate700
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.GlassBorder
import com.cybernexus.ai.ui.theme.GlassInnerShadow
import com.cybernexus.ai.ui.theme.GlassSwitchThumbDark
import com.cybernexus.ai.ui.theme.GlassSwitchThumbLight
import com.cybernexus.ai.ui.theme.GlassSwitchThumbMid
import com.cybernexus.ai.ui.theme.GlassSwitchThumbPadding
import com.cybernexus.ai.ui.theme.GlassSwitchThumbSize
import com.cybernexus.ai.ui.theme.GlassSwitchTrackHeight
import com.cybernexus.ai.ui.theme.GlassSwitchTrackWidth
import com.cybernexus.ai.ui.theme.PrimaryCore
import com.cybernexus.ai.ui.theme.TextPrimaryIcy
import com.cybernexus.ai.ui.theme.TouchTargetMin

/**
 * Pure helper computing the target normalized thumb position [0f, 1f].
 */
fun computeGlassSwitchThumbFraction(checked: Boolean): Float = if (checked) 1f else 0f

/**
 * Pure helper computing active illumination intensity [0f, 1f] based on checked + enabled state.
 */
fun computeGlassSwitchActiveGlow(checked: Boolean, enabled: Boolean): Float =
    if (checked && enabled) 1f else 0f

/**
 * Pure helper resolving container alpha for enabled vs. disabled GlassSwitch states.
 */
fun resolveGlassSwitchAlpha(enabled: Boolean): Float = if (enabled) 1f else 0.42f

/**
 * Custom 3D Glassmorphism Switch featuring:
 * - Translucent recessed glass track with subtle inner shadow
 * - 3D floating spherical glass/metallic thumb with realistic top-left light reflection & drop shadow
 * - Cyan (`ElectricCyan`) or Violet (`AiViolet`) active-state illumination
 * - Smooth spring thumb movement and press micro-stretch
 * - Clear enabled and disabled visual states
 * - >= 48dp accessible touch target and Role.Switch semantics
 */
@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentColor: Color = ElectricCyan,
    contentDescription: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val thumbFraction by animateFloatAsState(
        targetValue = computeGlassSwitchThumbFraction(checked),
        animationSpec = spring(
            dampingRatio = CyberGlassMotion.SWITCH_SPRING_DAMPING,
            stiffness = 420f
        ),
        label = "glass_switch_thumb"
    )
    val activeGlow by animateFloatAsState(
        targetValue = computeGlassSwitchActiveGlow(checked, enabled),
        animationSpec = tween(durationMillis = 220),
        label = "glass_switch_glow"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 1.08f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "glass_switch_press"
    )
    val containerAlpha = resolveGlassSwitchAlpha(enabled)

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 56.dp, minHeight = TouchTargetMin)
            .semantics {
                if (!contentDescription.isNullOrBlank()) {
                    this.contentDescription = contentDescription
                }
            }
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
                onValueChange = onCheckedChange
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(width = GlassSwitchTrackWidth, height = GlassSwitchTrackHeight)
                .graphicsLayer {
                    alpha = containerAlpha
                }
        ) {
            val trackW = size.width
            val trackH = size.height
            val cornerRadius = CornerRadius(trackH / 2f, trackH / 2f)
            val trackPath = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        left = 0f,
                        top = 0f,
                        right = trackW,
                        bottom = trackH,
                        cornerRadius = cornerRadius
                    )
                )
            }

            // 1. Outer active illumination halo
            if (activeGlow > 0.01f) {
                val haloPad = 3.dp.toPx()
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            PrimaryCore.copy(alpha = 0.18f * activeGlow),
                            accentColor.copy(alpha = 0.28f * activeGlow)
                        )
                    ),
                    topLeft = Offset(-haloPad, -haloPad),
                    size = Size(trackW + haloPad * 2f, trackH + haloPad * 2f),
                    cornerRadius = CornerRadius(trackH / 2f + haloPad, trackH / 2f + haloPad)
                )
            }

            // 2. Transparent glass track body + inner shadow clipped inside track
            clipPath(trackPath) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xB8050B16),
                            Color(0xCC0A1528)
                        )
                    )
                )

                if (activeGlow > 0.01f) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                PrimaryCore.copy(alpha = 0.42f * activeGlow),
                                accentColor.copy(alpha = 0.54f * activeGlow)
                            )
                        )
                    )
                }

                // Subtle top and left inner shadow
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0x8A010308),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = 6.dp.toPx()
                    )
                )
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            GlassInnerShadow.copy(alpha = 0.55f),
                            Color.Transparent
                        ),
                        startX = 0f,
                        endX = 5.dp.toPx()
                    )
                )
            }

            // 3. Track rim border
            val rimColor = if (enabled) {
                lerp(
                    GlassBorder.copy(alpha = 0.55f),
                    accentColor.copy(alpha = 0.90f),
                    activeGlow
                )
            } else {
                DisabledSlate700.copy(alpha = 0.45f)
            }
            drawRoundRect(
                color = rimColor,
                cornerRadius = cornerRadius,
                style = Stroke(width = 1.25.dp.toPx())
            )

            // 4. 3D Floating Thumb calculations
            val thumbDiameter = GlassSwitchThumbSize.toPx()
            val thumbRadius = thumbDiameter / 2f
            val inset = GlassSwitchThumbPadding.toPx()
            val minCenterX = inset + thumbRadius
            val maxCenterX = trackW - inset - thumbRadius
            val thumbCenterX = minCenterX + (maxCenterX - minCenterX) * thumbFraction
            val thumbCenterY = trackH / 2f

            val stretchedRadiusX = thumbRadius * pressScale
            val stretchedRadiusY = thumbRadius / (1f + (pressScale - 1f) * 0.35f)
            val effectiveRadius = maxOf(stretchedRadiusX, stretchedRadiusY)

            // 4a. Soft ambient drop shadow beneath thumb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x88010308),
                        Color(0x38010308),
                        Color.Transparent
                    ),
                    center = Offset(thumbCenterX, thumbCenterY + 2.dp.toPx()),
                    radius = effectiveRadius * 1.28f
                ),
                radius = effectiveRadius * 1.28f,
                center = Offset(thumbCenterX, thumbCenterY + 2.dp.toPx())
            )

            // 4b. 3D spherical glass/metallic thumb body
            val lightSpotCenter = Offset(
                x = thumbCenterX - thumbRadius * 0.30f,
                y = thumbCenterY - thumbRadius * 0.30f
            )
            val thumbGradientColors = if (!enabled) {
                listOf(
                    Color(0xFF94A3B8),
                    Color(0xFF64748B),
                    Color(0xFF334155)
                )
            } else if (activeGlow > 0.35f) {
                listOf(
                    Color.White,
                    lerp(GlassSwitchThumbLight, accentColor, 0.42f * activeGlow),
                    lerp(GlassSwitchThumbDark, PrimaryCore, 0.55f * activeGlow)
                )
            } else {
                listOf(
                    TextPrimaryIcy,
                    GlassSwitchThumbMid,
                    Color(0xFF526680)
                )
            }

            drawOval(
                brush = Brush.radialGradient(
                    colors = thumbGradientColors,
                    center = lightSpotCenter,
                    radius = effectiveRadius * 1.45f
                ),
                topLeft = Offset(thumbCenterX - stretchedRadiusX, thumbCenterY - stretchedRadiusY),
                size = Size(stretchedRadiusX * 2f, stretchedRadiusY * 2f)
            )

            // 4c. Realistic top-left specular reflection crescent / highlight spot
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (enabled) 0.82f else 0.45f),
                        Color.White.copy(alpha = 0.0f)
                    ),
                    center = Offset(
                        x = thumbCenterX - thumbRadius * 0.34f,
                        y = thumbCenterY - thumbRadius * 0.34f
                    ),
                    radius = thumbRadius * 0.48f
                ),
                radius = thumbRadius * 0.48f,
                center = Offset(
                    x = thumbCenterX - thumbRadius * 0.34f,
                    y = thumbCenterY - thumbRadius * 0.34f
                )
            )

            // 4d. Subtle 1dp spherical rim
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        BorderHighlight.copy(alpha = 0.85f),
                        if (activeGlow > 0.2f && enabled) accentColor.copy(alpha = 0.65f) else Color(0x40050B16)
                    )
                ),
                topLeft = Offset(thumbCenterX - stretchedRadiusX, thumbCenterY - stretchedRadiusY),
                size = Size(stretchedRadiusX * 2f, stretchedRadiusY * 2f),
                style = Stroke(width = 1.dp.toPx())
            )

            // 4e. Inner core energy pip (3dp center dot glowing accentColor when checked)
            val pipColor = if (enabled && activeGlow > 0.1f) {
                accentColor.copy(alpha = 0.92f * activeGlow)
            } else {
                Color(0x55334155)
            }
            drawCircle(
                color = pipColor,
                radius = 1.6.dp.toPx(),
                center = Offset(thumbCenterX, thumbCenterY)
            )
        }
    }
}

@Preview(name = "GlassSwitch States Preview", showBackground = true, backgroundColor = 0xFF050B16)
@Composable
fun GlassSwitchPreview() {
    CybernexusTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassSwitch(checked = false, onCheckedChange = {})
            GlassSwitch(checked = true, onCheckedChange = {}, accentColor = ElectricCyan)
            GlassSwitch(checked = true, onCheckedChange = {}, accentColor = AiViolet)
            GlassSwitch(checked = true, onCheckedChange = {}, enabled = false)
        }
    }
}
