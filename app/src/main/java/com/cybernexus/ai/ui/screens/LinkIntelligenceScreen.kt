package com.cybernexus.ai.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import com.cybernexus.ai.domain.link.model.FindingSeverity
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult
import com.cybernexus.ai.domain.link.model.LinkRiskLevel
import com.cybernexus.ai.domain.link.model.UrlFinding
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
import com.cybernexus.ai.ui.viewmodel.LinkIntelligenceUiState
import com.cybernexus.ai.ui.viewmodel.LinkIntelligenceViewModel

@Composable
fun LinkIntelligenceScreen(
    navigator: NexusNavigator,
    viewModel: LinkIntelligenceViewModel? = null,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val uiState = viewModel?.uiState ?: LinkIntelligenceUiState.Idle
    val urlInput = viewModel?.urlInput ?: ""
    val deepScan = viewModel?.deepScanEnabled ?: true
    val sslValidation = viewModel?.sslValidationEnabled ?: true
    val redirectUnpacking = viewModel?.redirectUnpackingEnabled ?: true
    val isAnalyzing = viewModel?.isAnalyzing ?: false

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 16.dp, backgroundColor = BaseVoid)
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
            CyberCrystalGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp
            ) {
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
                    CyberMiniBadge(text = "Hybrid AI Tier", color = CyberCyan)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Input section
            CyberCrystalGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp
            ) {
                Text(
                    text = "Inspect Target Hyperlink",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                CyberTextField(
                    value = urlInput,
                    onValueChange = { viewModel?.onUrlInputChanged(it) },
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

                InspectionToggleRow(
                    label = "Heuristic Phishing & Spoof Detection",
                    detail = "Checks for homograph attacks and punycode obfuscation",
                    isChecked = deepScan,
                    onToggle = { viewModel?.toggleDeepScan() }
                )

                InspectionToggleRow(
                    label = "SSL / TLS Certificate Scrutiny",
                    detail = "Verifies certificate authority and validity lifespan",
                    isChecked = sslValidation,
                    onToggle = { viewModel?.toggleSslValidation() }
                )

                InspectionToggleRow(
                    label = "Recursive Redirect Chain Unpacker",
                    detail = "Resolves shortened URLs to ultimate landing targets",
                    isChecked = redirectUnpacking,
                    onToggle = { viewModel?.toggleRedirectUnpacking() }
                )

                Spacer(modifier = Modifier.height(18.dp))

                CyberPrimaryButton(
                    text = if (isAnalyzing) "Analyzing Target Link..." else "Inspect Target Link",
                    onClick = { viewModel?.analyzeUrl() },
                    enabled = urlInput.isNotBlank() && !isAnalyzing
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // State-driven rendering
            when (uiState) {
                is LinkIntelligenceUiState.Idle -> {
                    // Operational Information Card
                    CyberGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = CyberNavyCard.copy(alpha = 0.5f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CyberMiniBadge(text = "Multi-Signal Engine", color = CyberViolet)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Inspection Capabilities",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Link Intelligence performs deterministic structure analysis, detects brand impersonation, traces recursive redirect trajectories, audits TLS certificates, and synthesizes security verdicts using the Hybrid AI Orchestrator.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                is LinkIntelligenceUiState.Analyzing -> {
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
                                color = CyberCyan,
                                strokeWidth = 3.dp
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "Analyzing Target Link",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = uiState.statusMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberCyan
                                )
                            }
                        }
                    }
                }

                is LinkIntelligenceUiState.Error -> {
                    CyberGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = CyberError.copy(alpha = 0.15f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "⚠️", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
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

                is LinkIntelligenceUiState.Success -> {
                    AnalysisResultDashboard(
                        result = uiState.result,
                        onReset = { viewModel?.reset() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AnalysisResultDashboard(
    result: LinkAnalysisResult,
    onReset: () -> Unit
) {
    val risk = result.riskAssessment
    val (badgeColor, riskIcon) = when (risk.level) {
        LinkRiskLevel.CRITICAL -> Pair(CyberError, "🚨")
        LinkRiskLevel.HIGH -> Pair(CyberError, "⚠️")
        LinkRiskLevel.MEDIUM -> Pair(CyberWarning, "⚡")
        LinkRiskLevel.GUARDED -> Pair(CyberCyan, "🛡️")
        LinkRiskLevel.LOW -> Pair(CyberSuccess, "✅")
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Overall Risk Verdict Card
        CyberGlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = badgeColor.copy(alpha = 0.12f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(badgeColor.copy(alpha = 0.25f), CircleShape)
                        .border(1.5.dp, badgeColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = riskIcon, fontSize = 24.sp)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CyberMiniBadge(text = risk.level.displayName, color = badgeColor)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Score: ${risk.score}/100",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = badgeColor
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = risk.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Recommended Action Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x22000000))
                    .border(1.dp, badgeColor.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Text(
                        text = "RECOMMENDED ACTION:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = badgeColor
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = risk.recommendedAction,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = TextPrimary
                    )
                }
            }
        }

        // Target URL Breakdown Card
        CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "URL Breakdown & Infrastructure",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))

            ResultDetailRow("Target URL", result.targetUrl)
            ResultDetailRow("Hostname", result.normalizedUrl.host)
            ResultDetailRow("Protocol Scheme", "${result.normalizedUrl.scheme}://")
            ResultDetailRow("Port", result.normalizedUrl.port.toString())
            ResultDetailRow("Subdomain Count", result.normalizedUrl.subdomainCount.toString())

            if (result.normalizedUrl.isIpAddress) {
                ResultDetailRow("Host Type", "Direct Numeric IP Address")
            }
            if (result.normalizedUrl.hasPunycode) {
                ResultDetailRow("Punycode Host", result.normalizedUrl.punycodeDecodedHost ?: "Detected")
            }
        }

        // Identified Findings Card
        CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Security Findings (${risk.findings.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                if (risk.findings.isEmpty()) {
                    CyberMiniBadge(text = "CLEAN", color = CyberSuccess)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            if (risk.findings.isEmpty()) {
                Text(
                    text = "No malicious signatures, homograph spoofing, or deceptive structures detected.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            } else {
                risk.findings.forEach { finding ->
                    FindingItem(finding = finding)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        // Redirect Analysis Card (if available)
        result.redirectAnalysis?.let { redirects ->
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Redirect Trajectory (${redirects.totalHops} hops)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (redirects.hops.isEmpty()) {
                    Text(
                        text = "Direct destination: No intermediate redirect hops detected.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                } else {
                    redirects.hops.forEach { hop ->
                        Text(
                            text = "Hop ${hop.hopNumber} [HTTP ${hop.statusCode}]: ${hop.fromUrl} ➔ ${hop.toUrl}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (hop.isHttpsDowngrade || hop.isPrivateDestination) CyberError else TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }

        // Domain & TLS Intelligence Card (if available)
        result.domainIntelligence?.let { domain ->
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Domain & TLS Intelligence",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                ResultDetailRow("Registrable Domain", domain.registrableDomain)
                ResultDetailRow(
                    "DNS Resolution",
                    if (domain.isDnsResolved) domain.resolvedIps.joinToString(", ") else "Unresolved / Offline"
                )
                ResultDetailRow(
                    "TLS Certificate",
                    when (domain.isTlsValid) {
                        true -> "Valid (Expires: ${domain.tlsExpiry ?: "N/A"})"
                        false -> "Invalid / Untrusted / Mismatch"
                        null -> "Unverified (HTTP / Offline)"
                    }
                )
            }
        }

        // Hybrid AI Synthesis Card
        result.aiAssessment?.let { ai ->
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = CyberViolet.copy(alpha = 0.12f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CyberMiniBadge(text = ai.provider, color = CyberViolet)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Hybrid AI Verdict",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = ai.content ?: "AI evaluation complete.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
            }
        }

        // Reset Button
        CyberSecondaryButton(
            text = "Inspect Another Hyperlink",
            onClick = onReset,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun FindingItem(finding: UrlFinding) {
    val severityColor = when (finding.severity) {
        FindingSeverity.CRITICAL -> CyberError
        FindingSeverity.HIGH -> CyberError
        FindingSeverity.MEDIUM -> CyberWarning
        FindingSeverity.LOW -> CyberCyan
        FindingSeverity.INFO -> CyberElectricBlue
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(CyberNavyCard)
            .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = finding.title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                CyberMiniBadge(text = finding.severity.name, color = severityColor)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = finding.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Evidence: ${finding.evidence}",
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan
            )
        }
    }
}

@Composable
private fun ResultDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = TextPrimary
        )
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
