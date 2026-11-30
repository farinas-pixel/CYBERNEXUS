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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.domain.link.model.LinkRiskLevel
import com.cybernexus.ai.domain.opportunity.model.OpportunityAnalysisResult
import com.cybernexus.ai.domain.opportunity.model.OpportunityFinding
import com.cybernexus.ai.domain.opportunity.model.OpportunityFindingSeverity
import com.cybernexus.ai.domain.opportunity.model.OpportunityRiskLevel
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
import com.cybernexus.ai.ui.viewmodel.OpportunityXRayUiState
import com.cybernexus.ai.ui.viewmodel.OpportunityXRayViewModel

/**
 * Opportunity X-Ray forensic audit screen.
 * Evaluates job offers, recruitment pitches, investment proposals, and task gigs
 * for Ponzi schemes, advance-fee fraud, MLM pyramids, and recruiter impersonation.
 */
@Composable
fun OpportunityXRayScreen(
    navigator: NexusNavigator,
    viewModel: OpportunityXRayViewModel? = null,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val presetScrollState = rememberScrollState()

    // Local fallback state if ViewModel is not provided
    var localOrg by remember { mutableStateOf("") }
    var localPitch by remember { mutableStateOf("") }

    val organizationInput = viewModel?.organizationInput ?: localOrg
    val pitchInput = viewModel?.pitchInput ?: localPitch
    val uiState = viewModel?.uiState ?: OpportunityXRayUiState.Idle
    val isAnalyzing = viewModel?.isAnalyzing ?: false

    val fraudSignatures = listOf(
        "Guaranteed Return & Ponzi Signatures" to "Audits impossible yield promises and high-frequency payout claims",
        "Advance Fee & Equipment Reversal" to "Flags requests for upfront deposits, gift cards, or crypto transfers",
        "Anonymous Recruiter Identity" to "Cross-references domain registrar data against official enterprise domains",
        "Encrypted Chat Redirection" to "Detects pressure to move communication immediately off official platforms",
        "Task & Review Manipulation" to "Uncovers micro-task rating traps demanding prepaid account recharges"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 16.dp, backgroundColor = BaseVoid)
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
            CyberCrystalGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp
            ) {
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

            Spacer(modifier = Modifier.height(16.dp))

            // Rapid Audit Scenario Presets
            if (viewModel != null && viewModel.presets.isNotEmpty()) {
                Text(
                    text = "Audit Scenario Presets",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(presetScrollState),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    viewModel.presets.forEach { preset ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(CyberNavyCard)
                                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                                .clickable { viewModel.loadPreset(preset) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = preset.title,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = CyberCyan
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Input Form
            CyberCrystalGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp
            ) {
                Text(
                    text = "Submit Opportunity Details",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                CyberTextField(
                    value = organizationInput,
                    onValueChange = {
                        if (viewModel != null) viewModel.onOrganizationChanged(it) else localOrg = it
                    },
                    label = "Company or Entity Name (Optional)",
                    placeholder = "e.g. Apex Global Trading LLC"
                )

                Spacer(modifier = Modifier.height(14.dp))

                CyberTextField(
                    value = pitchInput,
                    onValueChange = {
                        if (viewModel != null) viewModel.onPitchChanged(it) else localPitch = it
                    },
                    label = "Opportunity Pitch / Offer Letter",
                    placeholder = "Paste the recruitment email, WhatsApp pitch, job description, or investment proposal...",
                    singleLine = false,
                    maxLines = 5
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CyberPrimaryButton(
                        text = if (isAnalyzing) "Auditing..." else "Perform X-Ray Analysis",
                        onClick = { viewModel?.analyzeOpportunity() },
                        enabled = !isAnalyzing && (organizationInput.isNotBlank() || pitchInput.isNotBlank()),
                        modifier = Modifier.weight(1f)
                    )

                    if (organizationInput.isNotBlank() || pitchInput.isNotBlank()) {
                        CyberSecondaryButton(
                            text = "Clear",
                            onClick = {
                                if (viewModel != null) viewModel.clear() else {
                                    localOrg = ""
                                    localPitch = ""
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Analyzing Progress State
            AnimatedVisibility(
                visible = isAnalyzing,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            color = CyberCyan,
                            strokeWidth = 3.dp
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = (uiState as? OpportunityXRayUiState.Analyzing)?.statusMessage
                                ?: "Forensic scan in progress...",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }
            }

            // Error State
            if (uiState is OpportunityXRayUiState.Error) {
                Spacer(modifier = Modifier.height(12.dp))
                CyberGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderBrush = SolidColor(CyberError.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "Audit Error",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberError
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Success Results
            if (uiState is OpportunityXRayUiState.Success) {
                Spacer(modifier = Modifier.height(16.dp))
                OpportunityAuditResultView(result = uiState.result)
            }

            // Informational Matrix (shown when idle)
            if (uiState is OpportunityXRayUiState.Idle) {
                Spacer(modifier = Modifier.height(18.dp))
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
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

/**
 * Forensic analysis result presentation view.
 */
@Composable
private fun OpportunityAuditResultView(result: OpportunityAnalysisResult) {
    val assessment = result.riskAssessment
    val tierColor = when (assessment.level) {
        OpportunityRiskLevel.CRITICAL -> CyberError
        OpportunityRiskLevel.HIGH -> CyberWarning
        OpportunityRiskLevel.MEDIUM -> Color(0xFFF59E0B)
        OpportunityRiskLevel.GUARDED -> CyberElectricBlue
        OpportunityRiskLevel.LOW -> CyberSuccess
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Master Risk Score Card
        CyberGlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderBrush = SolidColor(tierColor.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .background(tierColor.copy(alpha = 0.15f), CircleShape)
                        .border(2.dp, tierColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${assessment.score}",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = tierColor
                        )
                        Text(
                            text = "/100",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    CyberMiniBadge(text = assessment.level.displayName.uppercase(), color = tierColor)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (assessment.score >= 60) "High Fraud Risk Signal" else "Risk Evaluation Verdict",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = assessment.summary,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            // Detected category chips
            if (assessment.detectedCategories.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    assessment.detectedCategories.forEach { cat ->
                        CyberMiniBadge(text = cat.title, color = tierColor)
                    }
                }
            }
        }

        // Incomplete Verification Warning Card
        if (assessment.isIncompleteVerification) {
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = CyberNavyCard.copy(alpha = 0.6f),
                borderBrush = SolidColor(CyberViolet.copy(alpha = 0.4f))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "⚠️", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Corporate Registry Status: Uncorroborated",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CyberViolet
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = assessment.incompleteVerificationReason
                        ?: "Independent corporate registration could not be verified against official registries. Analysis represents heuristic and structural assessment.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Recommended Defensive Action
        CyberGlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderBrush = SolidColor(if (assessment.score >= 60) CyberError.copy(alpha = 0.4f) else GlassBorder)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🛡️", fontSize = 16.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Recommended Defensive Action",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = assessment.recommendedAction,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (assessment.score >= 60) CyberError else CyberCyan
            )
        }

        // Extracted Artifacts Summary
        val ext = result.extractedData
        if (ext.companyNames.isNotEmpty() || ext.recruiterEmails.isNotEmpty() || ext.compensationClaims.isNotEmpty() || ext.communicationChannels.isNotEmpty()) {
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Extracted Entity Artifacts",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (ext.companyNames.isNotEmpty()) {
                    ArtifactRow("Claimed Entity", ext.companyNames.joinToString(", "))
                }
                if (ext.recruiterNames.isNotEmpty()) {
                    ArtifactRow("Recruiter / Contact", ext.recruiterNames.joinToString(", "))
                }
                if (ext.jobTitles.isNotEmpty()) {
                    ArtifactRow("Claimed Role", ext.jobTitles.joinToString(", "))
                }
                if (ext.jobDescriptions.isNotEmpty()) {
                    ArtifactRow("Responsibilities", ext.jobDescriptions.joinToString("; "))
                }
                if (ext.recruiterEmails.isNotEmpty()) {
                    ArtifactRow("Email Address", ext.recruiterEmails.joinToString(", "))
                }
                if (ext.compensationClaims.isNotEmpty()) {
                    ArtifactRow("Compensation / Return", ext.compensationClaims.joinToString(", "))
                }
                if (ext.feeDemands.isNotEmpty()) {
                    ArtifactRow("Demanded Fees", ext.feeDemands.joinToString(", "))
                }
                if (ext.communicationChannels.isNotEmpty()) {
                    ArtifactRow(
                        "Off-Platform Chats",
                        ext.communicationChannels.joinToString(", ") { "${it.platform}: ${it.handleOrLink}" }
                    )
                }
            }
        }

        // Detailed Findings & Evidence
        if (assessment.findings.isNotEmpty()) {
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Forensic Findings & Evidence (${assessment.findings.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                assessment.findings.forEach { finding ->
                    FindingCard(finding = finding)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        // Payment & QR Intelligence Card
        if (ext.paymentDetails.isNotEmpty() || result.qrAnalyses.isNotEmpty()) {
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderBrush = SolidColor(CyberViolet.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Payment & Financial Intelligence",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    CyberMiniBadge(text = "STRICTLY LOCAL", color = CyberViolet)
                }
                Spacer(modifier = Modifier.height(8.dp))

                ext.paymentDetails.forEach { p ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CyberMiniBadge(text = p.type.label, color = CyberWarning)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = p.addressOrInstruction,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = TextPrimary
                        )
                    }
                }

                if (result.qrAnalyses.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Embedded QR / URI Audits (${result.qrAnalyses.size}):",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberCyan
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    result.qrAnalyses.forEach { qr ->
                        val qrColor = when (qr.riskAssessment.level) {
                            com.cybernexus.ai.domain.qr.model.QrRiskLevel.CRITICAL -> CyberError
                            com.cybernexus.ai.domain.qr.model.QrRiskLevel.HIGH -> CyberWarning
                            com.cybernexus.ai.domain.qr.model.QrRiskLevel.MEDIUM -> Color(0xFFF59E0B)
                            com.cybernexus.ai.domain.qr.model.QrRiskLevel.GUARDED -> CyberElectricBlue
                            com.cybernexus.ai.domain.qr.model.QrRiskLevel.LOW -> CyberSuccess
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CyberMiniBadge(text = qr.parsedPayload.payloadType.name, color = qrColor)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = qr.parsedPayload.normalizedContent,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = TextPrimary,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${qr.riskAssessment.score}/100",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = qrColor
                            )
                        }
                    }
                }
            }
        }

        // Link Intelligence Findings
        if (result.urlAnalyses.isNotEmpty()) {
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Embedded Link Audits (${result.urlAnalyses.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                result.urlAnalyses.forEach { link ->
                    val linkColor = when (link.riskAssessment.level) {
                        LinkRiskLevel.CRITICAL -> CyberError
                        LinkRiskLevel.HIGH -> CyberWarning
                        LinkRiskLevel.MEDIUM -> Color(0xFFF59E0B)
                        LinkRiskLevel.GUARDED -> CyberElectricBlue
                        LinkRiskLevel.LOW -> CyberSuccess
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CyberMiniBadge(text = link.riskAssessment.level.displayName, color = linkColor)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = link.normalizedUrl.fullUrl,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${link.riskAssessment.score}/100",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = linkColor
                        )
                    }
                }
            }
        }

        // Hybrid AI Supplementary Assessment
        if (result.aiAssessment != null) {
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = CyberNavyCard.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CyberMiniBadge(text = result.aiAssessment.provider, color = CyberCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AI Forensic Synthesis",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    CyberStatusChip(text = result.aiAssessment.status, isOperational = true)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = result.aiAssessment.content ?: "AI verification completed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Positive Guardrails
        if (assessment.positiveIndicators.isNotEmpty()) {
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderBrush = SolidColor(CyberSuccess.copy(alpha = 0.4f))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "✅", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Legitimate Corporate Indicators Detected",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CyberSuccess
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                assessment.positiveIndicators.forEach { ind ->
                    Text(
                        text = "• $ind",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FindingCard(finding: OpportunityFinding) {
    val sevColor = when (finding.severity) {
        OpportunityFindingSeverity.CRITICAL -> CyberError
        OpportunityFindingSeverity.HIGH -> CyberWarning
        OpportunityFindingSeverity.MEDIUM -> Color(0xFFF59E0B)
        OpportunityFindingSeverity.LOW -> CyberElectricBlue
        OpportunityFindingSeverity.INFO -> CyberCyan
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(CyberNavyCard)
            .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CyberMiniBadge(text = finding.severity.name, color = sevColor)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = finding.title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "+${finding.riskContribution}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = sevColor
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = finding.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            if (finding.evidence.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = finding.evidence,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.Monospace,
                        color = CyberCyan.copy(alpha = 0.9f)
                    )
                )
            }
        }
    }
}

@Composable
private fun ArtifactRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = CyberCyan,
            modifier = Modifier.width(130.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
    }
}
