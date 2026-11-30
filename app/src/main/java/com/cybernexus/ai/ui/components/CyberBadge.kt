package com.cybernexus.ai.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CornerRadiusMedium
import com.cybernexus.ai.ui.theme.CornerRadiusPill
import com.cybernexus.ai.ui.theme.CornerRadiusSmall
import com.cybernexus.ai.ui.theme.CyberCyan
import com.cybernexus.ai.ui.theme.CyberError
import com.cybernexus.ai.ui.theme.CyberGlassBorderTokens
import com.cybernexus.ai.ui.theme.CyberGlassMotion
import com.cybernexus.ai.ui.theme.CyberGlassOpacity
import com.cybernexus.ai.ui.theme.CyberSuccess
import com.cybernexus.ai.ui.theme.CyberViolet
import com.cybernexus.ai.ui.theme.CybernexusTheme
import com.cybernexus.ai.ui.theme.DisabledSlate700
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.GlassBorder
import com.cybernexus.ai.ui.theme.PrimaryCore
import com.cybernexus.ai.ui.theme.SubsurfaceCanvas
import com.cybernexus.ai.ui.theme.TextMutedTelemetry
import com.cybernexus.ai.ui.theme.TextPrimaryIcy

/**
 * 3D Glassmorphism Chip supporting both static badge display and interactive filter/tab selection
 * with radial active illumination, top specular edge highlight, and press scale feedback.
 */
@Composable
fun GlassChip(
    label: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    accentColor: Color = ElectricCyan,
    leadingIcon: (@Composable () -> Unit)? = null,
    leadingDot: Boolean = false,
    shape: Shape = RoundedCornerShape(CornerRadiusPill)
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed && enabled) 0.96f else 1f,
        animationSpec = tween(durationMillis = CyberGlassMotion.FAST_DURATION_MS),
        label = "glass_chip_scale"
    )

    val containerAlpha = if (enabled) 1f else CyberGlassOpacity.DISABLED_CONTENT

    val bgBrush = when {
        !enabled -> Brush.verticalGradient(
            colors = listOf(
                DisabledSlate700.copy(alpha = 0.28f),
                SubsurfaceCanvas.copy(alpha = 0.45f)
            )
        )
        selected -> Brush.verticalGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.28f),
                PrimaryCore.copy(alpha = 0.16f)
            )
        )
        else -> Brush.verticalGradient(
            colors = listOf(
                Color(0x990D1C36),
                SubsurfaceCanvas.copy(alpha = 0.72f)
            )
        )
    }

    val borderColor = when {
        !enabled -> CyberGlassBorderTokens.DisabledRimColor
        selected -> accentColor.copy(alpha = 0.85f)
        else -> GlassBorder.copy(alpha = 0.48f)
    }

    val contentColor = when {
        !enabled -> TextMutedTelemetry.copy(alpha = 0.5f)
        selected -> TextPrimaryIcy
        else -> TextMutedTelemetry
    }

    var chipModifier = modifier
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            alpha = containerAlpha
        }
        .then(
            if (onClick != null) Modifier.defaultMinSize(minHeight = 38.dp) else Modifier
        )
        .drawBehind {
            if (selected && enabled) {
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.24f), Color.Transparent),
                        center = center,
                        radius = maxOf(size.width, size.height) * 0.72f
                    ),
                    cornerRadius = CornerRadius(CornerRadiusPill.toPx(), CornerRadiusPill.toPx())
                )
            }
        }
        .clip(shape)
        .background(bgBrush)
        .border(1.dp, borderColor, shape)
        .cyberSpecularHighlight(
            highlightColor = if (selected && enabled) BorderHighlight.copy(alpha = 0.5f) else BorderHighlight.copy(alpha = 0.22f),
            strokeWidth = 0.75.dp,
            cornerRadius = CornerRadiusPill
        )

    if (onClick != null) {
        chipModifier = chipModifier
            .semantics(mergeDescendants = true) {
                this.role = Role.Tab
                this.selected = selected
            }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    }

    Row(
        modifier = chipModifier.padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (leadingDot) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (enabled) accentColor else DisabledSlate700)
            )
            Spacer(modifier = Modifier.width(6.dp))
        } else if (leadingIcon != null) {
            CompositionLocalProvider(LocalContentColor provides if (selected) accentColor else contentColor) {
                leadingIcon()
            }
            Spacer(modifier = Modifier.width(6.dp))
        }

        Text(
            text = label,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 11.5.sp
            )
        )
    }
}

@Composable
fun CyberMiniBadge(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = CyberCyan
) {
    val shape = RoundedCornerShape(CornerRadiusSmall)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        color.copy(alpha = 0.20f),
                        color.copy(alpha = 0.10f)
                    )
                )
            )
            .border(0.75.dp, color.copy(alpha = 0.45f), shape)
            .cyberSpecularHighlight(
                highlightColor = BorderHighlight.copy(alpha = 0.30f),
                strokeWidth = 0.75.dp,
                cornerRadius = CornerRadiusSmall
            )
            .padding(horizontal = 7.dp, vertical = 2.5.dp)
    ) {
        Text(
            text = text,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
fun CyberStatusChip(
    text: String,
    isOperational: Boolean,
    modifier: Modifier = Modifier,
    activeColor: Color = CyberSuccess
) {
    val indicatorColor = if (isOperational) activeColor else MaterialTheme.colorScheme.error
    val shape = RoundedCornerShape(CornerRadiusMedium)

    Row(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        indicatorColor.copy(alpha = 0.18f),
                        SubsurfaceCanvas.copy(alpha = 0.75f)
                    )
                )
            )
            .border(1.dp, indicatorColor.copy(alpha = 0.45f), shape)
            .cyberSpecularHighlight(
                highlightColor = BorderHighlight.copy(alpha = 0.28f),
                strokeWidth = 0.75.dp,
                cornerRadius = CornerRadiusMedium
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(indicatorColor)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            color = indicatorColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp
            )
        )
    }
}

@Composable
fun CyberPhasePill(
    phaseLabel: String,
    modifier: Modifier = Modifier,
    color: Color = CyberCyan
) {
    val shape = RoundedCornerShape(CornerRadiusPill)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        color.copy(alpha = 0.22f),
                        color.copy(alpha = 0.11f)
                    )
                )
            )
            .border(1.dp, color.copy(alpha = 0.48f), shape)
            .cyberSpecularHighlight(
                highlightColor = BorderHighlight.copy(alpha = 0.35f),
                strokeWidth = 0.75.dp,
                cornerRadius = CornerRadiusPill
            )
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = phaseLabel,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        )
    }
}

@Preview(name = "CyberBadges Showcase Preview", showBackground = true, backgroundColor = 0xFF050B16)
@Composable
fun CyberBadgesPreview() {
    CybernexusTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassChip(label = "All Threats", selected = true, onClick = {}, leadingDot = true)
            CyberMiniBadge(text = "ACTIVE AI", color = CyberCyan)
            CyberMiniBadge(text = "CRITICAL", color = CyberError)
            CyberStatusChip(text = "Verified", isOperational = true)
            CyberPhasePill(phaseLabel = "PHASE 1", color = CyberViolet)
        }
    }
}
