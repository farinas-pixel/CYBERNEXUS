package com.cybernexus.ai.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CrystalGlassBorder
import com.cybernexus.ai.ui.theme.CybernexusTheme
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.TextMutedTelemetry
import com.cybernexus.ai.ui.theme.TextPrimaryIcy
import com.cybernexus.ai.ui.theme.TouchTargetMin

/**
 * 3D Glassmorphism Top Navigation Bar featuring vertical frosted glass depth,
 * ambient bottom shadow, specular sheen, Canvas-drawn chevron back button via [GlassIconButton],
 * optional status badge, and trailing action slots.
 */
@Composable
fun GlassTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    statusBadge: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    accentColor: Color = ElectricCyan
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                // Soft downward ambient shadow
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0x66010409), Color.Transparent),
                        startY = size.height,
                        endY = size.height + 10.dp.toPx()
                    ),
                    topLeft = Offset(0f, size.height),
                    size = androidx.compose.ui.geometry.Size(size.width, 10.dp.toPx())
                )
            }
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xEB0C1930),
                        Color(0xD4060E1D)
                    )
                )
            )
            .statusBarsPadding()
    ) {
        // Subtle top specular sheen
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(BorderHighlight.copy(alpha = 0.25f))
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBackClick != null) {
                GlassIconButton(
                    onClick = onBackClick,
                    contentDescription = "Navigate back",
                    size = TouchTargetMin,
                    accentColor = accentColor
                ) {
                    Canvas(modifier = Modifier.size(18.dp)) {
                        val path = Path().apply {
                            moveTo(size.width * 0.64f, size.height * 0.20f)
                            lineTo(size.width * 0.30f, size.height * 0.50f)
                            lineTo(size.width * 0.64f, size.height * 0.80f)
                        }
                        drawPath(
                            path = path,
                            color = accentColor,
                            style = Stroke(
                                width = 2.2.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        color = TextPrimaryIcy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (statusBadge != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        statusBadge()
                    }
                }
                if (!subtitle.isNullOrEmpty()) {
                    Text(
                        text = subtitle,
                        color = TextMutedTelemetry,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                    )
                }
            }

            if (actions != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    content = actions
                )
            }
        }

        // Dual-line frosted glass bottom edge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(CrystalGlassBorder)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(BorderHighlight.copy(alpha = 0.12f))
        )
    }
}

/**
 * Standard sticky top bar for CYBERNEXUS AI screens.
 * Enforces WCAG 2.2 SC 2.5.8 compliant >= 48dp x 48dp interactive touch target on back navigation.
 */
@Composable
fun CyberTopBar(
    title: String,
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    actionIcon: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = onBackClick,
    showBackButton: Boolean = (onBackClick != null || onNavigateBack != null),
    actions: (@Composable () -> Unit)? = actionIcon
) {
    val effectiveBackClick = onNavigateBack ?: onBackClick
    val resolvedBackClick = if (showBackButton) effectiveBackClick else null
    val effectiveAction = actions ?: actionIcon

    GlassTopBar(
        title = title,
        onBackClick = resolvedBackClick,
        modifier = modifier,
        subtitle = subtitle,
        actions = if (effectiveAction != null) {
            { effectiveAction() }
        } else {
            null
        }
    )
}

@Preview(name = "CyberTopBar Standard Preview", showBackground = true, backgroundColor = 0xFF050B16)
@Composable
fun CyberTopBarStandardPreview() {
    CybernexusTheme {
        CyberTopBar(
            title = "Threat Intelligence",
            subtitle = "Active Shield Monitoring"
        )
    }
}

@Preview(name = "CyberTopBar With Back Preview", showBackground = true, backgroundColor = 0xFF050B16)
@Composable
fun CyberTopBarWithBackPreview() {
    CybernexusTheme {
        CyberTopBar(
            title = "QR Shield Inspector",
            subtitle = "Zero-execution forensic decoder",
            onBackClick = {}
        )
    }
}
