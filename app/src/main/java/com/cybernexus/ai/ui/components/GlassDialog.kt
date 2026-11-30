package com.cybernexus.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CornerRadiusDialog
import com.cybernexus.ai.ui.theme.CyberError
import com.cybernexus.ai.ui.theme.CybernexusTheme
import com.cybernexus.ai.ui.theme.DialogPaddingInner
import com.cybernexus.ai.ui.theme.DualLayerBorderBrush
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.GlassDialogShape
import com.cybernexus.ai.ui.theme.GlassScrim
import com.cybernexus.ai.ui.theme.TextMutedTelemetry
import com.cybernexus.ai.ui.theme.TextPrimaryIcy

/**
 * 3D Glassmorphism Modal Dialog featuring a dark translucent scrim, floating glass frame,
 * ambient outer shadow, radial accent glow, specular top-edge highlight, micro-brackets,
 * and structured confirm/dismiss action slots.
 */
@Composable
fun GlassDialog(
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    subtitle: String? = null,
    accentColor: Color = ElectricCyan,
    isDestructive: Boolean = false,
    confirmButton: (@Composable () -> Unit)? = null,
    dismissButton: (@Composable () -> Unit)? = null,
    properties: DialogProperties = DialogProperties(usePlatformDefaultWidth = false),
    content: @Composable ColumnScope.() -> Unit
) {
    if (!visible) return

    val effectiveAccent = if (isDestructive) CyberError else accentColor
    val borderBrush = if (isDestructive) {
        Brush.linearGradient(
            colors = listOf(
                CyberError.copy(alpha = 0.72f),
                BorderHighlight,
                CyberError.copy(alpha = 0.35f)
            )
        )
    } else {
        DualLayerBorderBrush
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .glassAmbientShadow(
                        elevation = GlassElevation.Hero,
                        cornerRadius = CornerRadiusDialog,
                        glowColor = effectiveAccent
                    )
                    .drawBehind {
                        drawRoundRect(
                            color = GlassScrim.copy(alpha = 0.25f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                                CornerRadiusDialog.toPx(),
                                CornerRadiusDialog.toPx()
                            )
                        )
                    }
                    .cyberMicroBrackets(bracketColor = effectiveAccent, inset = 4.dp)
                    .clip(GlassDialogShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xEB0C1930),
                                Color(0xE0071020)
                            )
                        )
                    )
                    .border(1.dp, borderBrush, GlassDialogShape)
                    .glassInnerDepth(cornerRadius = CornerRadiusDialog, isRecessed = false)
                    .cyberSpecularHighlight(
                        highlightColor = BorderHighlight,
                        cornerRadius = CornerRadiusDialog
                    )
                    .padding(DialogPaddingInner)
            ) {
                // Header with accent beacon bar
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(22.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(effectiveAccent)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            color = TextPrimaryIcy,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = subtitle,
                                color = TextMutedTelemetry,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    content = content
                )

                if (dismissButton != null || confirmButton != null) {
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (dismissButton != null) {
                            Box(modifier = Modifier.weight(1f, fill = false)) {
                                dismissButton()
                            }
                        }
                        if (confirmButton != null) {
                            Box(modifier = Modifier.weight(1f, fill = false)) {
                                confirmButton()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "GlassDialog Preview", showBackground = true, backgroundColor = 0xFF050B16)
@Composable
fun GlassDialogPreview() {
    CybernexusTheme {
        GlassDialog(
            onDismissRequest = {},
            title = "Authorize Quantum Seal",
            subtitle = "Zero-trust cryptographic confirmation required",
            confirmButton = {
                GlassButton(text = "Confirm", onClick = {}, modifier = Modifier.width(130.dp))
            },
            dismissButton = {
                CyberTextButton(text = "Cancel", onClick = {})
            }
        ) {
            Text(
                text = "Proceeding will rotate the enclave hardware session key.",
                color = TextMutedTelemetry,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
