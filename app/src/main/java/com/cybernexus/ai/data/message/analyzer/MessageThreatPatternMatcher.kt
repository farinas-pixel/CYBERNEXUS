package com.cybernexus.ai.data.message.analyzer

import com.cybernexus.ai.domain.link.model.FindingSeverity
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult
import com.cybernexus.ai.domain.link.model.LinkRiskLevel
import com.cybernexus.ai.domain.message.model.DetectedLanguage
import com.cybernexus.ai.domain.message.model.MessageFinding
import com.cybernexus.ai.domain.message.model.MessageFindingSeverity
import com.cybernexus.ai.domain.message.model.MessageThreatCategory
import java.util.Locale
import java.util.UUID

/**
 * Deterministic pattern recognition engine evaluating 13 threat categories
 * across English, Tamil (Native Script & Tanglish), Spanish, and French.
 */
class MessageThreatPatternMatcher {

    data class MatcherResult(
        val findings: List<MessageFinding>,
        val positiveIndicators: List<String>,
        val detectedCategories: Set<MessageThreatCategory>
    )

    // --- Threat Matchers ---

    fun evaluateThreats(
        message: String,
        sender: String?,
        detectedLanguage: DetectedLanguage,
        extractedUrls: List<String>,
        urlAnalyses: List<LinkAnalysisResult>
    ): MatcherResult {
        val findings = mutableListOf<MessageFinding>()
        val positiveIndicators = mutableListOf<String>()
        val lowerMessage = message.lowercase(Locale.ROOT)
        val lowerSender = sender?.lowercase(Locale.ROOT) ?: ""

        // 1. Positive Security Indicators (False-positive guardrails)
        checkPositiveIndicators(lowerMessage, positiveIndicators)

        // 2. FAKE OTP Requests (Versus legitimate OTP alerts)
        evaluateFakeOtp(lowerMessage, positiveIndicators, findings)

        // 3. UPI & QR Code Fraud (Deceptive receiving prompts)
        evaluateUpiFraud(lowerMessage, findings)

        // 4. Bank & Financial Impersonation
        evaluateBankImpersonation(lowerMessage, lowerSender, findings)

        // 5. Account Suspension & KYC Lures
        evaluateAccountSuspensionAndKyc(lowerMessage, findings)

        // 6. Package Delivery Lures
        evaluateDeliveryScam(lowerMessage, positiveIndicators, findings)

        // 7. Prize, Lottery & Reward Fraud
        evaluatePrizeLottery(lowerMessage, findings)

        // 8. Employment & Work-From-Home Fraud
        evaluateJobFraud(lowerMessage, findings)

        // 9. Payment & Transfer Scams
        evaluatePaymentFraud(lowerMessage, findings)

        // 10. Urgent Demands & Extortion
        evaluateUrgentDemand(lowerMessage, findings)

        // 11. Social Engineering & Psychological Manipulation
        evaluateSocialEngineering(lowerMessage, findings)

        // 12. Suspicious Sender Header
        if (sender != null && sender.isNotBlank()) {
            evaluateSuspiciousSender(sender, lowerSender, lowerMessage, findings)
        }

        // 13. Embedded Phishing Links (Correlated with Link Intelligence)
        evaluatePhishingLinks(extractedUrls, urlAnalyses, findings)

        // 14. Generic SMS Scam / Smishing synthesis
        evaluateSmishingPretext(lowerMessage, findings)

        val distinctFindings = findings.distinctBy { "${it.category.name}:${it.title}" }
        val detectedCategories = distinctFindings.map { it.category }.toSet()
        return MatcherResult(distinctFindings, positiveIndicators, detectedCategories)
    }

    private fun checkPositiveIndicators(lower: String, positiveIndicators: MutableList<String>) {
        if (lower.contains("never share") || lower.contains("do not share") ||
            lower.contains("do not disclose") || lower.contains("do not forward") ||
            lower.contains("yaarum kettaal tharaatheergal") || lower.contains("kadavucholai pagiratheergal") ||
            lower.contains("no comparta") || lower.contains("ne partagez jamais")
        ) {
            positiveIndicators.add("Legitimate anti-fraud advisory warning present ('Do not share OTP / PIN')")
        }

        if ((lower.contains("debited by") || lower.contains("credited with") || lower.contains("a/c") || lower.contains("acct")) &&
            (lower.contains("bal:") || lower.contains("balance:") || lower.contains("avl bal") || lower.contains("avail bal"))
        ) {
            positiveIndicators.add("Standard financial transaction ledger structure identified")
        }

        if (lower.contains("out for delivery") && (lower.contains("track your order") || lower.contains("delivery agent") || lower.contains("share pin with agent upon delivery"))) {
            positiveIndicators.add("Authentic courier dispatch notification format")
        }
    }

    private fun evaluateFakeOtp(
        lower: String,
        positiveIndicators: List<String>,
        findings: MutableList<MessageFinding>
    ) {
        // Explicit attempts to harvest/request the OTP from victim
        // Uses negative lookbehinds so phrases like "never share your otp" are not treated as solicitation
        val otpSolicitationPatterns = listOf(
            Regex("(?<!never\\s)(?<!do not\\s)(?<!don't\\s)(?<!no\\s)(?:send|share|reply|provide|enter|submit|forward)\\s+(?:your|the)?\\s*(?:otp|code|pin|password|verification code)"),
            Regex("(?<!pagiratheergal\\s)(?:otp|code)\\s+(?:kodu|anuppavum|kattayam anuppa)"),
            Regex("உங்கள்\\s+(?:otp|கடவுச்சொல்|எண்).*?(?:அனுப்பவும்)"),
            Regex("(?<!no\\s)(?:envíe|comparta|ingrese|proporcione)\\s+(?:su|el)?\\s*(?:código|otp|contraseña|clave)"),
            Regex("(?<!ne\\s)(?:envoyez|partagez|transmettez|fournissez)\\s+(?:votre|le)?\\s*(?:code|otp|mot de passe)")
        )

        val match = otpSolicitationPatterns.firstOrNull { it.containsMatchIn(lower) }
        if (match != null) {
            findings.add(
                MessageFinding(
                    id = UUID.randomUUID().toString(),
                    category = MessageThreatCategory.FAKE_OTP,
                    severity = MessageFindingSeverity.CRITICAL,
                    title = "Deceptive One-Time Password (OTP) Solicitation",
                    explanation = "The message instructs the recipient to share, forward, or submit an OTP or verification code. Authentic institutions NEVER solicit your OTP.",
                    evidence = match.find(lower)?.value ?: "OTP solicitation pattern",
                    riskContribution = 45
                )
            )
        }
    }

    private fun evaluateUpiFraud(lower: String, findings: MutableList<MessageFinding>) {
        val upiPinReceiveLures = listOf(
            Regex("(?:enter|type|input)\\s+(?:upi\\s*pin|pin)\\s+to\\s+(?:receive|claim|accept|credit|get)"),
            Regex("(?:receive|credit|collect)\\s+(?:money|cash|cashback|refund)\\s+(?:by entering|with)\\s+upi\\s*pin"),
            Regex("(?:scan|scan\\s+this)\\s+qr\\s+(?:code)?\\s+to\\s+(?:receive|get|claim)\\s+(?:money|cash|payment|₹|rs)"),
            Regex("pin\\s+(?:enter\\s+pannunga|pottal)\\s+(?:money|panam|credit|varum)"),
            Regex("பணம்\\s+பெற\\s+(?:upi\\s*pin|பின்)\\s+உள்ளிடவும்")
        )

        val match = upiPinReceiveLures.firstOrNull { it.containsMatchIn(lower) }
        if (match != null) {
            findings.add(
                MessageFinding(
                    id = UUID.randomUUID().toString(),
                    category = MessageThreatCategory.UPI_FRAUD,
                    severity = MessageFindingSeverity.CRITICAL,
                    title = "UPI PIN Reverse Extraction Scam",
                    explanation = "CRITICAL FRAUD: The message claims entering a UPI PIN or scanning a QR code will deposit money into your account. A UPI PIN is EXCLUSIVELY used to debit funds from your account.",
                    evidence = match.find(lower)?.value ?: "UPI PIN receive lure",
                    riskContribution = 50
                )
            )
        }
    }

    private fun evaluateBankImpersonation(
        lower: String,
        lowerSender: String,
        findings: MutableList<MessageFinding>
    ) {
        val bankNames = listOf(
            "sbi", "hdfc", "icici", "axis bank", "pnb", "canara bank", "kotak",
            "chase", "wells fargo", "bank of america", "citi", "capital one",
            "santander", "bbva", "caixabank", "bnp paribas", "société générale",
            "credit agricole", "hsbc", "barclays", "lloyds"
        )

        val matchedBank = bankNames.firstOrNull { lower.contains(it) || lowerSender.contains(it) }
        val impersonationContexts = listOf(
            "unauthorized access", "suspicious transaction", "security update required",
            "verify account", "card blocked", "temporary restriction", "unusual activity",
            "account is blocked", "account blocked", "blocked", "suspended", "suspension",
            "incomplete kyc", "kyc", "update your pan", "alert",
            "actividad sospechosa", "transacción no autorizada", "tarjeta bloqueada",
            "cuenta suspendida", "cuenta bloqueada", "actualice su kyc", "seguridad",
            "activité inhabituelle", "transaction non autorisée", "carte bloquée",
            "compte suspendu", "a été suspendu", "suspendu", "mise à jour",
            "kanaku mudakkappattathu", "thavariya parimatram", "pathukappu karanamaga",
            "முடக்கப்படும்", "புதுப்பிக்கவும்"
        )

        val contextMatch = impersonationContexts.firstOrNull { lower.contains(it) }
        if (matchedBank != null && contextMatch != null) {
            findings.add(
                MessageFinding(
                    id = UUID.randomUUID().toString(),
                    category = MessageThreatCategory.BANK_IMPERSONATION,
                    severity = MessageFindingSeverity.HIGH,
                    title = "Financial Institution Impersonation: ${matchedBank.uppercase(Locale.ROOT)}",
                    explanation = "The communication claims to represent $matchedBank with an urgent security alert or account notice designed to induce panic.",
                    evidence = "Entity: $matchedBank; Context: $contextMatch",
                    riskContribution = 35
                )
            )
        }
    }

    private fun evaluateAccountSuspensionAndKyc(lower: String, findings: MutableList<MessageFinding>) {
        val suspensionMarkers = listOf(
            "account will be suspended", "account blocked", "account deactivated", "account is blocked",
            "update your pan", "kyc verification pending", "complete your kyc", "incomplete kyc",
            "pan card not linked", "aadhaar verification failed", "within 24 hours to avoid suspension",
            "cuenta suspendida", "actualice su kyc", "verificación de identidad pendiente", "cuenta bloqueada",
            "compte suspendu", "a été suspendu", "mise à jour kyc", "votre compte sera bloqué",
            "kanaku niruthappadum", "pan card inaikkavum", "kyc pudhupikkavum",
            "வங்கி கணக்கு முடக்கப்படும்", "கணக்கு முடக்கப்படும்", "kyc புதுப்பிக்கவும்", "புதுப்பிக்கவும்"
        )

        val matched = suspensionMarkers.firstOrNull { lower.contains(it) }
        if (matched != null) {
            findings.add(
                MessageFinding(
                    id = UUID.randomUUID().toString(),
                    category = MessageThreatCategory.ACCOUNT_SUSPENSION_KYC,
                    severity = MessageFindingSeverity.HIGH,
                    title = "Fabricated Account Suspension / Mandatory KYC Bait",
                    explanation = "Threatens immediate suspension or closure of banking or service accounts unless urgent verification or document upload is performed.",
                    evidence = matched,
                    riskContribution = 35
                )
            )
        }
    }

    private fun evaluateDeliveryScam(
        lower: String,
        positiveIndicators: List<String>,
        findings: MutableList<MessageFinding>
    ) {
        val isAuthenticDelivery = positiveIndicators.any { it.contains("Authentic courier dispatch", ignoreCase = true) }

        val deliveryScamMarkers = listOf(
            "package could not be delivered", "delivery address missing", "delivery address incomplete",
            "pay redelivery fee", "reschedule delivery at link", "customs fee pending",
            "held at distribution center", "parcel held until payment",
            "paquete no pudo ser entregado", "dirección incompleta pague", "tasa de entrega pendiente",
            "colis ne peut être livré", "adresse incomplète", "frais de douane en attente",
            "parcel varavillai", "vilasam thavaru", "kattanam seluthavum parcel perave",
            "பார்சல்\\s+விநியோகம்\\s+தவறியது"
        )

        val matched = deliveryScamMarkers.firstOrNull { lower.contains(it) }
        if (matched != null && !isAuthenticDelivery) {
            findings.add(
                MessageFinding(
                    id = UUID.randomUUID().toString(),
                    category = MessageThreatCategory.DELIVERY_SCAM,
                    severity = MessageFindingSeverity.HIGH,
                    title = "Package Delivery / Customs Impersonation Lure",
                    explanation = "False notification claiming a parcel is held due to incomplete address details or outstanding redelivery fees, coercing victims into phishing portals.",
                    evidence = matched,
                    riskContribution = 30
                )
            )
        }
    }

    private fun evaluatePrizeLottery(lower: String, findings: MutableList<MessageFinding>) {
        val prizeMarkers = listOf(
            "congratulations you won", "lottery winner", "lucky draw winner",
            "selected for a cash prize", "claim your prize of", "claim your iphone",
            "won rs", "won inr", "won $", "claim reward of",
            "ha ganado la lotería", "premio en efectivo", "reclamar su premio",
            "vous avez gagné", "gagnant de la loterie", "réclamez votre prix",
            "neengal parisu vetri", "vetri petreergal", "parisu panam peravum",
            "வாழ்த்துக்கள்\\s+நீங்கள்\\s+பரிசு\\s+வென்றுள்ளீர்கள்"
        )

        val matched = prizeMarkers.firstOrNull { lower.contains(it) }
        if (matched != null) {
            findings.add(
                MessageFinding(
                    id = UUID.randomUUID().toString(),
                    category = MessageThreatCategory.PRIZE_LOTTERY,
                    severity = MessageFindingSeverity.HIGH,
                    title = "Prize / Lottery / Sweepstakes Advance-Fee Fraud",
                    explanation = "Unsolicited notification claiming a massive cash award or luxury gadget, used to solicit upfront processing charges or personal information.",
                    evidence = matched,
                    riskContribution = 35
                )
            )
        }
    }

    private fun evaluateJobFraud(lower: String, findings: MutableList<MessageFinding>) {
        val jobMarkers = listOf(
            "earn money from home", "part time job", "work from home daily income",
            "like youtube videos to earn", "daily payment of rs", "daily payout of $",
            "earn 1000 to 5000 daily", "simple online tasks earn", "telegram job offer",
            "trabajo desde casa", "gane dinero diario", "tareas sencillas en línea",
            "emploi à domicile", "gagnez de l'argent facilement", "travail à temps partiel",
            "veetilirunthu panam sambathikkavum", "part time velai", "dhinamum panam",
            "வீட்டிலிருந்தே\\s+பணம்\\s+சம்பாதிக்கவும்", "பகுதி\\s+நேர\\s+வேலை"
        )

        val matched = jobMarkers.firstOrNull { lower.contains(it) }
        if (matched != null) {
            findings.add(
                MessageFinding(
                    id = UUID.randomUUID().toString(),
                    category = MessageThreatCategory.JOB_FRAUD,
                    severity = MessageFindingSeverity.HIGH,
                    title = "Employment / Work-From-Home Task Scam",
                    explanation = "Promises unrealistic daily compensation for trivial remote tasks (e.g. video likes, reviews) leading to deposit extortion.",
                    evidence = matched,
                    riskContribution = 30
                )
            )
        }
    }

    private fun evaluatePaymentFraud(lower: String, findings: MutableList<MessageFinding>) {
        val paymentMarkers = listOf(
            "send money via wire", "gift card payment required", "pay via crypto",
            "bitcoin deposit required", "advance fee required", "accidental overpayment",
            "refund processing fee", "pago por tarjeta de regalo", "depósito en criptomoneda",
            "paiement par carte cadeau", "frais de remboursement à l'avance",
            "panam anuppavum", "gift card vangavum", "முன்பணம்\\s+செலுத்தவும்"
        )

        val matched = paymentMarkers.firstOrNull { lower.contains(it) }
        if (matched != null) {
            findings.add(
                MessageFinding(
                    id = UUID.randomUUID().toString(),
                    category = MessageThreatCategory.PAYMENT_FRAUD,
                    severity = MessageFindingSeverity.HIGH,
                    title = "Untraceable Payment / Advance Fee Demands",
                    explanation = "Solicits payments via irreversible or untraceable instruments such as cryptocurrency, wire transfers, or gift cards.",
                    evidence = matched,
                    riskContribution = 30
                )
            )
        }
    }

    private fun evaluateUrgentDemand(lower: String, findings: MutableList<MessageFinding>) {
        val urgentMarkers = listOf(
            "act immediately", "within 2 hours", "within 24 hours", "final warning",
            "police warrant issued", "legal action initiated", "court summons",
            "arrest warrant", "law enforcement will arrive", "immediate legal proceedings",
            "acción legal inmediata", "orden de arresto", "última advertencia",
            "poursuites judiciaires immédiates", "mandat d'arrêt", "dernier avertissement",
            "udane seiyavum illaiyel", "police complaint", "satta nadavadikkai",
            "உடனடி\\s+நடவடிக்கை", "கைது\\s+செய்யப்படுவீர்கள்"
        )

        val matched = urgentMarkers.firstOrNull { lower.contains(it) }
        if (matched != null) {
            findings.add(
                MessageFinding(
                    id = UUID.randomUUID().toString(),
                    category = MessageThreatCategory.URGENT_DEMAND,
                    severity = MessageFindingSeverity.MEDIUM,
                    title = "Coercive Urgency & False Legal Intimidation",
                    explanation = "Uses extreme artificial deadlines or threats of arrest and litigation to induce panic and inhibit rational verification.",
                    evidence = matched,
                    riskContribution = 25
                )
            )
        }
    }

    private fun evaluateSocialEngineering(lower: String, findings: MutableList<MessageFinding>) {
        val socialEngMarkers = listOf(
            "your device is infected", "trojan detected on phone", "unauthorized webcam access",
            "i know your password", "secret recording of you", "guaranteed 100% returns",
            "secret profit formula", "discreet opportunity", "do not tell anyone",
            "su dispositivo está infectado", "conozco su contraseña", "grabación secreta",
            "votre appareil est infecté", "je connais votre mot de passe", "enregistrement secret",
            "ungalin ragasiyam theriyum", "thodarbu kollavum yaaridavum sollaveண்டாம்"
        )

        val matched = socialEngMarkers.firstOrNull { lower.contains(it) }
        if (matched != null) {
            findings.add(
                MessageFinding(
                    id = UUID.randomUUID().toString(),
                    category = MessageThreatCategory.SOCIAL_ENGINEERING,
                    severity = MessageFindingSeverity.HIGH,
                    title = "Psychological Extortion / Exploitative Social Engineering",
                    explanation = "Deploys emotional blackmail, blackmail threats, or claims of compromised devices to extort compliance.",
                    evidence = matched,
                    riskContribution = 35
                )
            )
        }
    }

    private fun evaluateSuspiciousSender(
        rawSender: String,
        lowerSender: String,
        lowerMessage: String,
        findings: MutableList<MessageFinding>
    ) {
        val trimmed = rawSender.trim()

        // International code pretending to be domestic bank
        val foreignBankLure = (lowerSender.startsWith("+92") || lowerSender.startsWith("+234") ||
            lowerSender.startsWith("+7") || lowerSender.startsWith("+880")) &&
            (lowerMessage.contains("sbi") || lowerMessage.contains("hdfc") || lowerMessage.contains("icici") ||
                lowerMessage.contains("chase") || lowerMessage.contains("bofa") || lowerMessage.contains("wells fargo"))

        if (foreignBankLure) {
            findings.add(
                MessageFinding(
                    id = UUID.randomUUID().toString(),
                    category = MessageThreatCategory.SUSPICIOUS_SENDER,
                    severity = MessageFindingSeverity.CRITICAL,
                    title = "International Origin Pretext Spoofing",
                    explanation = "Message purports to be from a domestic banking entity but originates from a foreign country code ($trimmed).",
                    evidence = "Sender: $trimmed",
                    riskContribution = 40
                )
            )
            return
        }

        // Generic suspicious format
        val isAlphanumericSpoof = trimmed.matches(Regex("^[a-zA-Z]{3,8}[0-9]{3,8}$")) && !trimmed.contains("-")
        if (isAlphanumericSpoof) {
            findings.add(
                MessageFinding(
                    id = UUID.randomUUID().toString(),
                    category = MessageThreatCategory.SUSPICIOUS_SENDER,
                    severity = MessageFindingSeverity.LOW,
                    title = "Unverified Alphanumeric Header Identifier",
                    explanation = "Sender identifier uses an atypical alphanumeric sequence without standard carrier-registered routing delimiters.",
                    evidence = "Sender: $trimmed",
                    riskContribution = 10
                )
            )
        }
    }

    private fun evaluatePhishingLinks(
        extractedUrls: List<String>,
        urlAnalyses: List<LinkAnalysisResult>,
        findings: MutableList<MessageFinding>
    ) {
        if (extractedUrls.isEmpty()) return

        for (analysis in urlAnalyses) {
            val score = analysis.riskAssessment.score
            val target = analysis.normalizedUrl.fullUrl
            val severity = when (analysis.riskAssessment.level) {
                LinkRiskLevel.CRITICAL -> MessageFindingSeverity.CRITICAL
                LinkRiskLevel.HIGH -> MessageFindingSeverity.HIGH
                LinkRiskLevel.MEDIUM -> MessageFindingSeverity.MEDIUM
                LinkRiskLevel.GUARDED -> MessageFindingSeverity.LOW
                LinkRiskLevel.LOW -> MessageFindingSeverity.INFO
            }

            if (score >= 40) {
                findings.add(
                    MessageFinding(
                        id = UUID.randomUUID().toString(),
                        category = MessageThreatCategory.PHISHING_LINK,
                        severity = severity,
                        title = "Embedded Malicious Link Detected (${analysis.riskAssessment.level.displayName})",
                        explanation = "URL '$target' analyzed via Link Intelligence scored $score/100 risk. Primary vector: ${analysis.riskAssessment.summary}",
                        evidence = target,
                        riskContribution = (score * 0.5f).toInt()
                    )
                )
            }
        }

        // Check for URL shorteners in SMS even if not deeply analyzed yet
        val shorteners = listOf("bit.ly", "tinyurl.com", "t.co", "cutt.ly", "is.gd", "rb.gy")
        for (url in extractedUrls) {
            if (shorteners.any { url.contains(it, ignoreCase = true) }) {
                findings.add(
                    MessageFinding(
                        id = UUID.randomUUID().toString(),
                        category = MessageThreatCategory.PHISHING_LINK,
                        severity = MessageFindingSeverity.MEDIUM,
                        title = "Obfuscated URL Shortener in Message",
                        explanation = "Shortened links conceal the ultimate landing destination, a common evasion tactic in smishing attacks.",
                        evidence = url,
                        riskContribution = 20
                    )
                )
            }
        }
    }

    private fun evaluateSmishingPretext(lower: String, findings: MutableList<MessageFinding>) {
        val clickPatterns = listOf(
            "click here to resolve", "tap this link to confirm", "haga clic en el enlace",
            "cliquez sur le lien", "linkai click seiyavum", "இந்த\\s+இணைப்பை\\s+கிளிக்\\s+செய்யவும்"
        )
        val matchedClick = clickPatterns.firstOrNull { lower.contains(it) }

        // If message has general coercive click lure and other suspicious findings
        if (matchedClick != null && findings.any { it.severity >= MessageFindingSeverity.MEDIUM }) {
            findings.add(
                MessageFinding(
                    id = UUID.randomUUID().toString(),
                    category = MessageThreatCategory.SMS_SCAM,
                    severity = MessageFindingSeverity.HIGH,
                    title = "Coercive Action Redirection Smishing Trap",
                    explanation = "Directs the recipient to click external links under high pressure, a hallmark signature of smishing infrastructure.",
                    evidence = matchedClick,
                    riskContribution = 20
                )
            )
        }
    }
}
