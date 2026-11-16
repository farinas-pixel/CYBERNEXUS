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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.ui.components.CyberGlassCard
import com.cybernexus.ai.ui.components.CyberMiniBadge
import com.cybernexus.ai.ui.components.CyberPrimaryButton
import com.cybernexus.ai.ui.components.CyberTextField
import com.cybernexus.ai.ui.components.CyberTopBar
import com.cybernexus.ai.ui.theme.CyberCyan
import com.cybernexus.ai.ui.theme.CyberElectricBlue
import com.cybernexus.ai.ui.theme.CyberGradientBackground
import com.cybernexus.ai.ui.theme.CyberNavyCard
import com.cybernexus.ai.ui.theme.CyberViolet
import com.cybernexus.ai.ui.theme.TextPrimary
import com.cybernexus.ai.ui.theme.TextSecondary

@Composable
fun MessageIntelligenceScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier
) {
    var senderInput by remember { mutableStateOf("") }
    var messageContent by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    val detectionVectors = listOf(
        "Urgency & Coercion Bait" to "Detects artificial panic ('Immediate action required', 'Account suspended')",
        "Financial & Banking Lures" to "Flags fraudulent payment gateways, wire requests and tax refunds",
        "Credential & OTP Harvesters" to "Scrutinizes verification code theft patterns and fake 2FA portals",
        "Executive & Brand Impersonation" to "Identifies spoofed carrier, bank, or government sender personas"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CyberGradientBackground)
    ) {
        CyberTopBar(
            title = "Message Intelligence",
            subtitle = "Smishing & Social Engineering Shield",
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
                            .background(Color(0x223B82F6), CircleShape)
                            .border(1.dp, CyberElectricBlue.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "💬", fontSize = 22.sp)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SMS & Chat Threat Inspector",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Detect social engineering, smishing, and fake security alerts",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    CyberMiniBadge(text = "Phase 5 Core", color = CyberElectricBlue)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Input card
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Message Payload Scrutiny",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                CyberTextField(
                    value = senderInput,
                    onValueChange = { senderInput = it },
                    label = "Sender ID or Phone Number (Optional)",
                    placeholder = "e.g. +18005550199 or SEC-ALRT"
                )

                Spacer(modifier = Modifier.height(14.dp))

                CyberTextField(
                    value = messageContent,
                    onValueChange = { messageContent = it },
                    label = "Suspicious Message Body",
                    placeholder = "Paste the SMS or instant message text here...",
                    singleLine = false,
                    maxLines = 4
                )

                Spacer(modifier = Modifier.height(18.dp))

                CyberPrimaryButton(
                    text = "Analyze Message Pattern",
                    onClick = { /* Phase 5 NLP Hook */ },
                    enabled = messageContent.isNotBlank()
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Detection Vector Architecture Preview
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Active Heuristic Vector Scanners",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                detectionVectors.forEach { (vectorTitle, vectorDesc) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(text = "🛡️", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = vectorTitle,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = CyberCyan
                            )
                            Text(
                                text = vectorDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Scope & Roadmap Notice
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = CyberNavyCard.copy(alpha = 0.5f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CyberMiniBadge(text = "Phase 2 UI Foundation", color = CyberViolet)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "NLP Engine Roadmap",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "On-device NLP tokenization and Gemini Cloud classification for smishing will integrate in Phase 5. No fake threat levels or fabricated classification histories are rendered.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
