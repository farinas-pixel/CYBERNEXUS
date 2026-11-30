package com.cybernexus.ai.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.BottomSheetPaddingInner
import com.cybernexus.ai.ui.theme.CornerRadiusBottomSheet
import com.cybernexus.ai.ui.theme.CyberGlassMotion
import com.cybernexus.ai.ui.theme.CybernexusTheme
import com.cybernexus.ai.ui.theme.DualLayerBorderBrush
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.GlassBottomSheetShape
import com.cybernexus.ai.ui.theme.TextMutedTelemetry
import com.cybernexus.ai.ui.theme.TextPrimaryIcy
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Pure helper evaluating whether vertical drag distance exceeds the dismissal threshold.
 */
fun shouldDismissBottomSheet(dragOffsetPx: Float, thresholdPx: Float): Boolean =
    thresholdPx > 0f && dragOffsetPx >= thresholdPx

/**
 * Native Compose 3D Glassmorphism Modal Bottom Sheet (`minSdk = 26`, no Material3 opaque override).
 * Hosted in a full-screen window [Dialog] so it renders cleanly above any scaffold/top bar/scroll host,
 * featuring a translucent scrim, upward ambient glow, specular curved top edge, glowing drag handle,
 * and smooth vertical drag-to-dismiss interaction.
 */
@Composable
fun GlassBottomSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    accentColor: Color = ElectricCyan,
    showDragHandle: Boolean = true,
    dismissOnScrimClick: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    if (!visible) return

    val density = LocalDensity.current
    val dismissThresholdPx = with(density) { 100.dp.toPx() }
    val dragOffset = remember { Animatable(0f) }
    val enterProgress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(visible) {
        dragOffset.snapTo(0f)
        enterProgress.snapTo(0f)
        enterProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = CyberGlassMotion.EMPHASIS_DURATION_MS,
                easing = CyberGlassMotion.GlassRevealEasing
            )
        )
    }

    val scrimAlpha by animateFloatAsState(
        targetValue = 0.67f * enterProgress.value,
        animationSpec = tween(durationMillis = CyberGlassMotion.STANDARD_DURATION_MS),
        label = "glass_sheet_scrim"
    )

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Translucent Backdrop Scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF030710).copy(alpha = scrimAlpha))
                    .clickable(
                        enabled = dismissOnScrimClick,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismissRequest
                    )
            )

            // Floating 3D Glass Sheet Body
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val slideUpOffset = (1f - enterProgress.value) * 280f
                        translationY = slideUpOffset + dragOffset.value
                    }
                    .offset { IntOffset(0, 0) }
                    .pointerInput(dismissThresholdPx) {
                        detectVerticalDragGestures(
                            onVerticalDrag = { _, dragAmount ->
                                scope.launch {
                                    val next = (dragOffset.value + dragAmount).coerceAtLeast(0f)
                                    dragOffset.snapTo(next)
                                }
                            },
                            onDragEnd = {
                                if (shouldDismissBottomSheet(dragOffset.value, dismissThresholdPx)) {
                                    onDismissRequest()
                                } else {
                                    scope.launch {
                                        dragOffset.animateTo(
                                            targetValue = 0f,
                                            animationSpec = tween(durationMillis = CyberGlassMotion.FAST_DURATION_MS)
                                        )
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    dragOffset.animateTo(
                                        targetValue = 0f,
                                        animationSpec = tween(durationMillis = CyberGlassMotion.FAST_DURATION_MS)
                                    )
                                }
                            }
                        )
                    }
                    .drawBehind {
                        // Soft upward ambient aura
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    accentColor.copy(alpha = 0.14f)
                                ),
                                startY = -22.dp.toPx(),
                                endY = 0f
                            ),
                            topLeft = Offset(0f, -22.dp.toPx()),
                            size = Size(size.width, 22.dp.toPx())
                        )
                    }
                    .clip(GlassBottomSheetShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xF00D1B33),
                                Color(0xEA060E1D)
                            )
                        )
                    )
                    .border(1.dp, DualLayerBorderBrush, GlassBottomSheetShape)
                    .cyberSpecularHighlight(
                        highlightColor = BorderHighlight,
                        cornerRadius = CornerRadiusBottomSheet
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {} // Consume sheet clicks so scrim doesn't trigger underneath
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = BottomSheetPaddingInner, vertical = 14.dp)
            ) {
                // Specular top curved rim glow line
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.5.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    accentColor.copy(alpha = 0.65f),
                                    BorderHighlight,
                                    accentColor.copy(alpha = 0.65f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                if (showDragHandle) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(42.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        accentColor.copy(alpha = 0.45f),
                                        BorderHighlight.copy(alpha = 0.9f),
                                        accentColor.copy(alpha = 0.45f)
                                    )
                                )
                            )
                    )
                }

                if (!title.isNullOrBlank() || !subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    if (!title.isNullOrBlank()) {
                        Text(
                            text = title,
                            color = TextPrimaryIcy,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        )
                    }
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = subtitle,
                            color = TextMutedTelemetry,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                content()
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Preview(name = "GlassBottomSheet Preview", showBackground = true, backgroundColor = 0xFF050B16)
@Composable
fun GlassBottomSheetPreview() {
    CybernexusTheme {
        GlassBottomSheet(
            visible = true,
            onDismissRequest = {},
            title = "Forensic Payload Inspector",
            subtitle = "Deep packet telemetry & cryptographic signature"
        ) {
            Text(
                text = "TLS 1.3 Ephemeral Enclave Verified",
                color = TextPrimaryIcy,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
