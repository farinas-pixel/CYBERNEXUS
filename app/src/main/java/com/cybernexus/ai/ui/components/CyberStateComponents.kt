package com.cybernexus.ai.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.ui.theme.AiViolet
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CornerRadiusButton
import com.cybernexus.ai.ui.theme.CornerRadiusLarge
import com.cybernexus.ai.ui.theme.CyberCyan
import com.cybernexus.ai.ui.theme.CyberError
import com.cybernexus.ai.ui.theme.CybernexusTheme
import com.cybernexus.ai.ui.theme.DualLayerBorderBrush
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.SubsurfaceCanvas
import com.cybernexus.ai.ui.theme.TextMutedTelemetry
import com.cybernexus.ai.ui.theme.TextPrimaryIcy

/**
 * 3D Glassmorphism Loading State with concentric pulsing aura rings and [GlassProgressIndicator].
 */
@Composable
fun GlassLoadingState(
    message: String? = null,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    accentColor: Color = ElectricCyan,
    indicatorSize: Dp = 48.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "glass_loading_pulse")
    val pulseAnim by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glass_loading_alpha"
    )

    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(indicatorSize + 24.dp)) {
                val maxR = size.minDimension / 2f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.18f * pulseAnim),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxR
                    ),
                    radius = maxR,
                    center = center
                )
                drawCircle(
                    color = accentColor.copy(alpha = 0.25f * pulseAnim),
                    radius = maxR * 0.88f,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            GlassProgressIndicator(
                progress = null,
                style = GlassProgressStyle.Circular,
                size = indicatorSize,
                strokeWidth = 3.5.dp,
                accentColor = accentColor,
                secondaryColor = AiViolet
            )
        }

        if (!message.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = message,
                color = TextPrimaryIcy,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp
                ),
                textAlign = TextAlign.Center
            )
        }

        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = TextMutedTelemetry,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * 3D Glassmorphism Empty State hosted inside an elevated [GlassCard] with a luminous 60dp medallion
 * and optional primary CTA button.
 */
@Composable
fun GlassEmptyState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    iconText: String? = null,
    icon: (@Composable () -> Unit)? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    accentColor: Color = ElectricCyan
) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        elevation = GlassElevation.Elevated,
        cornerRadius = CornerRadiusLarge,
        bracketColor = accentColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.20f),
                                SubsurfaceCanvas
                            )
                        )
                    )
                    .border(1.dp, DualLayerBorderBrush, CircleShape)
                    .cyberSpecularHighlight(
                        highlightColor = BorderHighlight,
                        cornerRadius = 30.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    icon != null -> icon()
                    !iconText.isNullOrBlank() -> Text(text = iconText, fontSize = 26.sp)
                    else -> {
                        // Crisp Canvas-drawn shield/radar-search glyph
                        Canvas(modifier = Modifier.size(26.dp)) {
                            val cx = size.width * 0.44f
                            val cy = size.height * 0.44f
                            val r = size.minDimension * 0.28f
                            drawCircle(
                                color = accentColor,
                                radius = r,
                                center = Offset(cx, cy),
                                style = Stroke(width = 2.dp.toPx())
                            )
                            drawLine(
                                color = accentColor,
                                start = Offset(cx + r * 0.72f, cy + r * 0.72f),
                                end = Offset(size.width * 0.85f, size.height * 0.85f),
                                strokeWidth = 2.4.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                color = TextPrimaryIcy,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = description,
                color = TextMutedTelemetry,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                ),
                modifier = Modifier.padding(horizontal = 16.dp),
                textAlign = TextAlign.Center
            )

            if (!actionLabel.isNullOrBlank() && onActionClick != null) {
                Spacer(modifier = Modifier.height(16.dp))
                GlassButton(
                    text = actionLabel,
                    onClick = onActionClick,
                    variant = GlassButtonVariant.Primary,
                    accentColor = accentColor,
                    modifier = Modifier.fillMaxWidth(0.78f)
                )
            }
        }
    }
}

/**
 * Restrained 3D Glassmorphism Error Banner with layered dark navy + translucent crimson glass,
 * Canvas warning medallion, optional retry CTA, and optional dismiss icon action.
 */
@Composable
fun GlassErrorState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    retryLabel: String = "Retry",
    onDismiss: (() -> Unit)? = null,
    accentColor: Color = CyberError
) {
    val shape = RoundedCornerShape(CornerRadiusButton)
    val rimBrush = Brush.horizontalGradient(
        colors = listOf(
            BorderHighlight.copy(alpha = 0.55f),
            accentColor.copy(alpha = 0.55f),
            BorderHighlight.copy(alpha = 0.45f)
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .glassAmbientShadow(
                elevation = GlassElevation.Standard,
                cornerRadius = CornerRadiusButton,
                glowColor = accentColor
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SubsurfaceCanvas,
                        Color(0xE6070D1A)
                    )
                )
            )
            .background(accentColor.copy(alpha = 0.14f))
            .border(1.dp, accentColor.copy(alpha = 0.45f), shape)
            .border(0.75.dp, rimBrush, shape)
            .cyberSpecularHighlight(
                highlightColor = BorderHighlight.copy(alpha = 0.45f),
                cornerRadius = CornerRadiusButton
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            // 3D Glass Alert Medallion with Canvas warning triangle
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.28f),
                                SubsurfaceCanvas
                            )
                        )
                    )
                    .border(1.dp, accentColor.copy(alpha = 0.72f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(18.dp)) {
                    val triangle = Path().apply {
                        moveTo(size.width * 0.5f, size.height * 0.12f)
                        lineTo(size.width * 0.90f, size.height * 0.85f)
                        lineTo(size.width * 0.10f, size.height * 0.85f)
                        close()
                    }
                    drawPath(
                        path = triangle,
                        color = accentColor,
                        style = Stroke(
                            width = 1.8.dp.toPx(),
                            join = StrokeJoin.Round
                        )
                    )
                    drawLine(
                        color = accentColor,
                        start = Offset(size.width * 0.5f, size.height * 0.38f),
                        end = Offset(size.width * 0.5f, size.height * 0.60f),
                        strokeWidth = 1.8.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = accentColor,
                        radius = 1.2.dp.toPx(),
                        center = Offset(size.width * 0.5f, size.height * 0.73f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = TextPrimaryIcy,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message,
                    color = TextMutedTelemetry,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                )

                if (onRetry != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    GlassButton(
                        text = retryLabel,
                        onClick = onRetry,
                        variant = GlassButtonVariant.Danger,
                        accentColor = accentColor,
                        modifier = Modifier.fillMaxWidth(0.65f)
                    )
                }
            }

            if (onDismiss != null) {
                Spacer(modifier = Modifier.width(6.dp))
                GlassIconButton(
                    onClick = onDismiss,
                    contentDescription = "Dismiss error",
                    accentColor = accentColor
                ) {
                    Canvas(modifier = Modifier.size(12.dp)) {
                        val stroke = 1.8.dp.toPx()
                        drawLine(
                            color = TextPrimaryIcy,
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height),
                            strokeWidth = stroke,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = TextPrimaryIcy,
                            start = Offset(size.width, 0f),
                            end = Offset(0f, size.height),
                            strokeWidth = stroke,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}

/**
 * Centralized pulsating neon loading indicator with optional descriptive status message.
 */
@Composable
fun CyberLoadingIndicator(
    modifier: Modifier = Modifier,
    message: String? = null,
    color: Color = CyberCyan,
    size: Dp = 44.dp
) {
    GlassLoadingState(
        message = message,
        modifier = modifier,
        accentColor = color,
        indicatorSize = size
    )
}

/**
 * Frosted crimson error banner with restrained glass surface, warning medallion, and optional retry action.
 */
@Composable
fun CyberErrorBanner(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    retryButtonText: String = "Retry Action"
) {
    GlassErrorState(
        title = title,
        message = message,
        modifier = modifier,
        onRetry = onRetry,
        retryLabel = retryButtonText
    )
}

/**
 * Centralized empty state presentation placeholder for intelligence feeds, alerts, and audit logs.
 */
@Composable
fun CyberEmptyState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: String = "🔍",
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    GlassEmptyState(
        title = title,
        description = description,
        modifier = modifier,
        iconText = icon,
        actionLabel = actionText,
        onActionClick = onAction
    )
}

@Preview(name = "CyberLoadingIndicator Preview", showBackground = true, backgroundColor = 0xFF050B16)
@Composable
fun CyberLoadingIndicatorPreview() {
    CybernexusTheme {
        CyberLoadingIndicator(
            message = "Performing Deep Cryptographic Inspection..."
        )
    }
}

@Preview(name = "CyberErrorBanner Preview", showBackground = true, backgroundColor = 0xFF050B16)
@Composable
fun CyberErrorBannerPreview() {
    CybernexusTheme {
        CyberErrorBanner(
            title = "Zero-Trust Execution Blocked",
            message = "High-risk payload detected. Execution prevented under strictly local security policy.",
            onRetry = {}
        )
    }
}

@Preview(name = "CyberEmptyState Preview", showBackground = true, backgroundColor = 0xFF050B16)
@Composable
fun CyberEmptyStatePreview() {
    CybernexusTheme {
        CyberEmptyState(
            icon = "🛡️",
            title = "No Threat Anomalies Detected",
            description = "The security audit log is completely clean. All system invariants verified.",
            actionText = "Initiate New Scan",
            onAction = {}
        )
    }
}
