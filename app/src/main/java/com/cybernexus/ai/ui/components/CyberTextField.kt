package com.cybernexus.ai.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CornerRadiusMedium
import com.cybernexus.ai.ui.theme.CyberError
import com.cybernexus.ai.ui.theme.CyberGlassBorderTokens
import com.cybernexus.ai.ui.theme.CyberGlassMotion
import com.cybernexus.ai.ui.theme.CybernexusTheme
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.GlassBorder
import com.cybernexus.ai.ui.theme.TextMutedTelemetry
import com.cybernexus.ai.ui.theme.TextPrimaryIcy
import com.cybernexus.ai.ui.theme.TextSecondary

/**
 * Pure helper resolving the border color for [GlassInputField] across error, disabled, focused, and idle states.
 */
fun resolveGlassInputBorderColor(
    isError: Boolean,
    isFocused: Boolean,
    enabled: Boolean,
    accentColor: Color = ElectricCyan
): Color = when {
    !enabled -> CyberGlassBorderTokens.DisabledRimColor
    isError -> CyberError
    isFocused -> accentColor
    else -> GlassBorder.copy(alpha = 0.55f)
}

/**
 * 3D Glassmorphism Input Field featuring a recessed dark glass well, subtle inner top/left shadows,
 * bottom catch-light rim, animated focus glow, optional clear button, password visibility toggle,
 * and supporting/error text.
 */
@Composable
fun GlassInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "",
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    errorText: String? = null,
    supportingText: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isPassword: Boolean = false,
    isTerminalStyle: Boolean = false,
    showClearButton: Boolean = false,
    onClear: (() -> Unit)? = null,
    singleLine: Boolean = true,
    maxLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    accentColor: Color = ElectricCyan
) {
    var isFocused by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(!isPassword) }

    val shape = RoundedCornerShape(CornerRadiusMedium)
    val targetBorderColor = resolveGlassInputBorderColor(
        isError = isError,
        isFocused = isFocused,
        enabled = enabled,
        accentColor = accentColor
    )
    val borderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = tween(durationMillis = CyberGlassMotion.FAST_DURATION_MS),
        label = "glass_input_border"
    )
    val borderWidth = if (isFocused || isError) {
        CyberGlassBorderTokens.FocusedWidth
    } else {
        CyberGlassBorderTokens.StandardWidth
    }

    val effectiveGlowColor = if (isError) CyberError else accentColor
    val labelColor = when {
        !enabled -> TextMutedTelemetry.copy(alpha = 0.5f)
        isError -> CyberError
        isFocused -> accentColor
        else -> TextMutedTelemetry
    }

    val wellColor = when {
        !enabled -> Color(0x66060D1B)
        isFocused -> Color(0xE609152B)
        else -> Color(0xCC060D1B)
    }

    val effectiveVisualTransformation = if (isPassword && !passwordVisible) {
        PasswordVisualTransformation()
    } else {
        visualTransformation
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (label.isNotBlank()) {
            Row(
                modifier = Modifier.padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isTerminalStyle) {
                    Text(
                        text = "> ",
                        color = labelColor,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = label,
                    color = labelColor,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp
                    )
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    if ((isFocused || isError) && enabled) {
                        val spread = 3.dp.toPx()
                        val corner = CornerRadius(CornerRadiusMedium.toPx() + spread, CornerRadiusMedium.toPx() + spread)
                        drawRoundRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    effectiveGlowColor.copy(alpha = 0.22f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = maxOf(this.size.width, this.size.height) * 0.65f
                            ),
                            topLeft = Offset(-spread, -spread),
                            size = Size(this.size.width + spread * 2f, this.size.height + spread * 2f),
                            cornerRadius = corner
                        )
                    }
                }
                .clip(shape)
                .background(wellColor)
                .border(borderWidth, borderColor, shape)
                .glassInnerDepth(cornerRadius = CornerRadiusMedium, isRecessed = true)
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                readOnly = readOnly,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isFocused = it.isFocused }
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = if (enabled) TextPrimaryIcy else TextPrimaryIcy.copy(alpha = 0.45f),
                    fontFamily = if (isTerminalStyle && isPassword) FontFamily.Monospace else FontFamily.SansSerif,
                    fontSize = 14.sp
                ),
                cursorBrush = SolidColor(if (isError) CyberError else accentColor),
                singleLine = singleLine,
                maxLines = maxLines,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                visualTransformation = effectiveVisualTransformation,
                decorationBox = { innerTextField ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (leadingIcon != null) {
                            CompositionLocalProvider(
                                LocalContentColor provides if (isFocused) accentColor else TextMutedTelemetry
                            ) {
                                leadingIcon()
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            if (value.isEmpty() && placeholder.isNotEmpty()) {
                                Text(
                                    text = placeholder,
                                    color = TextSecondary.copy(alpha = 0.55f),
                                    fontFamily = if (isTerminalStyle) FontFamily.Monospace else FontFamily.SansSerif,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp)
                                )
                            }
                            innerTextField()
                        }

                        if (showClearButton && value.isNotEmpty() && enabled && !readOnly) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 36.dp, minHeight = 36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x26F1F7FF))
                                    .border(0.75.dp, BorderHighlight.copy(alpha = 0.35f), CircleShape)
                                    .semantics {
                                        contentDescription = "Clear input"
                                        role = Role.Button
                                    }
                                    .clickable {
                                        if (onClear != null) onClear() else onValueChange("")
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(10.dp)) {
                                    val stroke = 1.6.dp.toPx()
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

                        if (isPassword) {
                            Spacer(modifier = Modifier.width(8.dp))
                            CyberTextButton(
                                text = if (passwordVisible) "HIDE" else "SHOW",
                                onClick = { passwordVisible = !passwordVisible },
                                color = if (passwordVisible) accentColor else TextSecondary,
                                enabled = enabled
                            )
                        } else if (trailingIcon != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            trailingIcon()
                        }
                    }
                }
            )
        }

        val resolvedHelper = when {
            isError && !errorText.isNullOrBlank() -> errorText
            !supportingText.isNullOrBlank() -> supportingText
            else -> null
        }
        if (resolvedHelper != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = resolvedHelper,
                color = if (isError) CyberError else TextMutedTelemetry,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

/**
 * Terminal-styled text input field with electric cyan focus glow and recessed 3D glass well.
 */
@Composable
fun CyberTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    isTerminalStyle: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    maxLines: Int = 1
) {
    GlassInputField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        isPassword = isPassword,
        isTerminalStyle = isTerminalStyle,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines
    )
}

@Preview(name = "CyberTextField Standard Preview", showBackground = true, backgroundColor = 0xFF050B16)
@Composable
fun CyberTextFieldPreview() {
    CybernexusTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            CyberTextField(
                value = "",
                onValueChange = {},
                label = "Target Domain or IP",
                placeholder = "e.g. secure.nexus-intel.org"
            )
            Spacer(modifier = Modifier.height(12.dp))
            GlassInputField(
                value = "super_secret_token",
                onValueChange = {},
                label = "Vault Master Key",
                placeholder = "Enter passkey",
                isPassword = true,
                showClearButton = true
            )
        }
    }
}
