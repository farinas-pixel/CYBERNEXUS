package com.cybernexus.ai.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import com.cybernexus.ai.ui.theme.BaseVoid
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CardPaddingInner
import com.cybernexus.ai.ui.theme.CornerRadiusLarge
import com.cybernexus.ai.ui.theme.CornerRadiusMedium
import com.cybernexus.ai.ui.theme.CrystalGlassBackground
import com.cybernexus.ai.ui.theme.CrystalGlassBorder
import com.cybernexus.ai.ui.theme.CyberCyan
import com.cybernexus.ai.ui.theme.CyberGradientCardBorder
import com.cybernexus.ai.ui.theme.CyberGlassElevation
import com.cybernexus.ai.ui.theme.CyberGlassMotion
import com.cybernexus.ai.ui.theme.CyberNavyCard
import com.cybernexus.ai.ui.theme.CybernexusTheme
import com.cybernexus.ai.ui.theme.DualLayerBorderBrush
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.GlassAmbientShadow
import com.cybernexus.ai.ui.theme.GlassBorder
import com.cybernexus.ai.ui.theme.GlassCard
import com.cybernexus.ai.ui.theme.GlassInnerShadow
import com.cybernexus.ai.ui.theme.MicroGridLine
import com.cybernexus.ai.ui.theme.SubsurfaceCanvas
import com.cybernexus.ai.ui.theme.TextPrimaryIcy
import com.cybernexus.ai.ui.theme.TextMutedTelemetry

enum class GlassElevation {
    Subtle,
    Standard,
    Elevated,
    Hero
}

/**
 * Pure helper mapping [GlassElevation] tiers to ambient drop-shadow offset/spread in Dp.
 */
fun resolveGlassElevationDp(elevation: GlassElevation): Dp = when (elevation) {
    GlassElevation.Subtle -> 2.dp
    GlassElevation.Standard -> 6.dp
    GlassElevation.Elevated -> 10.dp
    GlassElevation.Hero -> CyberGlassElevation.Level4Floating
}

/**
 * Draws multi-layer native Compose ambient drop shadows beneath floating glass surfaces (minSdk = 26).
 */
fun Modifier.glassAmbientShadow(
    elevation: GlassElevation = GlassElevation.Standard,
    cornerRadius: Dp = CornerRadiusLarge,
    glowColor: Color? = null
): Modifier = this.drawBehind {
    val elevationPx = resolveGlassElevationDp(elevation).toPx().coerceAtLeast(0f)
    if (elevationPx <= 0f || size.width <= 0f || size.height <= 0f) return@drawBehind
    val radiusPx = cornerRadius.toPx().coerceAtLeast(0f)

    // Outer diffuse shadow layer
    val spreadOuter = elevationPx * 0.45f
    drawRoundRect(
        color = GlassAmbientShadow.copy(alpha = 0.22f),
        topLeft = Offset(-spreadOuter * 0.5f, elevationPx * 0.45f),
        size = Size(size.width + spreadOuter, size.height + elevationPx * 0.55f),
        cornerRadius = CornerRadius(radiusPx + spreadOuter * 0.5f, radiusPx + spreadOuter * 0.5f)
    )

    // Tighter contact shadow layer
    val spreadInner = elevationPx * 0.18f
    drawRoundRect(
        color = GlassAmbientShadow.copy(alpha = 0.36f),
        topLeft = Offset(-spreadInner * 0.5f, elevationPx * 0.25f),
        size = Size(size.width + spreadInner, size.height + elevationPx * 0.25f),
        cornerRadius = CornerRadius(radiusPx + spreadInner * 0.4f, radiusPx + spreadInner * 0.4f)
    )

    // Optional subtle cyan/violet ambient refraction aura for elevated/hero glass
    if (glowColor != null && (elevation == GlassElevation.Elevated || elevation == GlassElevation.Hero)) {
        val auraAlpha = if (elevation == GlassElevation.Hero) 0.14f else 0.08f
        drawRoundRect(
            brush = Brush.radialGradient(
                colors = listOf(glowColor.copy(alpha = auraAlpha), Color.Transparent),
                center = Offset(size.width * 0.5f, size.height * 0.35f),
                radius = maxOf(size.width, size.height) * 0.85f
            ),
            topLeft = Offset(-elevationPx * 0.35f, -elevationPx * 0.2f),
            size = Size(size.width + elevationPx * 0.7f, size.height + elevationPx * 0.7f),
            cornerRadius = CornerRadius(radiusPx + elevationPx * 0.35f, radiusPx + elevationPx * 0.35f)
        )
    }
}

/**
 * Draws subtle inner glass depth gradients (recessed top/left shadow or elevated bottom thickness).
 */
fun Modifier.glassInnerDepth(
    cornerRadius: Dp = CornerRadiusLarge,
    isRecessed: Boolean = false
): Modifier = this.drawWithContent {
    drawContent()
    if (size.width <= 0f || size.height <= 0f) return@drawWithContent
    val radiusPx = cornerRadius.toPx().coerceAtLeast(0f)

    if (isRecessed) {
        val shadowDepthY = minOf(size.height * 0.35f, 8.dp.toPx())
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(GlassInnerShadow.copy(alpha = 0.58f), Color.Transparent),
                startY = 0f,
                endY = shadowDepthY
            ),
            cornerRadius = CornerRadius(radiusPx, radiusPx)
        )
        val shadowDepthX = minOf(size.width * 0.2f, 6.dp.toPx())
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(GlassInnerShadow.copy(alpha = 0.35f), Color.Transparent),
                startX = 0f,
                endX = shadowDepthX
            ),
            cornerRadius = CornerRadius(radiusPx, radiusPx)
        )
        // Subtle lower catch-light edge
        val strokePx = 1.dp.toPx()
        drawLine(
            color = BorderHighlight.copy(alpha = 0.18f),
            start = Offset(radiusPx.coerceAtMost(size.width * 0.25f), size.height - strokePx * 0.5f),
            end = Offset((size.width - radiusPx).coerceAtLeast(size.width * 0.75f), size.height - strokePx * 0.5f),
            strokeWidth = strokePx
        )
    } else {
        // Subtle lower inner bevel thickness shadow for floating glass plates
        val strokePx = 1.dp.toPx()
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, GlassInnerShadow.copy(alpha = 0.45f)),
                startY = (size.height - 6.dp.toPx()).coerceAtLeast(0f),
                endY = size.height
            ),
            topLeft = Offset(strokePx * 0.5f, strokePx * 0.5f),
            size = Size((size.width - strokePx).coerceAtLeast(0f), (size.height - strokePx).coerceAtLeast(0f)),
            cornerRadius = CornerRadius(radiusPx, radiusPx),
            style = Stroke(width = strokePx)
        )
    }
}

/**
 * Applies a tactical micro-grid background mesh representing the Level 0 Base Void.
 */
fun Modifier.cyberMicroGrid(
    gridSize: Dp = 16.dp,
    gridColor: Color = MicroGridLine,
    backgroundColor: Color = BaseVoid
): Modifier = this.drawBehind {
    if (backgroundColor != Color.Transparent) {
        drawRect(backgroundColor)
    }
    val step = gridSize.toPx()
    val width = size.width
    val height = size.height

    if (step < 2f || width <= 0f || height <= 0f) return@drawBehind

    var x = 0f
    while (x <= width) {
        drawLine(
            color = gridColor,
            start = Offset(x, 0f),
            end = Offset(x, height),
            strokeWidth = 1f
        )
        x += step
    }

    var y = 0f
    while (y <= height) {
        drawLine(
            color = gridColor,
            start = Offset(0f, y),
            end = Offset(width, y),
            strokeWidth = 1f
        )
        y += step
    }
}

/**
 * Draws a specular top-edge highlight inset reflection line across the upper boundary of a glass surface.
 * When cornerRadius is greater than 0, hugs the rounded upper contour using an inset gradient stroke.
 */
fun Modifier.cyberSpecularHighlight(
    highlightColor: Color = BorderHighlight,
    strokeWidth: Dp = 1.dp,
    cornerRadius: Dp = 0.dp
): Modifier = this.drawWithContent {
    drawContent()
    val strokePx = strokeWidth.toPx().coerceAtLeast(0f)
    if (strokePx <= 0f || size.width <= 0f || size.height <= 0f) return@drawWithContent

    val radiusPx = cornerRadius.toPx().coerceAtLeast(0f)
    if (radiusPx > 0f) {
        val highlightBrush = Brush.verticalGradient(
            colors = listOf(highlightColor, Color.Transparent),
            startY = 0f,
            endY = (strokePx * 3f + radiusPx * 0.5f).coerceAtLeast(strokePx * 2f)
        )
        drawRoundRect(
            brush = highlightBrush,
            topLeft = Offset(strokePx / 2f, strokePx / 2f),
            size = Size(
                width = (size.width - strokePx).coerceAtLeast(0f),
                height = (size.height - strokePx).coerceAtLeast(0f)
            ),
            cornerRadius = CornerRadius(radiusPx, radiusPx),
            style = Stroke(width = strokePx)
        )
    } else {
        drawLine(
            color = highlightColor,
            start = Offset(0f, strokePx / 2f),
            end = Offset(size.width, strokePx / 2f),
            strokeWidth = strokePx
        )
    }
}

/**
 * Draws tactical 1px micro-brackets on the top-left and bottom-right corners.
 */
fun Modifier.cyberMicroBrackets(
    bracketColor: Color = ElectricCyan,
    bracketLength: Dp = 8.dp,
    strokeWidth: Dp = 1.dp,
    inset: Dp = 0.dp
): Modifier = this.drawWithContent {
    drawContent()
    val lengthPx = bracketLength.toPx().coerceAtLeast(0f)
    val strokePx = strokeWidth.toPx().coerceAtLeast(0f)
    val insetPx = inset.toPx().coerceAtLeast(0f)
    if (lengthPx <= 0f || strokePx <= 0f || size.width <= 0f || size.height <= 0f) return@drawWithContent

    val w = size.width
    val h = size.height
    val actualLengthX = lengthPx.coerceAtMost((w - insetPx * 2f).coerceAtLeast(0f) / 2f)
    val actualLengthY = lengthPx.coerceAtMost((h - insetPx * 2f).coerceAtLeast(0f) / 2f)
    if (actualLengthX <= 0f || actualLengthY <= 0f) return@drawWithContent

    // Top-left bracket
    val left = insetPx
    val top = insetPx
    drawLine(
        color = bracketColor,
        start = Offset(left, top + strokePx / 2f),
        end = Offset(left + actualLengthX, top + strokePx / 2f),
        strokeWidth = strokePx
    )
    drawLine(
        color = bracketColor,
        start = Offset(left + strokePx / 2f, top),
        end = Offset(left + strokePx / 2f, top + actualLengthY),
        strokeWidth = strokePx
    )

    // Bottom-right bracket
    val right = w - insetPx
    val bottom = h - insetPx
    drawLine(
        color = bracketColor,
        start = Offset(right - actualLengthX, bottom - strokePx / 2f),
        end = Offset(right, bottom - strokePx / 2f),
        strokeWidth = strokePx
    )
    drawLine(
        color = bracketColor,
        start = Offset(right - strokePx / 2f, bottom - actualLengthY),
        end = Offset(right - strokePx / 2f, bottom),
        strokeWidth = strokePx
    )
}

/**
 * Primary R2 3D Glassmorphism Card container featuring layered translucent surfaces,
 * soft ambient shadows, specular top-edge highlights, and press-depth interaction.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    elevation: GlassElevation = GlassElevation.Standard,
    cornerRadius: Dp = CornerRadiusLarge,
    shape: Shape = RoundedCornerShape(cornerRadius),
    borderBrush: Brush = DualLayerBorderBrush,
    containerColor: Color = CrystalGlassBackground,
    contentPadding: PaddingValues = PaddingValues(CardPaddingInner),
    hasSpecularHighlight: Boolean = true,
    hasMicroBrackets: Boolean = false,
    bracketColor: Color = ElectricCyan,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) CyberGlassMotion.PRESSED_SCALE else 1f,
        animationSpec = tween(durationMillis = CyberGlassMotion.FAST_DURATION_MS),
        label = "glass_card_scale"
    )

    val sheenBrush = remember(containerColor) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0x18F1F7FF),
                Color.Transparent,
                Color(0x30020612)
            )
        )
    }

    var cardModifier = modifier
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .fillMaxWidth()
        .glassAmbientShadow(
            elevation = elevation,
            cornerRadius = cornerRadius,
            glowColor = bracketColor
        )

    if (hasMicroBrackets) {
        cardModifier = cardModifier.cyberMicroBrackets(bracketColor = bracketColor)
    }

    cardModifier = cardModifier
        .clip(shape)
        .background(containerColor)
        .background(sheenBrush)
        .border(1.dp, borderBrush, shape)
        .glassInnerDepth(cornerRadius = cornerRadius, isRecessed = false)

    if (hasSpecularHighlight) {
        cardModifier = cardModifier.cyberSpecularHighlight(
            highlightColor = BorderHighlight,
            cornerRadius = cornerRadius
        )
    }

    val finalModifier = if (onClick != null) {
        cardModifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    } else {
        cardModifier
    }

    Column(
        modifier = finalModifier.padding(contentPadding),
        content = content
    )
}

/**
 * Modern glassmorphic card container with subtle frosted borders, specular top-edge highlight,
 * and optional micro-bracket tactical accents.
 */
@Composable
fun CyberGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = CornerRadiusLarge,
    borderBrush: Brush = CyberGradientCardBorder,
    backgroundColor: Color = GlassCard,
    hasSpecularHighlight: Boolean = true,
    hasMicroBrackets: Boolean = false,
    bracketColor: Color = ElectricCyan,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    GlassCard(
        modifier = modifier,
        elevation = GlassElevation.Standard,
        cornerRadius = cornerRadius,
        borderBrush = borderBrush,
        containerColor = backgroundColor,
        contentPadding = PaddingValues(16.dp),
        hasSpecularHighlight = hasSpecularHighlight,
        hasMicroBrackets = hasMicroBrackets,
        bracketColor = bracketColor,
        onClick = onClick,
        content = content
    )
}

/**
 * Genuine 3D Crystal Glassmorphism container adhering to the Stitch Design System:
 * - Recessed void/subsurface canvas compatibility
 * - Glass core plate: rgba(10, 21, 40, 0.65)
 * - Dual-layer border brush with Electric Cyan and AI Violet
 * - Specular top-edge highlight inset (BorderHighlight)
 * - Corner micro-brackets
 */
@Composable
fun CyberCrystalGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    borderBrush: Brush = DualLayerBorderBrush,
    backgroundColor: Color = CrystalGlassBackground,
    hasSpecularHighlight: Boolean = true,
    hasMicroBrackets: Boolean = true,
    bracketColor: Color = ElectricCyan,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    GlassCard(
        modifier = modifier,
        elevation = GlassElevation.Elevated,
        cornerRadius = cornerRadius,
        borderBrush = borderBrush,
        containerColor = backgroundColor,
        contentPadding = PaddingValues(16.dp),
        hasSpecularHighlight = hasSpecularHighlight,
        hasMicroBrackets = hasMicroBrackets,
        bracketColor = bracketColor,
        onClick = onClick,
        content = content
    )
}

/**
 * Interactive feature card for the Nexus Command Centre Dashboard.
 */
@Composable
fun CyberFeatureCard(
    title: String,
    description: String,
    badgeText: String,
    badgeColor: Color = CyberCyan,
    iconIndicator: String = "🛡️",
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.padding(vertical = 6.dp),
        elevation = GlassElevation.Elevated,
        cornerRadius = CornerRadiusLarge,
        borderBrush = DualLayerBorderBrush,
        containerColor = CrystalGlassBackground,
        bracketColor = badgeColor,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Recessed 3D Glass Icon Well
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(CornerRadiusMedium))
                    .background(SubsurfaceCanvas)
                    .border(1.dp, CrystalGlassBorder, RoundedCornerShape(CornerRadiusMedium))
                    .glassInnerDepth(cornerRadius = CornerRadiusMedium, isRecessed = true)
                    .cyberSpecularHighlight(
                        highlightColor = BorderHighlight.copy(alpha = 0.28f),
                        cornerRadius = CornerRadiusMedium
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = iconIndicator,
                    fontSize = 20.sp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        color = TextPrimaryIcy,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    CyberMiniBadge(text = badgeText, color = badgeColor)
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = description,
                    color = TextMutedTelemetry,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // 3D Glass Arrow Medallion
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ElectricCyan.copy(alpha = 0.22f),
                                CyberNavyCard.copy(alpha = 0.85f)
                            )
                        )
                    )
                    .border(1.dp, ElectricCyan.copy(alpha = 0.45f), CircleShape)
                    .cyberSpecularHighlight(
                        highlightColor = BorderHighlight,
                        cornerRadius = 16.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(12.dp)) {
                    val path = Path().apply {
                        moveTo(size.width * 0.3f, size.height * 0.2f)
                        lineTo(size.width * 0.72f, size.height * 0.5f)
                        lineTo(size.width * 0.3f, size.height * 0.8f)
                    }
                    drawPath(
                        path = path,
                        color = ElectricCyan,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
        }
    }
}

@Preview(name = "CyberFeatureCard Preview", showBackground = true, backgroundColor = 0xFF070B14)
@Composable
fun CyberFeatureCardPreview() {
    CybernexusTheme {
        CyberFeatureCard(
            title = "Link Intelligence",
            description = "Multi-tier heuristic scanner analyzing URL anomalies and spoofing.",
            badgeText = "AI Active",
            badgeColor = CyberCyan,
            iconIndicator = "🔗",
            onClick = {}
        )
    }
}

@Preview(name = "CyberGlassCard Preview", showBackground = true, backgroundColor = 0xFF070B14)
@Composable
fun CyberGlassCardPreview() {
    CybernexusTheme {
        CyberGlassCard {
            Text(
                text = "Hardware Telemetry Engine",
                color = TextPrimaryIcy,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Sub-millisecond hardware cryptographic assurance.",
                color = TextMutedTelemetry,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Preview(name = "CyberCrystalGlassCard Preview", showBackground = true, backgroundColor = 0xFF050B16)
@Composable
fun CyberCrystalGlassCardPreview() {
    CybernexusTheme {
        Box(
            modifier = Modifier
                .padding(16.dp)
                .cyberMicroGrid()
        ) {
            CyberCrystalGlassCard {
                Text(
                    text = "3D Crystal Glass Card",
                    color = TextPrimaryIcy,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Real 3D Crystal Glassmorphism with dual-layer border and specular top-edge.",
                    color = TextMutedTelemetry,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
