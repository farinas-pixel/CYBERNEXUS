package com.cybernexus.ai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.ui.components.CyberGlassCard
import com.cybernexus.ai.ui.components.CyberMiniBadge
import com.cybernexus.ai.ui.components.CyberPrimaryButton
import com.cybernexus.ai.ui.components.CyberStatusChip
import com.cybernexus.ai.ui.components.CyberTextField
import com.cybernexus.ai.ui.components.CyberTopBar
import com.cybernexus.ai.ui.theme.CyberCyan
import com.cybernexus.ai.ui.theme.CyberGradientBackground
import com.cybernexus.ai.ui.theme.CyberNavyCard
import com.cybernexus.ai.ui.theme.CyberViolet
import com.cybernexus.ai.ui.theme.GlassBorder
import com.cybernexus.ai.ui.theme.TextPrimary
import com.cybernexus.ai.ui.theme.TextSecondary

@Composable
fun LinkIntelligenceScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier
) {
    var urlInput by remember { mutableStateOf("") }
    var deepScanEnabled by remember { mutableStateOf(true) }
    var sslValidationEnabled by remember { mutableStateOf(true) }
    var redirectUnpackingEnabled by remember { mutableStateOf(true) }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CyberGradientBackground)
    ) {
        CyberTopBar(
            title = "Link Intelligence",
            subtitle = "URL Phishing & Malicious Domain Defense",
            onBackClick = { navigator.popBackStack() }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(20.dp)
        ) {
            // Header card
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(Color(0x2200E5FF), CircleShape)
                            .border(1.dp, CyberCyan.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🔗", fontSize = 22.sp)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "URL Verification Engine",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Analyze suspicious links before opening or sharing",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    CyberMiniBadge(text = "Phase 4 Core", color = CyberCyan)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Input section
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Inspect Target Hyperlink",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                CyberTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = "Target URL",
                    placeholder = "https://example-verify-login.com/auth"
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Defensive Inspection Parameters",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Parameter Toggles (UI representation)
                InspectionToggleRow(
                    label = "Heuristic Phishing & Spoof Detection",
                    detail = "Checks for homograph attacks and punycode obfuscation",
                    isChecked = deepScanEnabled,
                    onToggle = { deepScanEnabled = !deepScanEnabled }
                )

                InspectionToggleRow(
                    label = "SSL / TLS Certificate Scrutiny",
                    detail = "Verifies certificate authority and validity lifespan",
                    isChecked = sslValidationEnabled,
                    onToggle = { sslValidationEnabled = !sslValidationEnabled }
                )

                InspectionToggleRow(
                    label = "Recursive Redirect Chain Unpacker",
                    detail = "Resolves shortened URLs to ultimate landing targets",
                    isChecked = redirectUnpackingEnabled,
                    onToggle = { redirectUnpackingEnabled = !redirectUnpackingEnabled }
                )

                Spacer(modifier = Modifier.height(18.dp))

                CyberPrimaryButton(
                    text = "Inspect Target Link",
                    onClick = { /* Phase 4 Engine Hook */ },
                    enabled = urlInput.isNotBlank()
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Boundary Banner
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = CyberNavyCard.copy(alpha = 0.5f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CyberMiniBadge(text = "Phase 2 UI Foundation", color = CyberViolet)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Engine Roadmap Notice",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Live heuristic URL expansion, threat database lookups, and SSL audits will activate in Phase 4 (Link Intelligence). The UI components and parameter state are fully initialized.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun InspectionToggleRow(
    label: String,
    detail: String,
    isChecked: Boolean,
    onToggle: () -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(shape)
            .background(CyberNavyCard)
            .border(1.dp, GlassBorder, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            CyberStatusChip(
                text = if (isChecked) "ENABLED" else "DISABLED",
                isOperational = isChecked
            )
        }
    }
}
