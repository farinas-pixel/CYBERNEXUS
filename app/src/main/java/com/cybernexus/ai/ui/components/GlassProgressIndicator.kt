package com.cybernexus.ai.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cybernexus.ai.ui.theme.AiViolet
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CyberGlassMotion
import com.cybernexus.ai.ui.theme.CybernexusTheme
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.GlassBorder
import com.cybernexus.ai.ui.theme.GlassInnerShadow
import com.cybernexus.ai.ui.theme.SubsurfaceCanvas
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class GlassProgressStyle {
    Linear,
    Circular,
    Segmented
}

/**
 * Pure helper clamping progress values safely to [0f, 1f].
 */
fun clampGlassProgress(progress: Float): Float =
    if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)

/**
 * Pure helper computing the number of illuminated cells in segmented progress mode.
 */
fun computeLitSegmentCount(progress: Float, segments: Int): Int {
    val safeSegments = segments.coerceAtLeast(1)
    val clamped = clampGlassProgress(progress)
    return (clamped * safeSegments).roundToInt().coerceIn(0, safeSegments)
}

/**
 * 3D Glassmorphism Progress Indicator supporting Linear, Circular, and Segmented telemetry modes
 * with recessed glass tracks, inner shadows, and luminous cyan/violet fills.
 */
@Composable
fun GlassProgressIndicator(
    progress: Float? = null,
    modifier: Modifier = Modifier,
    style: GlassProgressStyle = GlassProgressStyle.Linear,
    accentColor: Color = ElectricCyan,
    secondaryColor: Color = AiViolet,
    segments: Int = 12,
    strokeWidth: Dp = 6.dp,
    height: Dp = 10.dp,
    size: Dp = 48.dp
) {
    val isDeterminate = progress != null
    val clampedTarget = if (progress != null) clampGlassProgress(progress) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = clampedTarget,
        animationSpec = tween(durationMillis = CyberGlassMotion.STANDARD_DURATION_MS),
        label = "glass_progress_value"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "glass_progress_infinite")
    val sweepFraction by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glass_progress_sweep"
    )
    val pulseFraction by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = CyberGlassMotion.StandardEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glass_progress_pulse"
    )

    when (style) {
        GlassProgressStyle.Linear -> {
            Canvas(
                modifier = modifier
                    .fillMaxWidth()
                    .height(height)
            ) {
                val corner = CornerRadius(this.size.height / 2f, this.size.height / 2f)
                // Recessed track
                drawRoundRect(
                    color = SubsurfaceCanvas.copy(alpha = 0.85f),
                    cornerRadius = corner
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(GlassInnerShadow.copy(alpha = 0.7f), Color.Transparent),
                        startY = 0f,
                        endY = this.size.height * 0.55f
                    ),
                    cornerRadius = corner
                )
                drawRoundRect(
                    color = GlassBorder.copy(alpha = 0.45f),
                    cornerRadius = corner,
                    style = Stroke(width = 1.dp.toPx())
                )

                val fillStartX = if (isDeterminate) 0f else (sweepFraction * 1.35f - 0.35f).coerceIn(0f, 1f) * this.size.width
                val fillEndX = if (isDeterminate) {
                    this.size.width * animatedProgress
                } else {
                    ((sweepFraction * 1.35f).coerceIn(0f, 1f)) * this.size.width
                }
                val fillWidth = (fillEndX - fillStartX).coerceAtLeast(0f)

                if (fillWidth > 1f) {
                    // Ambient glow under fill
                    drawRoundRect(
                        color = accentColor.copy(alpha = 0.25f),
                        topLeft = Offset(fillStartX, -1.dp.toPx()),
                        size = Size(fillWidth, this.size.height + 2.dp.toPx()),
                        cornerRadius = corner
                    )
                    // Luminous fill bar
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(accentColor, secondaryColor),
                            startX = fillStartX,
                            endX = fillEndX
                        ),
                        topLeft = Offset(fillStartX, 0f),
                        size = Size(fillWidth, this.size.height),
                        cornerRadius = corner
                    )
                    // Specular upper reflection line
                    drawLine(
                        color = Color.White.copy(alpha = 0.55f),
                        start = Offset(fillStartX + this.size.height * 0.35f, this.size.height * 0.28f),
                        end = Offset((fillEndX - this.size.height * 0.35f).coerceAtLeast(fillStartX + this.size.height * 0.35f), this.size.height * 0.28f),
                        strokeWidth = 1.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    // Leading tip bloom
                    val bloomRadius = this.size.height * 1.1f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.85f), accentColor.copy(alpha = 0.4f), Color.Transparent),
                            center = Offset(fillEndX, this.size.height / 2f),
                            radius = bloomRadius
                        ),
                        radius = bloomRadius,
                        center = Offset(fillEndX, this.size.height / 2f)
                    )
                }
            }
        }

        GlassProgressStyle.Circular -> {
            Canvas(modifier = modifier.size(size)) {
                val strokePx = strokeWidth.toPx().coerceAtLeast(2f)
                val inset = strokePx / 2f + 2.dp.toPx()
                val arcSize = Size(
                    width = (this.size.width - inset * 2f).coerceAtLeast(1f),
                    height = (this.size.height - inset * 2f).coerceAtLeast(1f)
                )
                val topLeft = Offset(inset, inset)

                // Recessed circular glass track
                drawArc(
                    color = SubsurfaceCanvas.copy(alpha = 0.85f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx)
                )
                drawArc(
                    color = GlassBorder.copy(alpha = 0.45f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = 1.dp.toPx())
                )

                val startAngle = if (isDeterminate) -90f else sweepFraction * 360f - 90f
                val sweepAngle = if (isDeterminate) {
                    (animatedProgress * 360f).coerceAtLeast(if (animatedProgress > 0f) 4f else 0f)
                } else {
                    115f + 85f * pulseFraction
                }

                if (sweepAngle > 0f) {
                    // Subtle outer halo arc
                    drawArc(
                        color = accentColor.copy(alpha = 0.22f),
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx * 1.65f, cap = StrokeCap.Round)
                    )
                    // Primary luminous arc
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(accentColor, secondaryColor, accentColor)
                        ),
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )

                    // Leading tip highlight dot
                    val tipRad = Math.toRadians((startAngle + sweepAngle).toDouble())
                    val radius = arcSize.width / 2f
                    val centerX = topLeft.x + radius
                    val centerY = topLeft.y + radius
                    val tipOffset = Offset(
                        x = centerX + (radius * cos(tipRad)).toFloat(),
                        y = centerY + (radius * sin(tipRad)).toFloat()
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.9f), accentColor.copy(alpha = 0.35f), Color.Transparent),
                            center = tipOffset,
                            radius = strokePx * 1.3f
                        ),
                        radius = strokePx * 1.3f,
                        center = tipOffset
                    )
                }
            }
        }

        GlassProgressStyle.Segmented -> {
            val safeSegments = segments.coerceAtLeast(1)
            val litCount = if (isDeterminate) {
                computeLitSegmentCount(animatedProgress, safeSegments)
            } else {
                // Indeterminate: moving 3-segment pulse
                val head = (sweepFraction * safeSegments).toInt()
                head
            }
            Canvas(
                modifier = modifier
                    .fillMaxWidth()
                    .height(height)
            ) {
                val gapPx = 4.dp.toPx()
                val totalGap = gapPx * (safeSegments - 1)
                val cellWidth = ((this.size.width - totalGap) / safeSegments).coerceAtLeast(2f)
                val cellCorner = CornerRadius(3.dp.toPx(), 3.dp.toPx())

                for (i in 0 until safeSegments) {
                    val left = i * (cellWidth + gapPx)
                    val isLit = if (isDeterminate) {
                        i < litCount
                    } else {
                        val dist = (i - litCount + safeSegments) % safeSegments
                        dist in 0..2
                    }
                    val cellColor = if (safeSegments > 1) {
                        val t = i.toFloat() / (safeSegments - 1).toFloat()
                        androidx.compose.ui.graphics.lerp(accentColor, secondaryColor, t)
                    } else {
                        accentColor
                    }

                    if (isLit) {
                        drawRoundRect(
                            color = cellColor.copy(alpha = 0.25f),
                            topLeft = Offset(left - 1.dp.toPx(), -1.dp.toPx()),
                            size = Size(cellWidth + 2.dp.toPx(), this.size.height + 2.dp.toPx()),
                            cornerRadius = cellCorner
                        )
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(cellColor, cellColor.copy(alpha = 0.72f))
                            ),
                            topLeft = Offset(left, 0f),
                            size = Size(cellWidth, this.size.height),
                            cornerRadius = cellCorner
                        )
                        drawLine(
                            color = BorderHighlight.copy(alpha = 0.75f),
                            start = Offset(left + 1.dp.toPx(), 1.2.dp.toPx()),
                            end = Offset((left + cellWidth - 1.dp.toPx()).coerceAtLeast(left + 1.dp.toPx()), 1.2.dp.toPx()),
                            strokeWidth = 1.dp.toPx()
                        )
                    } else {
                        drawRoundRect(
                            color = SubsurfaceCanvas.copy(alpha = 0.85f),
                            topLeft = Offset(left, 0f),
                            size = Size(cellWidth, this.size.height),
                            cornerRadius = cellCorner
                        )
                        drawRoundRect(
                            color = GlassBorder.copy(alpha = 0.35f),
                            topLeft = Offset(left, 0f),
                            size = Size(cellWidth, this.size.height),
                            cornerRadius = cellCorner,
                            style = Stroke(width = 0.75.dp.toPx())
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "GlassProgressIndicator Preview", showBackground = true, backgroundColor = 0xFF050B16)
@Composable
fun GlassProgressIndicatorPreview() {
    CybernexusTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassProgressIndicator(progress = 0.72f, style = GlassProgressStyle.Linear)
            GlassProgressIndicator(progress = 0.65f, style = GlassProgressStyle.Segmented, segments = 10)
            Spacer(Modifier.height(4.dp))
            GlassProgressIndicator(progress = 0.82f, style = GlassProgressStyle.Circular)
        }
    }
}
