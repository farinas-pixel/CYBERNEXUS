package com.cybernexus.ai.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.domain.link.model.AiSupplementaryAssessment
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult
import com.cybernexus.ai.domain.message.model.DetectedLanguage
import com.cybernexus.ai.domain.message.model.MessageAnalysisResult
import com.cybernexus.ai.domain.message.model.MessageFinding
import com.cybernexus.ai.domain.message.model.MessageFindingSeverity
import com.cybernexus.ai.domain.message.model.MessageRiskLevel
import com.cybernexus.ai.domain.message.model.MessageThreatCategory
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.ui.components.CyberCrystalGlassCard
import com.cybernexus.ai.ui.components.CyberGlassCard
import com.cybernexus.ai.ui.components.CyberMiniBadge
import com.cybernexus.ai.ui.components.CyberPrimaryButton
import com.cybernexus.ai.ui.components.CyberSecondaryButton
import com.cybernexus.ai.ui.components.CyberStatusChip
import com.cybernexus.ai.ui.components.CyberTextField
import com.cybernexus.ai.ui.components.CyberTopBar
import com.cybernexus.ai.ui.components.cyberMicroGrid
import com.cybernexus.ai.ui.theme.BaseVoid
import com.cybernexus.ai.ui.theme.CyberCyan
import com.cybernexus.ai.ui.theme.CyberElectricBlue
import com.cybernexus.ai.ui.theme.CyberError
import com.cybernexus.ai.ui.theme.CyberGradientBackground
import com.cybernexus.ai.ui.theme.CyberNavyCard
import com.cybernexus.ai.ui.theme.CyberSuccess
import com.cybernexus.ai.ui.theme.CyberViolet
import com.cybernexus.ai.ui.theme.CyberWarning
import com.cybernexus.ai.ui.theme.GlassBorder
import com.cybernexus.ai.ui.theme.TextPrimary
import com.cybernexus.ai.ui.theme.TextSecondary
import com.cybernexus.ai.ui.viewmodel.MessageIntelligenceUiState
import com.cybernexus.ai.ui.viewmodel.MessageIntelligenceViewModel

@Composable
fun MessageIntelligenceScreen(
    navigator: NexusNavigator,
    viewModel: MessageIntelligenceViewModel? = null,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val presetScrollState = rememberScrollState()

    val uiState = viewModel?.uiState ?: MessageIntelligenceUiState.Idle
    val senderInput = viewModel?.senderInput ?: ""
    val messageInput = viewModel?.messageInput ?: ""
    val isAnalyzing = viewModel?.isAnalyzing ?: false

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 16.dp, backgroundColor = BaseVoid)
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
            CyberCrystalGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp
            ) {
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
                            text = "SMS & Message Threat Inspector",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Detect smishing, fake OTPs, UPI scams & social engineering",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    CyberMiniBadge(text = "Hybrid AI Tier", color = CyberElectricBlue)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick Preset Chips for rapid inspection & testing
            Text(
                text = "Rapid Threat Assessment Presets",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(presetScrollState)
            ) {
                PresetChip(
                    label = "Bank KYC Smish",
                    onClick = {
                        viewModel?.setMessage(
                            message = "SBI Alert: Dear customer, your account 3948 is blocked due to incomplete KYC. Update your PAN immediately at https://sbi-kyc-update.com/verify to avoid permanent suspension within 24 hours.",
                            sender = "+923001234567"
                        )
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                PresetChip(
                    label = "UPI PIN Scam",
                    onClick = {
                        viewModel?.setMessage(
                            message = "Congratulations! You have received a cashback refund of Rs 4,999 on PhonePe. Enter your UPI PIN to claim money directly into your account.",
                            sender = "CP-PHONPE"
                        )
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                PresetChip(
                    label = "Tanglish Parcel Scam",
                    onClick = {
                        viewModel?.setMessage(
                            message = "Ungal parcel vilasam thavaru karanamaga varavillai. Kattanam seluthavum udane: http://india-post-parcel-track.xyz/pay",
                            sender = "+919876543210"
                        )
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                PresetChip(
                    label = "Legitimate Bank Alert",
                    onClick = {
                        viewModel?.setMessage(
                            message = "A/C *4829 debited by INR 1,250.00 on 19-Nov-26. Info: UPI/Ref 64728190. Avail Bal: INR 34,210.50. If not you, SMS BLOCK to 567676.",
                            sender = "VM-HDFCBK"
                        )
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                PresetChip(
                    label = "Legitimate OTP Notice",
                    onClick = {
                        viewModel?.setMessage(
                            message = "492018 is your secret OTP for login to your account. Valid for 10 mins. Never share your OTP with anyone, including bank officials.",
                            sender = "AX-ICICIB"
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Input section
            CyberCrystalGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp
            ) {
                Text(
                    text = "Message Payload Scrutiny",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                CyberTextField(
                    value = senderInput,
                    onValueChange = { viewModel?.onSenderInputChanged(it) },
                    label = "Sender ID or Phone Number (Optional)",
                    placeholder = "e.g. +919876543210 or SBI-ALRT"
                )

                Spacer(modifier = Modifier.height(12.dp))

                CyberTextField(
                    value = messageInput,
                    onValueChange = { viewModel?.onMessageInputChanged(it) },
                    label = "Suspicious Message Body",
                    placeholder = "Paste the SMS, WhatsApp, or instant message text here...",
                    singleLine = false,
                    maxLines = 5
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    CyberPrimaryButton(
                        text = if (isAnalyzing) "Evaluating Vectors..." else "Analyze Message",
                        onClick = { viewModel?.analyzeMessage() },
                        enabled = messageInput.isNotBlank() && !isAnalyzing,
                        modifier = Modifier.weight(1f)
                    )
                    if (messageInput.isNotBlank() || senderInput.isNotBlank()) {
                        Spacer(modifier = Modifier.width(10.dp))
                        CyberSecondaryButton(
                            text = "Clear",
                            onClick = { viewModel?.clear() }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // State-driven rendering
            when (uiState) {
                is MessageIntelligenceUiState.Idle -> {
                    MessageInspectionCapabilitiesCard()
                }

                is MessageIntelligenceUiState.Analyzing -> {
                    CyberGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = CyberNavyCard.copy(alpha = 0.85f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(32.dp),
                                color = CyberElectricBlue,
                                strokeWidth = 3.dp
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "Inspecting Message Payload",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = uiState.statusMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberElectricBlue
                                )
                            }
                        }
                    }
                }

                is MessageIntelligenceUiState.Error -> {
                    CyberGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = CyberError.copy(alpha = 0.15f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "⚠️", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Inspection Error",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CyberError
                                )
                                Text(
                                    text = uiState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }

                is MessageIntelligenceUiState.Success -> {
                    MessageAnalysisResultSection(result = uiState.result)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PresetChip(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0x223B82F6))
            .border(1.dp, CyberElectricBlue.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = CyberCyan
        )
    }
}

@Composable
private fun MessageInspectionCapabilitiesCard() {
    val detectionVectors = listOf(
        "Urgency & Legal Coercion" to "Detects artificial panic, arrest warrants & imminent court summons",
        "Fake OTP & 2FA Harvesting" to "Flags unauthorized requests to disclose verification codes",
        "UPI & QR Reverse Extraction" to "Alerts when deceptive prompts claim entering a PIN receives funds",
        "Bank & Brand Impersonation" to "Identifies spoofed domestic/international banking communications",
        "Fake Suspension & KYC Bait" to "Unmasks fabricated account freezes and urgent document upload lures",
        "Package Delivery Scams" to "Detects bogus customs charges and failed delivery address links",
        "Multilingual Defense" to "Deterministic heuristics supporting English, Tamil, Tanglish, Spanish & French"
    )

    CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CyberMiniBadge(text = "13 Threat Vectors", color = CyberViolet)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Heuristic Detection Vectors",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        detectionVectors.forEach { (vectorTitle, vectorDesc) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(text = "🛡️", fontSize = 13.sp)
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
}

@Composable
private fun MessageAnalysisResultSection(result: MessageAnalysisResult) {
    val assessment = result.riskAssessment

    val (scoreColor, levelLabel) = when (assessment.level) {
        MessageRiskLevel.CRITICAL -> CyberError to "CRITICAL RISK"
        MessageRiskLevel.HIGH -> CyberError.copy(alpha = 0.9f) to "HIGH RISK"
        MessageRiskLevel.MEDIUM -> CyberWarning to "MEDIUM RISK"
        MessageRiskLevel.GUARDED -> CyberCyan to "GUARDED"
        MessageRiskLevel.LOW -> CyberSuccess to "LOW RISK"
    }

    // 1. Primary Risk Card
    CyberGlassCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = scoreColor.copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(scoreColor.copy(alpha = 0.25f))
                    .border(2.dp, scoreColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${assessment.score}",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                        color = scoreColor
                    )
                    Text(
                        text = "/100",
                        style = MaterialTheme.typography.labelSmall,
                        color = scoreColor.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                CyberStatusChip(
                    text = levelLabel,
                    isOperational = assessment.level == MessageRiskLevel.LOW,
                    activeColor = scoreColor
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = assessment.summary,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CyberNavyCard)
                .padding(12.dp)
        ) {
            Column {
                Text(
                    text = "Recommended Protective Action:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = CyberCyan
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = assessment.recommendedAction,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // 2. Language & Sender Analysis Card
    CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Communication Context",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Detected Language",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Text(
                    text = "${result.detectedLanguage.displayName} (${(result.languageConfidence * 100).toInt()}%)",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = CyberElectricBlue
                )
            }

            if (!result.sender.isNullOrBlank()) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Sender ID",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Text(
                        text = result.sender,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary
                    )
                }
            }
        }
    }

    // 3. Detected Threat Categories Chips
    if (assessment.threatCategoriesDetected.isNotEmpty()) {
        Spacer(modifier = Modifier.height(16.dp))
        CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Identified Threat Categories",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Column {
                assessment.threatCategoriesDetected.forEach { category ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CyberMiniBadge(text = "VECTOR", color = CyberError)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = category.title,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = category.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }

    // 4. Explainable Security Findings
    if (result.findings.isNotEmpty()) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Detailed Heuristic Findings (${result.findings.size})",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))

        result.findings.forEach { finding ->
            FindingItemCard(finding = finding)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    // 5. Embedded Links with Recursive Link Intelligence
    if (result.extractedUrls.isNotEmpty()) {
        Spacer(modifier = Modifier.height(16.dp))
        CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CyberMiniBadge(text = "LINK INTEL", color = CyberCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Embedded Hyperlink Scrutiny (${result.extractedUrls.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            result.extractedUrls.forEach { url ->
                val analysis = result.urlAnalyses.firstOrNull { it.normalizedUrl.fullUrl == url || it.targetUrl == url }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CyberNavyCard)
                        .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = url,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = CyberCyan,
                                modifier = Modifier.weight(1f)
                            )
                            if (analysis != null) {
                                CyberMiniBadge(
                                    text = "${analysis.riskAssessment.score}/100",
                                    color = if (analysis.riskAssessment.score >= 60) CyberError else CyberSuccess
                                )
                            }
                        }
                        if (analysis != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = analysis.riskAssessment.summary,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }

    // 6. Positive Security Indicators (False Positive Defense)
    if (assessment.positiveIndicators.isNotEmpty()) {
        Spacer(modifier = Modifier.height(16.dp))
        CyberGlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = CyberSuccess.copy(alpha = 0.08f)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🛡️", fontSize = 16.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Authentic Security Indicators",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CyberSuccess
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            assessment.positiveIndicators.forEach { indicator ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(text = "•", color = CyberSuccess, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = indicator,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }
        }
    }

    // 7. Supplementary Hybrid AI Assessment
    if (result.aiAssessment != null) {
        Spacer(modifier = Modifier.height(16.dp))
        AiAssessmentCard(aiAssessment = result.aiAssessment)
    }
}

@Composable
private fun FindingItemCard(finding: MessageFinding) {
    val severityColor = when (finding.severity) {
        MessageFindingSeverity.CRITICAL -> CyberError
        MessageFindingSeverity.HIGH -> CyberError.copy(alpha = 0.85f)
        MessageFindingSeverity.MEDIUM -> CyberWarning
        MessageFindingSeverity.LOW -> CyberCyan
        MessageFindingSeverity.INFO -> TextSecondary
    }

    CyberGlassCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = severityColor.copy(alpha = 0.06f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CyberStatusChip(
                text = finding.severity.name,
                isOperational = finding.severity == MessageFindingSeverity.LOW || finding.severity == MessageFindingSeverity.INFO,
                activeColor = severityColor
            )
            CyberMiniBadge(
                text = "+${finding.riskContribution} pts",
                color = severityColor
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = finding.title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = finding.explanation,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        if (finding.evidence.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(CyberNavyCard)
                    .padding(8.dp)
            ) {
                Text(
                    text = "Trigger: \"${finding.evidence}\"",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan
                )
            }
        }
    }
}

@Composable
private fun AiAssessmentCard(aiAssessment: AiSupplementaryAssessment) {
    CyberGlassCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = CyberViolet.copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🧠", fontSize = 18.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Hybrid AI Context Analysis",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
            CyberMiniBadge(
                text = aiAssessment.provider,
                color = CyberViolet
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (!aiAssessment.content.isNullOrBlank()) {
            Text(
                text = aiAssessment.content,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Verification: ${aiAssessment.status}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = "Latency: ${aiAssessment.latencyMs} ms",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}
