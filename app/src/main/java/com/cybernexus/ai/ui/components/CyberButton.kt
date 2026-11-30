package com.cybernexus.ai.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.ui.theme.BaseVoid
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CornerRadiusButton
import com.cybernexus.ai.ui.theme.CrystalGlassBackground
import com.cybernexus.ai.ui.theme.CyberCyan
import com.cybernexus.ai.ui.theme.CyberError
import com.cybernexus.ai.ui.theme.CyberGlassBorderTokens
import com.cybernexus.ai.ui.theme.CyberGlassMotion
import com.cybernexus.ai.ui.theme.CyberGlassOpacity
import com.cybernexus.ai.ui.theme.CyberGradientPrimary
import com.cybernexus.ai.ui.theme.CybernexusTheme
import com.cybernexus.ai.ui.theme.DisabledSlate700
import com.cybernexus.ai.ui.theme.DualLayerBorderBrush
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.GlassAmbientShadow
import com.cybernexus.ai.ui.theme.GlassBorder
import com.cybernexus.ai.ui.theme.PrimaryCore
import com.cybernexus.ai.ui.theme.SubsurfaceCanvas
import com.cybernexus.ai.ui.theme.TextPrimaryIcy
import com.cybernexus.ai.ui.theme.TouchTargetMin

enum class GlassButtonVariant {
    Primary,
    Secondary,
    Ghost,
    Danger
}

data class GlassButtonVisualSpec(
    val containerAlpha: Float,
    val contentAlpha: Float,
    val hasGlow: Boolean
)

/**
 * Pure helper resolving container/content alpha and glow state for [GlassButtonVariant].
 */
fun resolveGlassButtonVisualState(
    variant: GlassButtonVariant,
    enabled: Boolean,
    isLoading: Boolean
): GlassButtonVisualSpec {
    if (!enabled) {
        return GlassButtonVisualSpec(
            containerAlpha = CyberGlassOpacity.DISABLED_CONTAINER,
            contentAlpha = CyberGlassOpacity.DISABLED_CONTENT,
            hasGlow = false
        )
    }
    return when (variant) {
        GlassButtonVariant.Primary -> GlassButtonVisualSpec(
            containerAlpha = 1f,
            contentAlpha = 1f,
            hasGlow = !isLoading
        )
        GlassButtonVariant.Secondary -> GlassButtonVisualSpec(
            containerAlpha = CyberGlassOpacity.SURFACE_BASE,
            contentAlpha = 1f,
            hasGlow = false
        )
        GlassButtonVariant.Ghost -> GlassButtonVisualSpec(
            containerAlpha = 0.25f,
            contentAlpha = 1f,
            hasGlow = false
        )
        GlassButtonVariant.Danger -> GlassButtonVisualSpec(
            containerAlpha = 0.80f,
            contentAlpha = 1f,
            hasGlow = !isLoading
        )
    }
}

/**
 * 3D Glassmorphism Button supporting Primary, Secondary, Ghost, and Danger variants,
 * specular edge reflections, soft ambient shadows, press scale, loading state, and laser sweep.
 */
@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: GlassButtonVariant = GlassButtonVariant.Primary,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    accentColor: Color = ElectricCyan,
    contentDescription: String? = null,
    showLaserSweep: Boolean = false
) {
    GlassButtonInternal(
        text = text,
        onClick = onClick,
        modifier = modifier,
        variant = variant,
        enabled = enabled,
        isLoading = isLoading,
        leadingIcon = leadingIcon,
        accentColor = accentColor,
        customPrimaryBrush = null,
        contentDescription = contentDescription,
        showLaserSweep = showLaserSweep
    )
}

@Composable
private fun GlassButtonInternal(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    variant: GlassButtonVariant,
    enabled: Boolean,
    isLoading: Boolean,
    leadingIcon: (@Composable () -> Unit)?,
    accentColor: Color,
    customPrimaryBrush: Brush?,
    contentDescription: String?,
    showLaserSweep: Boolean
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !isLoading) {
            CyberGlassMotion.BUTTON_PRESSED_SCALE
        } else {
            1f
        },
        animationSpec = tween(durationMillis = CyberGlassMotion.FAST_DURATION_MS),
        label = "glass_button_scale"
    )

    val sweepTransition = rememberInfiniteTransition(label = "glass_button_sweep")
    val sweepOffset by sweepTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glass_button_sweep_offset"
    )

    val visualSpec = resolveGlassButtonVisualState(variant, enabled, isLoading)
    val shape = RoundedCornerShape(CornerRadiusButton)

    val backgroundBrush: Brush = if (!enabled) {
        Brush.horizontalGradient(
            colors = listOf(
                DisabledSlate700.copy(alpha = 0.45f),
                SubsurfaceCanvas.copy(alpha = 0.65f)
            )
        )
    } else {
        when (variant) {
            GlassButtonVariant.Primary -> customPrimaryBrush ?: Brush.horizontalGradient(
                colors = listOf(
                    PrimaryCore,
                    accentColor,
                    PrimaryCore
                )
            )
            GlassButtonVariant.Secondary -> Brush.verticalGradient(
                colors = listOf(
                    Color(0xC810203B),
                    CrystalGlassBackground
                )
            )
            GlassButtonVariant.Ghost -> Brush.verticalGradient(
                colors = listOf(
                    Color(if (isPressed) 0x33147DCC else 0x180A1528),
                    Color(if (isPressed) 0x220A1528 else 0x10050B16)
                )
            )
            GlassButtonVariant.Danger -> Brush.verticalGradient(
                colors = listOf(
                    CyberError.copy(alpha = 0.24f),
                    SubsurfaceCanvas.copy(alpha = 0.90f)
                )
            )
        }
    }

    val borderBrush: Brush = if (!enabled) {
        Brush.linearGradient(
            colors = listOf(
                CyberGlassBorderTokens.DisabledRimColor,
                CyberGlassBorderTokens.DisabledRimColor
            )
        )
    } else {
        when (variant) {
            GlassButtonVariant.Primary -> Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.62f),
                    accentColor.copy(alpha = 0.85f)
                )
            )
            GlassButtonVariant.Secondary -> DualLayerBorderBrush
            GlassButtonVariant.Ghost -> Brush.linearGradient(
                colors = listOf(
                    if (isPressed) accentColor.copy(alpha = 0.65f) else GlassBorder.copy(alpha = 0.42f),
                    GlassBorder.copy(alpha = 0.20f)
                )
            )
            GlassButtonVariant.Danger -> Brush.verticalGradient(
                colors = listOf(
                    CyberError.copy(alpha = 0.72f),
                    CyberError.copy(alpha = 0.35f)
                )
            )
        }
    }

    val labelColor = when {
        !enabled -> TextPrimaryIcy.copy(alpha = visualSpec.contentAlpha)
        variant == GlassButtonVariant.Primary -> BaseVoid
        variant == GlassButtonVariant.Secondary -> accentColor
        variant == GlassButtonVariant.Ghost -> accentColor
        variant == GlassButtonVariant.Danger -> Color(0xFFFECACA)
        else -> TextPrimaryIcy
    }

    val glowColor = when (variant) {
        GlassButtonVariant.Primary -> accentColor
        GlassButtonVariant.Danger -> CyberError
        else -> accentColor
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .fillMaxWidth()
            .height(52.dp)
            .defaultMinSize(minWidth = TouchTargetMin, minHeight = TouchTargetMin)
            .drawBehind {
                if (enabled && variant != GlassButtonVariant.Ghost) {
                    val corner = CornerRadius(CornerRadiusButton.toPx(), CornerRadiusButton.toPx())
                    // Soft ambient drop shadow
                    drawRoundRect(
                        color = GlassAmbientShadow.copy(alpha = 0.44f),
                        topLeft = Offset(0f, 3.dp.toPx()),
                        size = Size(this.size.width, this.size.height + 2.dp.toPx()),
                        cornerRadius = corner
                    )
                    if (visualSpec.hasGlow) {
                        drawRoundRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    glowColor.copy(alpha = if (variant == GlassButtonVariant.Primary) 0.24f else 0.14f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = this.size.width * 0.65f
                            ),
                            topLeft = Offset(-2.dp.toPx(), -1.dp.toPx()),
                            size = Size(this.size.width + 4.dp.toPx(), this.size.height + 6.dp.toPx()),
                            cornerRadius = corner
                        )
                    }
                }
            }
            .clip(shape)
            .background(backgroundBrush)
            .border(
                width = if (variant == GlassButtonVariant.Ghost) 0.75.dp else 1.dp,
                brush = borderBrush,
                shape = shape
            )
            .drawWithContent {
                drawContent()
                // Top specular inner glass reflection
                if (enabled) {
                    val corner = CornerRadius(CornerRadiusButton.toPx(), CornerRadiusButton.toPx())
                    val specularTopAlpha = if (variant == GlassButtonVariant.Primary) 0.36f else 0.20f
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = specularTopAlpha),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = this.size.height * 0.45f
                        ),
                        cornerRadius = corner
                    )
                }

                // Active laser sweep shimmer when enabled & not loading
                if (showLaserSweep && enabled && !isLoading && this.size.width > 0f) {
                    val bandWidth = this.size.width * 0.32f
                    val centerX = sweepOffset * this.size.width
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.30f),
                                Color.Transparent
                            ),
                            start = Offset(centerX - bandWidth, 0f),
                            end = Offset(centerX + bandWidth, this.size.height)
                        )
                    )
                }
            }
            .semantics(mergeDescendants = true) {
                role = Role.Button
                if (!contentDescription.isNullOrBlank()) {
                    this.contentDescription = contentDescription
                }
            }
            .clickable(
                enabled = enabled && !isLoading,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            GlassProgressIndicator(
                progress = null,
                style = GlassProgressStyle.Circular,
                size = 22.dp,
                strokeWidth = 2.5.dp,
                accentColor = labelColor,
                secondaryColor = if (variant == GlassButtonVariant.Primary) BaseVoid else accentColor
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                if (leadingIcon != null) {
                    CompositionLocalProvider(LocalContentColor provides labelColor) {
                        leadingIcon()
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (variant == GlassButtonVariant.Primary) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = if (variant == GlassButtonVariant.Primary) 15.sp else 14.sp,
                        letterSpacing = 0.5.sp
                    )
                )
            }
        }
    }
}

@Composable
fun CyberPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    gradient: Brush = CyberGradientPrimary,
    isLoading: Boolean = false
) {
    GlassButtonInternal(
        text = text,
        onClick = onClick,
        modifier = modifier,
        variant = GlassButtonVariant.Primary,
        enabled = enabled,
        isLoading = isLoading,
        leadingIcon = leadingIcon,
        accentColor = ElectricCyan,
        customPrimaryBrush = gradient,
        contentDescription = null,
        showLaserSweep = false
    )
}

/**
 * Tactical Glass Submit Button with continuous subtle laser sweep shimmer and proper disabled glass state.
 */
@Composable
fun CyberGlassSubmitButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    GlassButtonInternal(
        text = text,
        onClick = onClick,
        modifier = modifier,
        variant = GlassButtonVariant.Primary,
        enabled = enabled,
        isLoading = isLoading,
        leadingIcon = leadingIcon,
        accentColor = ElectricCyan,
        customPrimaryBrush = Brush.horizontalGradient(
            colors = listOf(
                PrimaryCore,
                ElectricCyan,
                PrimaryCore
            )
        ),
        contentDescription = null,
        showLaserSweep = true
    )
}

@Composable
fun CyberSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    isLoading: Boolean = false
) {
    GlassButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        variant = GlassButtonVariant.Secondary,
        enabled = enabled,
        isLoading = isLoading,
        leadingIcon = leadingIcon,
        accentColor = CyberCyan
    )
}

@Composable
fun CyberTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = CyberCyan,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = tween(durationMillis = CyberGlassMotion.FAST_DURATION_MS),
        label = "text_button_scale"
    )
    val shape = RoundedCornerShape(CornerRadiusButton)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .defaultMinSize(minWidth = TouchTargetMin, minHeight = TouchTargetMin)
            .clip(shape)
            .background(
                if (isPressed && enabled) color.copy(alpha = 0.14f) else Color.Transparent
            )
            .then(
                if (isPressed && enabled) {
                    Modifier.border(0.75.dp, color.copy(alpha = 0.35f), shape)
                } else {
                    Modifier
                }
            )
            .semantics(mergeDescendants = true) {
                role = Role.Button
            }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (enabled) color else TextPrimaryIcy.copy(alpha = 0.42f),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
        )
    }
}

@Preview(name = "Cyber Buttons Preview", showBackground = true, backgroundColor = 0xFF050B16)
@Composable
fun CyberButtonsPreview() {
    CybernexusTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CyberPrimaryButton(text = "Primary Action", onClick = {})
            CyberGlassSubmitButton(text = "Glass Submit Sweep", onClick = {})
            CyberSecondaryButton(text = "Secondary Action", onClick = {})
            GlassButton(text = "Ghost Action", onClick = {}, variant = GlassButtonVariant.Ghost)
            GlassButton(text = "Danger Action", onClick = {}, variant = GlassButtonVariant.Danger)
            CyberTextButton(text = "Text Button", onClick = {})
        }
    }
}
