package com.cybernexus.ai.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CrystalGlassBackground
import com.cybernexus.ai.ui.theme.CrystalGlassBorder
import com.cybernexus.ai.ui.theme.CyberGlassBorderTokens
import com.cybernexus.ai.ui.theme.CyberGlassMotion
import com.cybernexus.ai.ui.theme.CybernexusTheme
import com.cybernexus.ai.ui.theme.DisabledSlate700
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.GlassAmbientShadow
import com.cybernexus.ai.ui.theme.SubsurfaceCanvas
import com.cybernexus.ai.ui.theme.TextPrimaryIcy
import com.cybernexus.ai.ui.theme.TouchTargetMin

/**
 * 3D Glassmorphism circular/shaped icon button enforcing WCAG 2.2 >= 48dp minimum touch targets,
 * layered ambient shadows, specular bevel reflection, and optional active glow.
 */
@Composable
fun GlassIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    active: Boolean = false,
    size: Dp = TouchTargetMin,
    accentColor: Color = ElectricCyan,
    shape: Shape = CircleShape,
    content: @Composable () -> Unit
) {
    val effectiveSize = size.coerceAtLeast(TouchTargetMin)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.93f else 1f,
        animationSpec = tween(durationMillis = CyberGlassMotion.FAST_DURATION_MS),
        label = "glass_icon_button_scale"
    )
    val containerAlpha = if (enabled) 1f else 0.42f

    val rimColor = when {
        !enabled -> CyberGlassBorderTokens.DisabledRimColor
        active -> accentColor.copy(alpha = 0.72f)
        else -> CrystalGlassBorder
    }

    val surfaceBrush = if (active && enabled) {
        Brush.verticalGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.24f),
                CrystalGlassBackground
            )
        )
    } else if (enabled) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xD90E1D36),
                SubsurfaceCanvas.copy(alpha = 0.88f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                DisabledSlate700.copy(alpha = 0.35f),
                SubsurfaceCanvas.copy(alpha = 0.45f)
            )
        )
    }

    val iconTint = when {
        !enabled -> TextPrimaryIcy.copy(alpha = 0.45f)
        active -> accentColor
        else -> TextPrimaryIcy
    }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = TouchTargetMin, minHeight = TouchTargetMin)
            .size(effectiveSize)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = containerAlpha
            }
            .drawBehind {
                // Soft ambient shadow
                drawCircle(
                    color = GlassAmbientShadow.copy(alpha = 0.40f),
                    radius = this.size.minDimension * 0.52f,
                    center = center.copy(y = center.y + 2.dp.toPx())
                )
                // Active refraction halo
                if (active && enabled) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.30f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = this.size.minDimension * 0.68f
                        ),
                        radius = this.size.minDimension * 0.68f,
                        center = center
                    )
                }
            }
            .clip(shape)
            .background(surfaceBrush)
            .border(1.dp, rimColor, shape)
            .cyberSpecularHighlight(
                highlightColor = if (enabled) BorderHighlight else Color.Transparent,
                strokeWidth = 1.dp,
                cornerRadius = effectiveSize / 2f
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .semantics {
                this.contentDescription = contentDescription
                this.role = Role.Button
            },
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides iconTint) {
            content()
        }
    }
}

@Preview(name = "GlassIconButton Preview", showBackground = true, backgroundColor = 0xFF050B16)
@Composable
fun GlassIconButtonPreview() {
    CybernexusTheme {
        Row(modifier = Modifier.padding(16.dp)) {
            GlassIconButton(onClick = {}, contentDescription = "Idle icon") {
                Text("⚙", color = TextPrimaryIcy)
            }
            Spacer(Modifier.width(12.dp))
            GlassIconButton(onClick = {}, contentDescription = "Active icon", active = true) {
                Text("✦", color = ElectricCyan)
            }
            Spacer(Modifier.width(12.dp))
            GlassIconButton(onClick = {}, contentDescription = "Disabled icon", enabled = false) {
                Text("⚙", color = TextPrimaryIcy)
            }
        }
    }
}
