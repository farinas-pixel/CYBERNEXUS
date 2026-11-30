package com.cybernexus.ai.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CornerRadiusBadge
import com.cybernexus.ai.ui.theme.CornerRadiusMedium
import com.cybernexus.ai.ui.theme.CyberSuccess
import com.cybernexus.ai.ui.theme.CybernexusTheme
import com.cybernexus.ai.ui.theme.DualLayerBorderBrush
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.SubsurfaceCanvas
import com.cybernexus.ai.ui.theme.TextMutedTelemetry
import com.cybernexus.ai.ui.theme.TextPrimaryIcy

/**
 * Reusable status badge indicating module or compliance state.
 */
@Composable
fun StatusBadge(
    text: String,
    isSuccess: Boolean,
    modifier: Modifier = Modifier
) {
    val badgeColor = if (isSuccess) CyberSuccess else MaterialTheme.colorScheme.error
    val shape = RoundedCornerShape(CornerRadiusBadge)

    Row(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        badgeColor.copy(alpha = 0.20f),
                        SubsurfaceCanvas.copy(alpha = 0.78f)
                    )
                )
            )
            .border(1.dp, badgeColor.copy(alpha = 0.50f), shape)
            .cyberSpecularHighlight(
                highlightColor = BorderHighlight.copy(alpha = 0.28f),
                strokeWidth = 0.75.dp,
                cornerRadius = CornerRadiusBadge
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(badgeColor)
        )
        Text(
            text = text,
            color = badgeColor,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(start = 6.dp)
        )
    }
}

/**
 * Key-Value row for specs display.
 */
@Composable
fun InfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextMutedTelemetry
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = TextPrimaryIcy
        )
    }
}

/**
 * Clean architectural layer showcase card upgraded to 3D GlassCard.
 */
@Composable
fun ArchitectureCard(
    layerName: String,
    packagePath: String,
    role: String,
    statusText: String,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = GlassElevation.Standard,
        cornerRadius = CornerRadiusMedium,
        borderBrush = DualLayerBorderBrush,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = layerName,
                style = MaterialTheme.typography.titleMedium,
                color = ElectricCyan
            )
            StatusBadge(text = statusText, isSuccess = true)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = packagePath,
            style = MaterialTheme.typography.labelMedium,
            color = TextMutedTelemetry
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = role,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimaryIcy
        )
    }
}

@Preview(name = "Foundation Components Preview", showBackground = true, backgroundColor = 0xFF050B16)
@Composable
fun FoundationComponentsPreview() {
    CybernexusTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            StatusBadge(text = "CRYPTOGRAPHIC INTEGRITY: PASS", isSuccess = true)
            Spacer(modifier = Modifier.height(10.dp))
            InfoRow(label = "Security Kernel", value = "Strictly-Local Offline v2.4")
            Spacer(modifier = Modifier.height(10.dp))
            ArchitectureCard(
                layerName = "Domain Layer",
                packagePath = "com.cybernexus.ai.domain",
                role = "Business entities and zero-trust orchestration logic.",
                statusText = "VERIFIED"
            )
        }
    }
}
