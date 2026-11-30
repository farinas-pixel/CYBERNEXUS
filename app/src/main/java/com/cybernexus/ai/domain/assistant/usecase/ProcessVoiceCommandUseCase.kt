package com.cybernexus.ai.domain.assistant.usecase

import com.cybernexus.ai.core.security.NexusLogger
import com.cybernexus.ai.core.security.SensitiveDataSanitizer
import com.cybernexus.ai.core.security.SensitiveDataSanitizerImpl
import com.cybernexus.ai.domain.ai.model.AiRequest
import com.cybernexus.ai.domain.ai.model.AiTaskCategory
import com.cybernexus.ai.domain.ai.model.PrivacyClassification
import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.ai.orchestrator.AiOrchestrator
import com.cybernexus.ai.domain.assistant.model.AssistantResponseData
import com.cybernexus.ai.domain.assistant.model.AssistantResult
import com.cybernexus.ai.domain.assistant.model.AssistantSpeechError
import com.cybernexus.ai.domain.assistant.model.AssistantVoiceIntent
import com.cybernexus.ai.domain.link.usecase.AnalyzeLinkUseCase
import com.cybernexus.ai.domain.message.usecase.AnalyzeMessageUseCase
import com.cybernexus.ai.domain.opportunity.usecase.AnalyzeOpportunityUseCase
import com.cybernexus.ai.domain.qr.usecase.AnalyzeQrPayloadUseCase
import com.cybernexus.ai.navigation.NavDestination
import java.util.Locale
import java.util.UUID

/**
 * Domain UseCase evaluating recognized voice queries, classifying security intents,
 * delegating to existing forensic engines, and enforcing strict client-side privacy boundaries.
 */
class ProcessVoiceCommandUseCase(
    private val orchestrator: AiOrchestrator,
    private val linkUseCase: AnalyzeLinkUseCase,
    private val messageUseCase: AnalyzeMessageUseCase,
    private val qrUseCase: AnalyzeQrPayloadUseCase,
    private val opportunityUseCase: AnalyzeOpportunityUseCase,
    private val sanitizer: SensitiveDataSanitizer = SensitiveDataSanitizerImpl()
) {

    companion object {
        private const val TAG = "ProcessVoiceCommand"
        private val URL_PATTERN = Regex(
            """(?i)\b(?:https?://|www\.)\S+|(?:[a-zA-Z0-9-]+\.)+(?:com|org|net|io|ai|top|xyz|gov|edu|info|biz|co)\b[/\S]*"""
        )
    }

    suspend operator fun invoke(
        rawTranscript: String,
        processingPreference: ProcessingPreference = ProcessingPreference.HYBRID_AUTO
    ): AssistantResult<AssistantResponseData> {
        val trimmed = rawTranscript.trim()
        if (trimmed.isBlank()) {
            return AssistantResult.Failure(
                error = "Empty transcript received",
                speechError = AssistantSpeechError.NoSpeechDetected
            )
        }

        // 1. Strict Privacy Classification: Detect credentials, OTPs, financial tokens, private IPs
        val privacyMeta = sanitizer.classifyPrivacyLevel(trimmed)
        val isStrictlyLocal = privacyMeta.privacyClassification == PrivacyClassification.STRICTLY_LOCAL

        if (isStrictlyLocal) {
            NexusLogger.w(TAG, "Sensitive artifacts detected in spoken transcript. Enforcing STRICTLY_LOCAL quarantine.")
        }

        val lower = trimmed.lowercase(Locale.ROOT)

        // 2. Intent Routing & Delegation
        return try {
            // Check for Sequential Voice Navigation Intent first
            when (val navMatch = resolveNavigationMatch(lower)) {
                is NavigationMatch.Success -> handleNavigationSuccess(navMatch.destination, navMatch.spokenTitle, isStrictlyLocal)
                is NavigationMatch.Ambiguous -> handleNavigationAmbiguous(navMatch.prompt, isStrictlyLocal)
                is NavigationMatch.Unsupported -> handleNavigationUnsupported(navMatch.target, isStrictlyLocal)
                NavigationMatch.None -> {
                    // Fall through to domain security-analysis intents
                    when {
                        // Message / Smishing Intent (prioritized when explicit message cues are present or no standalone URL is present)
                        hasMessageIntent(lower) && (!URL_PATTERN.containsMatchIn(lower) || isExplicitMessageInquiry(lower)) -> {
                            handleMessageCommand(trimmed, isStrictlyLocal, processingPreference)
                        }

                        // Link Intelligence Intent
                        hasLinkIntent(lower) -> handleLinkCommand(trimmed, isStrictlyLocal, processingPreference)

                        // Message / Smishing Intent fallback
                        hasMessageIntent(lower) -> handleMessageCommand(trimmed, isStrictlyLocal, processingPreference)

                        // QR Shield / Quishing Intent
                        hasQrIntent(lower) -> handleQrCommand(trimmed, isStrictlyLocal, processingPreference)

                        // Opportunity X-Ray Intent
                        hasOpportunityIntent(lower) -> handleOpportunityCommand(trimmed, isStrictlyLocal, processingPreference)

                        // General Cybersecurity Advisory via Hybrid AI Orchestrator
                        else -> handleGeneralAdvisoryCommand(trimmed, isStrictlyLocal, privacyMeta.privacyClassification, processingPreference)
                    }
                }
            }
        } catch (e: Exception) {
            NexusLogger.e(TAG, "Voice command processing failed: ${e.message}", e)
            AssistantResult.Failure("Command processing error: ${e.message ?: "Unknown failure"}")
        }
    }

    private sealed interface NavigationMatch {
        data class Success(val destination: NavDestination, val spokenTitle: String) : NavigationMatch
        data class Ambiguous(val prompt: String) : NavigationMatch
        data class Unsupported(val target: String) : NavigationMatch
        data object None : NavigationMatch
    }

    private fun resolveNavigationMatch(lower: String): NavigationMatch {
        // 1. If it contains a URL pattern or payload scheme, it is an analysis query, not navigation
        if (URL_PATTERN.containsMatchIn(lower) || lower.contains("upi://") || lower.contains("http://") || lower.contains("https://")) {
            return NavigationMatch.None
        }

        // 2. If it contains security forensic inquiry triggers, it is analysis, not navigation
        val forensicInquiryPrefixes = listOf(
            "check this", "is this", "audit this", "analyze this", "inspect this",
            "verify this", "test this", "check link", "check url", "check message",
            "check sms", "check qr", "audit qr", "audit opportunity", "is this email",
            "is this smishing", "is this phishing", "is this legit", "is this fake"
        )
        if (forensicInquiryPrefixes.any { lower.startsWith(it) }) {
            return NavigationMatch.None
        }

        // 3. Check for direct "Scan QR" / "Scan QR Code" navigation commands
        if (lower == "scan qr" || lower == "scan qr code" || lower == "scan a qr code" || lower == "scan qr-code") {
            return NavigationMatch.Success(NavDestination.QrShield, "Opening QR Shield.")
        }

        // 4. Check navigation action prefixes
        val navPrefixes = listOf("open ", "go to ", "navigate to ", "launch ", "view ", "show ", "take me to ")
        val matchingPrefix = navPrefixes.firstOrNull { lower.startsWith(it) }

        // Also support speaking just the destination name directly (e.g. "dashboard")
        val rawTarget = if (matchingPrefix != null) {
            lower.removePrefix(matchingPrefix).trim().trim('.', '!', '?')
        } else if (lower == "dashboard" || lower == "command centre" || lower == "command center") {
            lower
        } else {
            return NavigationMatch.None
        }

        if (rawTarget.isBlank()) {
            return NavigationMatch.Ambiguous("Which screen would you like to open? Please specify Dashboard, Message Intelligence, Link Scanner, QR Shield, or another module.")
        }

        // 5. Ambiguous target checks
        if (rawTarget == "scanner" || rawTarget == "the scanner") {
            return NavigationMatch.Ambiguous("Which scanner would you like to open? Please specify Link Scanner or QR Shield.")
        }
        if (rawTarget == "intelligence" || rawTarget == "the intelligence") {
            return NavigationMatch.Ambiguous("Which intelligence module would you like to open? Please specify Link Scanner or Message Intelligence.")
        }
        if (rawTarget == "security" || rawTarget == "the security") {
            return NavigationMatch.Ambiguous("Which security screen would you like to open? Please specify App Security or Dashboard.")
        }

        // 6. Supported destination exact and fuzzy matching
        return when {
            // Dashboard
            rawTarget == "dashboard" || rawTarget == "command centre" || rawTarget == "command center" || rawTarget == "home" -> {
                NavigationMatch.Success(NavDestination.Dashboard, "Opening Dashboard.")
            }
            // Message Intelligence
            rawTarget == "message intelligence" || rawTarget == "messages" || rawTarget == "message scanner" ||
            rawTarget == "sms scanner" || rawTarget == "sms intelligence" || rawTarget == "text scanner" -> {
                NavigationMatch.Success(NavDestination.MessageIntelligence, "Opening Message Intelligence.")
            }
            // Link Intelligence
            rawTarget == "link scanner" || rawTarget == "link intelligence" || rawTarget == "url scanner" ||
            rawTarget == "website scanner" || rawTarget == "link security" -> {
                NavigationMatch.Success(NavDestination.LinkIntelligence, "Opening Link Scanner.")
            }
            // QR Shield
            rawTarget == "qr shield" || rawTarget == "qr code" || rawTarget == "qr" ||
            rawTarget == "qr scanner" || rawTarget == "qr code scanner" || rawTarget == "quishing shield" -> {
                NavigationMatch.Success(NavDestination.QrShield, "Opening QR Shield.")
            }
            // Opportunity X-Ray
            rawTarget == "opportunity x-ray" || rawTarget == "opportunity xray" || rawTarget == "opportunity" ||
            rawTarget == "job scanner" || rawTarget == "job scam scanner" || rawTarget == "x-ray" || rawTarget == "xray" -> {
                NavigationMatch.Success(NavDestination.OpportunityXRay, "Opening Opportunity X-Ray.")
            }
            // Privacy Guardian
            rawTarget == "privacy guardian" || rawTarget == "privacy" || rawTarget == "privacy shield" -> {
                NavigationMatch.Success(NavDestination.PrivacyGuardian, "Opening Privacy Guardian.")
            }
            // App Security
            rawTarget == "app security" || rawTarget == "app security review" || rawTarget == "apps" -> {
                NavigationMatch.Success(NavDestination.AppSecurity, "Opening App Security.")
            }
            // Threat Connection
            rawTarget == "threat connection" || rawTarget == "threat connection engine" || rawTarget == "threats" -> {
                NavigationMatch.Success(NavDestination.ThreatConnection, "Opening Threat Connection.")
            }
            // Activity History
            rawTarget == "activity history" || rawTarget == "history" || rawTarget == "activity" ||
            rawTarget == "security alerts" || rawTarget == "alerts" || rawTarget == "activity and security alerts" -> {
                NavigationMatch.Success(NavDestination.ActivityHistory, "Opening Activity History.")
            }
            // Phase 1 Foundation
            rawTarget == "foundation" || rawTarget == "phase 1 foundation" -> {
                NavigationMatch.Success(NavDestination.Foundation, "Opening Foundation screen.")
            }
            // Phase 2 Wave 1 Tactical Screens
            rawTarget == "active protection" || rawTarget == "protection" || rawTarget == "shield" || rawTarget == "autonomous protection" -> {
                NavigationMatch.Success(NavDestination.ActiveProtection, "Opening Active Protection.")
            }
            rawTarget == "global threat intelligence" || rawTarget == "threat intel" || rawTarget == "global threats" || rawTarget == "threat map" -> {
                NavigationMatch.Success(NavDestination.GlobalThreatIntel, "Opening Global Threat Intelligence.")
            }
            rawTarget == "soc" || rawTarget == "soc command center" || rawTarget == "soc hud" || rawTarget == "security operations center" -> {
                NavigationMatch.Success(NavDestination.SocCommandCenterHud, "Opening SOC Command Center.")
            }
            rawTarget == "quantum vault" || rawTarget == "key vault" || rawTarget == "vault" || rawTarget == "quantum key vault" || rawTarget == "encryption keys" -> {
                NavigationMatch.Success(NavDestination.QuantumKeyVault, "Opening Quantum Key Vault.")
            }
            // Phase 3 Wave 2 Tactical Screens
            rawTarget == "quantum ai core" || rawTarget == "ai core" || rawTarget == "quantum core" -> {
                NavigationMatch.Success(NavDestination.QuantumAiCore, "Opening Quantum AI Core.")
            }
            rawTarget == "kill chain" || rawTarget == "attack graph" || rawTarget == "kill chain attack graph" -> {
                NavigationMatch.Success(NavDestination.KillChainAttackGraph, "Opening Kill Chain Attack Graph.")
            }
            rawTarget == "dark web" || rawTarget == "dark web breach" || rawTarget == "breach monitor" || rawTarget == "data breach" -> {
                NavigationMatch.Success(NavDestination.DarkWebBreach, "Opening Dark Web Breach Monitor.")
            }
            rawTarget == "adversary simulation" || rawTarget == "simulation" || rawTarget == "red team" || rawTarget == "breach simulation" -> {
                NavigationMatch.Success(NavDestination.AdversarySimulation, "Opening Adversary Simulation.")
            }
            rawTarget == "zero trust" || rawTarget == "zero trust settings" || rawTarget == "governance" || rawTarget == "zero trust governance" -> {
                NavigationMatch.Success(NavDestination.ZeroTrustSettings, "Opening Zero Trust Governance.")
            }
            rawTarget == "key lifecycle" || rawTarget == "hsm" || rawTarget == "key manager" || rawTarget == "hsm cluster" -> {
                NavigationMatch.Success(NavDestination.CryptographicKeyLifecycle, "Opening Key Lifecycle HSM.")
            }
            rawTarget == "quarantine" || rawTarget == "scan quarantine" || rawTarget == "quantum scan quarantine" -> {
                NavigationMatch.Success(NavDestination.QuantumScanQuarantine, "Opening Quantum Scan Quarantine.")
            }
            // Phase 4 Enterprise & Enclave Consoles
            rawTarget == "executive compliance" || rawTarget == "compliance" -> {
                NavigationMatch.Success(NavDestination.ExecutiveCompliance, "Opening Executive Compliance.")
            }
            rawTarget == "field console" || rawTarget == "field tablet" || rawTarget == "field tablet console" -> {
                NavigationMatch.Success(NavDestination.FieldTabletConsole, "Opening Field Tablet Console.")
            }
            rawTarget == "mesh topology" || rawTarget == "global mesh" || rawTarget == "global mesh topology" -> {
                NavigationMatch.Success(NavDestination.GlobalMeshTopology, "Opening Global Mesh Topology.")
            }
            rawTarget == "enclave onboarding" || rawTarget == "enclave" -> {
                NavigationMatch.Success(NavDestination.EnclaveOnboarding, "Opening Enclave Onboarding.")
            }
            rawTarget == "neural biometric attestation" || rawTarget == "biometric attestation" || rawTarget == "biometrics" -> {
                NavigationMatch.Success(NavDestination.NeuralBiometricAttestation, "Opening Neural Biometric Attestation.")
            }
            rawTarget == "threat forensic remediation" || rawTarget == "forensic remediation" || rawTarget == "forensics" -> {
                NavigationMatch.Success(NavDestination.ThreatForensicRemediation, "Opening Forensic Remediation.")
            }
            rawTarget == "pam identity governance" || rawTarget == "pam" || rawTarget == "identity governance" || rawTarget == "privileged access" -> {
                NavigationMatch.Success(NavDestination.PamIdentityGovernance, "Opening PAM Identity Governance.")
            }
            // Nexus Assistant (already active)
            rawTarget == "nexus assistant" || rawTarget == "assistant" || rawTarget == "voice assistant" -> {
                NavigationMatch.Ambiguous("You are already on the Nexus AI Assistant screen.")
            }
            // Explicitly unsupported destination
            else -> {
                NavigationMatch.Unsupported(rawTarget)
            }
        }
    }

    private fun handleNavigationSuccess(
        destination: NavDestination,
        spokenConfirmation: String,
        isStrictlyLocal: Boolean
    ): AssistantResult<AssistantResponseData> {
        return AssistantResult.Success(
            AssistantResponseData(
                id = UUID.randomUUID().toString(),
                spokenText = spokenConfirmation,
                displayText = "Navigating to ${destination.title}...",
                intent = AssistantVoiceIntent.NavigationRequest(
                    targetScreen = destination.route,
                    destination = destination
                ),
                provider = "Navigation Router",
                isLocalOnly = isStrictlyLocal
            )
        )
    }

    private fun handleNavigationAmbiguous(
        clarificationPrompt: String,
        isStrictlyLocal: Boolean
    ): AssistantResult<AssistantResponseData> {
        return AssistantResult.Success(
            AssistantResponseData(
                id = UUID.randomUUID().toString(),
                spokenText = clarificationPrompt,
                displayText = clarificationPrompt,
                intent = AssistantVoiceIntent.NavigationRequest(
                    targetScreen = "ambiguous",
                    destination = null
                ),
                provider = "Navigation Router",
                isLocalOnly = isStrictlyLocal
            )
        )
    }

    private fun handleNavigationUnsupported(
        target: String,
        isStrictlyLocal: Boolean
    ): AssistantResult<AssistantResponseData> {
        val spoken = "The requested destination is not supported. You can navigate to Dashboard, Message Intelligence, Link Scanner, QR Shield, Opportunity X-Ray, Privacy Guardian, App Security, Threat Connection, or Activity History."
        val display = "The requested destination \"$target\" is not supported. Available: Dashboard, Link Scanner, Message Intelligence, QR Shield, Opportunity X-Ray, Privacy Guardian, App Security, Threat Connection, Activity History."
        return AssistantResult.Success(
            AssistantResponseData(
                id = UUID.randomUUID().toString(),
                spokenText = spoken,
                displayText = display,
                intent = AssistantVoiceIntent.NavigationRequest(
                    targetScreen = target,
                    destination = null
                ),
                provider = "Navigation Router",
                isLocalOnly = isStrictlyLocal
            )
        )
    }

    private fun hasLinkIntent(lower: String): Boolean {
        return URL_PATTERN.containsMatchIn(lower) ||
                lower.contains("link") ||
                lower.contains("url") ||
                lower.contains("website") ||
                lower.contains("web address") ||
                lower.contains("domain")
    }

    private fun hasMessageIntent(lower: String): Boolean {
        return lower.contains("message") ||
                lower.contains("sms") ||
                lower.contains("text message") ||
                lower.contains("smishing") ||
                lower.contains("whatsapp") ||
                lower.contains("telegram") ||
                lower.contains("sender")
    }

    private fun isExplicitMessageInquiry(lower: String): Boolean {
        val messagePrefixes = listOf(
            "is this message", "is this sms", "is this smishing", "is this email",
            "check message", "check this message", "check sms", "check this sms",
            "check smishing", "check whatsapp", "check telegram",
            "audit message", "audit this message", "audit sms", "audit smishing",
            "analyze message", "analyze this message", "analyze sms", "analyze smishing",
            "inspect message", "verify message"
        )
        return messagePrefixes.any { lower.startsWith(it) }
    }

    private fun hasQrIntent(lower: String): Boolean {
        return lower.contains("qr") ||
                lower.contains("quishing") ||
                lower.contains("qr code") ||
                lower.contains("barcode")
    }

    private fun hasOpportunityIntent(lower: String): Boolean {
        return lower.contains("job offer") ||
                lower.contains("investment") ||
                lower.contains("ponzi") ||
                lower.contains("guaranteed profit") ||
                lower.contains("recruitment") ||
                lower.contains("hiring pitch") ||
                lower.contains("crypto return") ||
                lower.contains("advance fee") ||
                lower.contains("opportunity")
    }

    private suspend fun handleLinkCommand(
        transcript: String,
        isStrictlyLocal: Boolean,
        preference: ProcessingPreference
    ): AssistantResult<AssistantResponseData> {
        val extractedUrl = URL_PATTERN.find(transcript)?.value ?: transcript
        val normalizedUrl = if (!extractedUrl.startsWith("http://") && !extractedUrl.startsWith("https://")) {
            "https://$extractedUrl"
        } else {
            extractedUrl
        }

        val result = linkUseCase(
            rawUrl = normalizedUrl,
            deepScanEnabled = true,
            sslValidationEnabled = true,
            redirectUnpackingEnabled = true,
            processingPreference = preference
        )

        val spoken = "Link assessment complete. Risk level is ${result.riskAssessment.level} with a score of ${result.riskAssessment.score} out of 100. ${result.riskAssessment.summary}"
        val display = "TARGET: ${result.targetUrl}\nVERDICT: ${result.riskAssessment.level} (${result.riskAssessment.score}/100)\nRECOMMENDATION: ${result.riskAssessment.recommendedAction}\nSUMMARY: ${result.riskAssessment.summary}"

        return AssistantResult.Success(
            AssistantResponseData(
                id = UUID.randomUUID().toString(),
                spokenText = spoken,
                displayText = display,
                intent = AssistantVoiceIntent.LinkAnalysis(normalizedUrl),
                provider = "Link Intelligence Engine",
                isLocalOnly = isStrictlyLocal
            )
        )
    }

    private suspend fun handleMessageCommand(
        transcript: String,
        isStrictlyLocal: Boolean,
        preference: ProcessingPreference
    ): AssistantResult<AssistantResponseData> {
        val result = messageUseCase(
            message = transcript,
            sender = null,
            processingPreference = preference
        )

        val spoken = "Message assessment complete. Risk level is ${result.riskAssessment.level} with a risk score of ${result.riskAssessment.score} out of 100. ${result.riskAssessment.summary}"
        val display = "VERDICT: ${result.riskAssessment.level} (${result.riskAssessment.score}/100)\nRECOMMENDATION: ${result.riskAssessment.recommendedAction}\nFINDINGS: ${result.findings.take(3).joinToString("; ") { it.title }}"

        return AssistantResult.Success(
            AssistantResponseData(
                id = UUID.randomUUID().toString(),
                spokenText = spoken,
                displayText = display,
                intent = AssistantVoiceIntent.MessageAnalysis(transcript),
                provider = "Message Intelligence Engine",
                isLocalOnly = isStrictlyLocal
            )
        )
    }

    private suspend fun handleQrCommand(
        transcript: String,
        isStrictlyLocal: Boolean,
        preference: ProcessingPreference
    ): AssistantResult<AssistantResponseData> {
        val result = qrUseCase(
            payload = transcript,
            processingPreference = preference
        )

        val spoken = "QR Shield assessment complete. Risk level is ${result.riskAssessment.level} with a risk score of ${result.riskAssessment.score} out of 100. ${result.riskAssessment.summary}"
        val display = "TYPE: ${result.parsedPayload.payloadType}\nVERDICT: ${result.riskAssessment.level} (${result.riskAssessment.score}/100)\nRECOMMENDATION: ${result.riskAssessment.recommendedAction}\nSUMMARY: ${result.riskAssessment.summary}"

        return AssistantResult.Success(
            AssistantResponseData(
                id = UUID.randomUUID().toString(),
                spokenText = spoken,
                displayText = display,
                intent = AssistantVoiceIntent.QrAnalysis(transcript),
                provider = "QR Shield Engine",
                isLocalOnly = isStrictlyLocal
            )
        )
    }

    private suspend fun handleOpportunityCommand(
        transcript: String,
        isStrictlyLocal: Boolean,
        preference: ProcessingPreference
    ): AssistantResult<AssistantResponseData> {
        val result = opportunityUseCase(
            content = transcript,
            companyName = null,
            processingPreference = preference
        )

        val spoken = "Opportunity X-Ray audit complete. Risk level is ${result.riskAssessment.level} with a fraud score of ${result.riskAssessment.score} out of 100. ${result.riskAssessment.summary}"
        val display = "VERDICT: ${result.riskAssessment.level} (${result.riskAssessment.score}/100)\nSUMMARY: ${result.riskAssessment.summary}\nCATEGORIES: ${result.riskAssessment.detectedCategories.joinToString(", ")}"

        return AssistantResult.Success(
            AssistantResponseData(
                id = UUID.randomUUID().toString(),
                spokenText = spoken,
                displayText = display,
                intent = AssistantVoiceIntent.OpportunityAudit(transcript),
                provider = "Opportunity X-Ray Engine",
                isLocalOnly = isStrictlyLocal
            )
        )
    }

    private suspend fun handleGeneralAdvisoryCommand(
        transcript: String,
        isStrictlyLocal: Boolean,
        classification: PrivacyClassification,
        preference: ProcessingPreference
    ): AssistantResult<AssistantResponseData> {
        // Redact credentials prior to inference packaging
        val sanitized = sanitizer.sanitizePayload(transcript)

        // Hard privacy classification: if local artifacts detected, force STRICTLY_LOCAL
        val finalPrivacyTier = if (isStrictlyLocal) {
            PrivacyClassification.STRICTLY_LOCAL
        } else {
            classification
        }

        val request = AiRequest(
            taskCategory = AiTaskCategory.ASSISTANT,
            inputContent = sanitized,
            processingPreference = preference,
            privacyClassification = finalPrivacyTier
        )

        val response = orchestrator.process(request)
        val responseText = response.resultContent ?: "Cybersecurity guidance currently unavailable. Please verify connection or try again."

        return AssistantResult.Success(
            AssistantResponseData(
                id = UUID.randomUUID().toString(),
                spokenText = responseText,
                displayText = responseText,
                intent = AssistantVoiceIntent.GeneralCyberInquiry(transcript),
                provider = response.provider.name,
                isLocalOnly = isStrictlyLocal || response.provider != com.cybernexus.ai.domain.ai.model.ProviderType.CLOUD
            )
        )
    }
}
