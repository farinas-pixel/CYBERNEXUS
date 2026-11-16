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
import com.cybernexus.ai.ui.theme.CyberGradientBackground
import com.cybernexus.ai.ui.theme.CyberNavyCard
import com.cybernexus.ai.ui.theme.CyberViolet
import com.cybernexus.ai.ui.theme.CyberWarning
import com.cybernexus.ai.ui.theme.TextPrimary
import com.cybernexus.ai.ui.theme.TextSecondary

@Composable
fun OpportunityXRayScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier
) {
    var organizationInput by remember { mutableStateOf("") }
    var pitchText by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    val fraudSignatures = listOf(
        "Guaranteed Return & Ponzi Signatures" to "Audits impossible yield promises and high-frequency payout claims",
        "Advance Fee & Equipment Reversal" to "Flags requests for upfront deposits, gift cards, or crypto transfers",
        "Anonymous Recruiter Identity" to "Cross-references domain registrar data against official enterprise domains",
        "Encrypted Chat Redirection" to "Detects pressure to move communication immediately off official platforms"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CyberGradientBackground)
    ) {
        CyberTopBar(
            title = "Opportunity X-Ray",
            subtitle = "Recruitment & Investment Fraud Shield",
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
                            .background(Color(0x22F59E0B), CircleShape)
                            .border(1.dp, CyberWarning.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🔍", fontSize = 22.sp)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Offer Integrity Scanner",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Deconstruct job listings, investments, and business opportunities",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    CyberMiniBadge(text = "Phase 7 Core", color = CyberWarning)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Inputs
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Submit Opportunity Details",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                CyberTextField(
                    value = organizationInput,
                    onValueChange = { organizationInput = it },
                    label = "Company or Entity Name",
                    placeholder = "e.g. Apex Global Trading LLC"
                )

                Spacer(modifier = Modifier.height(14.dp))

                CyberTextField(
                    value = pitchText,
                    onValueChange = { pitchText = it },
                    label = "Opportunity Pitch / Offer Letter",
                    placeholder = "Paste the recruitment email, WhatsApp pitch, or investment contract text...",
                    singleLine = false,
                    maxLines = 4
                )

                Spacer(modifier = Modifier.height(18.dp))

                CyberPrimaryButton(
                    text = "Perform X-Ray Analysis",
                    onClick = { /* Phase 7 Engine Hook */ },
                    enabled = organizationInput.isNotBlank() || pitchText.isNotBlank()
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Forensic Scrutiny Matrix
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Opportunity Scam Fingerprint Detection",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                fraudSignatures.forEach { (sigTitle, sigDesc) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(text = "⚡", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = sigTitle,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = CyberCyan
                            )
                            Text(
                                text = sigDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Scope Banner
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = CyberNavyCard.copy(alpha = 0.5f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CyberMiniBadge(text = "Phase 2 UI Foundation", color = CyberViolet)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Intelligence Pipeline Notice",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Entity registry validation, deep web corroboration, and LLM scam parsing will activate in Phase 7 (Opportunity X-Ray). This interface establishes the audit submission workflow.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
