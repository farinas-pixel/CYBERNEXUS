package com.cybernexus.ai.data.opportunity.analyzer

import com.cybernexus.ai.domain.link.model.LinkAnalysisResult
import com.cybernexus.ai.domain.link.model.LinkRiskLevel
import com.cybernexus.ai.domain.opportunity.model.ExtractedOpportunityData
import com.cybernexus.ai.domain.opportunity.model.OpportunityFinding
import com.cybernexus.ai.domain.opportunity.model.OpportunityFindingSeverity
import com.cybernexus.ai.domain.opportunity.model.OpportunityFraudCategory
import com.cybernexus.ai.domain.opportunity.model.OpportunityPaymentType
import com.cybernexus.ai.domain.qr.model.QrAnalysisResult
import com.cybernexus.ai.domain.qr.model.QrRiskLevel
import java.util.Locale
import java.util.UUID
import java.util.regex.Pattern

/**
 * Deterministic pattern recognition and heuristic classification engine for
 * detecting employment fraud, Ponzi schemes, MLM pyramids, and recruiter impersonation.
 */
class OpportunityFraudPatternMatcher {

    data class MatcherResult(
        val findings: List<OpportunityFinding>,
        val positiveIndicators: List<String>,
        val detectedCategories: Set<OpportunityFraudCategory>
    )

    companion object {
        // High-profile enterprise organizations commonly targeted for impersonation
        private val MAJOR_ENTERPRISES = setOf(
            "google", "microsoft", "apple", "amazon", "meta", "facebook", "netflix",
            "ibm", "tesla", "adobe", "salesforce", "oracle", "intel", "cisco",
            "stripe", "spotify", "paypal", "uber", "airbnb", "twitter", "x corp",
            "linkedin", "nvidia", "goldman sachs", "jpmorgan", "deloitte", "accenture"
        )

        // Free or temporary/disposable webmail provider domains
        private val FREE_WEBMAIL_DOMAINS = setOf(
            "gmail.com", "yahoo.com", "hotmail.com", "outlook.com", "aol.com",
            "proton.me", "protonmail.com", "icloud.com", "zoho.com", "mail.com",
            "yandex.com", "gmx.com", "live.com", "msn.com"
        )

        private val DISPOSABLE_EMAIL_DOMAINS = setOf(
            "tempmail.com", "yopmail.com", "10minutemail.com", "guerrillamail.com",
            "trashmail.com", "mailinator.com", "sharklasers.com", "dispostable.com"
        )

        private val MAJOR_ENTERPRISE_DOMAINS = mapOf(
            "google" to setOf("google.com", "alphabet.com"),
            "microsoft" to setOf("microsoft.com", "linkedin.com", "github.com"),
            "apple" to setOf("apple.com"),
            "amazon" to setOf("amazon.com", "amazon.jobs", "aws.amazon.com"),
            "meta" to setOf("meta.com", "facebook.com", "instagram.com"),
            "facebook" to setOf("meta.com", "facebook.com"),
            "netflix" to setOf("netflix.com"),
            "ibm" to setOf("ibm.com"),
            "tesla" to setOf("tesla.com"),
            "oracle" to setOf("oracle.com"),
            "salesforce" to setOf("salesforce.com"),
            "stripe" to setOf("stripe.com"),
            "spotify" to setOf("spotify.com"),
            "paypal" to setOf("paypal.com"),
            "uber" to setOf("uber.com"),
            "airbnb" to setOf("airbnb.com"),
            "nvidia" to setOf("nvidia.com"),
            "adobe" to setOf("adobe.com"),
            "cisco" to setOf("cisco.com"),
            "intel" to setOf("intel.com")
        )

        fun cleanCompanyToken(name: String): String {
            return name.lowercase(Locale.ROOT)
                .replace(Regex("(?i)\\b(inc|incorporated|llc|ltd|limited|corp|corporation|group|technologies|solutions|enterprises|co|company)\\b"), "")
                .replace(Regex("[^a-z0-9]"), "")
                .trim()
        }

        fun isCorporateDomainCorroborated(companyName: String, domain: String): Boolean {
            val lowerCompany = companyName.lowercase(Locale.ROOT).trim()
            val lowerDomain = domain.lowercase(Locale.ROOT).trim()

            // Check if matches major enterprise official domain
            val matchedMajor = MAJOR_ENTERPRISES.firstOrNull { lowerCompany.contains(it) }
            if (matchedMajor != null) {
                val officialDomains = MAJOR_ENTERPRISE_DOMAINS[matchedMajor]
                if (officialDomains != null) {
                    return officialDomains.any { lowerDomain == it || lowerDomain.endsWith(".$it") }
                }
            }

            // General entity matching: clean company name and extract domain root
            val cleanedCompany = cleanCompanyToken(companyName)
            if (cleanedCompany.length >= 3) {
                val domainParts = lowerDomain.split('.')
                val domainSld = if (domainParts.size >= 2) domainParts[domainParts.size - 2] else lowerDomain
                if (lowerDomain.contains(cleanedCompany) || (domainSld.length >= 3 && cleanedCompany.contains(domainSld))) {
                    return true
                }
            }
            return false
        }
    }

    /**
     * Evaluates opportunity text, extracted metadata, and recursive link & QR intelligence
     * across 6 distinct deceptive vectors.
     */
    fun evaluate(
        content: String,
        explicitCompany: String?,
        extractedData: ExtractedOpportunityData,
        urlAnalyses: List<LinkAnalysisResult>,
        qrAnalyses: List<QrAnalysisResult> = emptyList()
    ): MatcherResult {
        val findings = mutableListOf<OpportunityFinding>()
        val positiveIndicators = mutableListOf<String>()
        val lowerContent = content.lowercase(Locale.ROOT)
        val lowerExplicitCompany = explicitCompany?.lowercase(Locale.ROOT)?.trim()

        // 1. Evaluate False-Positive Guardrails (Legitimate corporate and investment indicators)
        evaluatePositiveGuardrails(lowerContent, extractedData, positiveIndicators)

        // 2. Vector A: Ponzi and High-Yield Investment Fraud
        evaluatePonziAndInvestment(lowerContent, extractedData, findings)

        // 3. Vector B: Advance-Fee Employment Fraud & Equipment Check Scams
        evaluateAdvanceFeeAndEquipment(lowerContent, extractedData, findings)

        // 4. Vector C: MLM and Pyramid Scheme Structures
        evaluateMlmAndPyramid(lowerContent, extractedData, findings)

        // 5. Vector D: Recruiter and Corporate Identity Risks
        evaluateIdentityAndRecruiter(lowerContent, lowerExplicitCompany, extractedData, findings)

        // 6. Vector E: Suspicious Off-Platform Redirection
        evaluateOffPlatformRedirection(lowerContent, extractedData, findings)

        // 7. Vector F: Task and Review Manipulation Scams
        evaluateTaskAndReviewManipulation(lowerContent, extractedData, findings)

        // 8. Integrate Malicious Link Intelligence Results
        evaluateLinkFindings(urlAnalyses, findings)

        // 9. Integrate Malicious QR & Payment Payload Intelligence
        evaluateQrFindings(qrAnalyses, findings)

        // Deduplicate findings by title and category
        val distinctFindings = findings.distinctBy { "${it.category.name}:${it.title}" }
        val detectedCategories = distinctFindings.map { it.category }.toSet()

        return MatcherResult(
            findings = distinctFindings,
            positiveIndicators = positiveIndicators.distinct(),
            detectedCategories = detectedCategories
        )
    }

    // --- 1. Positive False-Positive Guardrails ---

    private fun evaluatePositiveGuardrails(
        lowerContent: String,
        extracted: ExtractedOpportunityData,
        positives: MutableList<String>
    ) {
        // Corporate benefit & structured process guardrails
        val corporateProcessKeywords = listOf(
            "technical interview", "panel interview", "coding interview",
            "behavioral interview", "background check through", "written offer letter"
        )
        if (corporateProcessKeywords.any { lowerContent.contains(it) }) {
            positives.add("Standard multi-stage professional interview process outlined")
        }

        val benefitKeywords = listOf(
            "health insurance", "401(k)", "401k match", "dental and vision",
            "paid time off", "pension plan", "life insurance"
        )
        if (benefitKeywords.any { lowerContent.contains(it) }) {
            positives.add("Standard corporate employee benefits package described")
        }

        val explicitNoFee = listOf(
            "no fees required", "we will never ask for payment", "zero cost for equipment",
            "no registration fee", "no application fee"
        )
        if (explicitNoFee.any { lowerContent.contains(it) }) {
            positives.add("Explicit corporate declaration prohibiting upfront candidate fees")
        }

        // Investment regulatory and risk disclosure guardrails
        val investmentDisclaimers = listOf(
            "past performance is no guarantee of future results",
            "investments carry market risk",
            "capital is at risk",
            "sec registered", "finra", "fca regulated", "prospectus available",
            "not fdic insured"
        )
        if (investmentDisclaimers.any { lowerContent.contains(it) }) {
            positives.add("Standard regulatory compliance and investment risk disclosure included")
        }

        // Official matching corporate domain
        if (extracted.companyNames.isNotEmpty() && extracted.recruiterDomains.isNotEmpty()) {
            val company = extracted.companyNames.first()
            if (extracted.recruiterDomains.any { isCorporateDomainCorroborated(company, it) }) {
                positives.add("Recruiter email domain directly corroborates claimed organization identity")
            }
        }
    }

    // --- 2. Vector A: Ponzi and Investment Fraud ---

    private fun evaluatePonziAndInvestment(
        lower: String,
        extracted: ExtractedOpportunityData,
        findings: MutableList<OpportunityFinding>
    ) {
        val guaranteedYieldTokens = listOf(
            "100% guaranteed", "guaranteed profit", "guaranteed return", "guaranteed roi", "guaranteed yield",
            "risk-free investment", "risk free return", "zero risk", "no risk investment", "risk-free profit",
            "double your money", "double your capital", "double your fund", "triple your money", "triple your capital",
            "500% profit", "1000% apy", "secret trading formula", "arbitrage algorithm guarantees",
            "trading bot guarantees", "passive daily returns guaranteed", "earn 10% daily", "earn 20% daily", "earn 50% daily"
        )
        val matchedYield = guaranteedYieldTokens.firstOrNull { lower.contains(it) }

        // Dynamic unrealistic percentage check from extracted compensation claims or lower content
        val dynamicDailyYieldPattern = Pattern.compile("\\b(\\d+(?:\\.\\d+)?)%\\s*(?:daily|per\\s+day|day|weekly|per\\s+week|week|monthly)\\s*(?:return|profit|roi|yield|guaranteed)?\\b", Pattern.CASE_INSENSITIVE)
        val dynamicMatcher = dynamicDailyYieldPattern.matcher(lower)
        var dynamicUnrealisticYield: String? = null
        while (dynamicMatcher.find()) {
            val pct = dynamicMatcher.group(1)?.toDoubleOrNull() ?: 0.0
            val fullMatch = dynamicMatcher.group().trim()
            if (fullMatch.contains("day") || fullMatch.contains("daily")) {
                if (pct >= 1.0) dynamicUnrealisticYield = fullMatch
            } else if (fullMatch.contains("week")) {
                if (pct >= 5.0) dynamicUnrealisticYield = fullMatch
            } else if (fullMatch.contains("month")) {
                if (pct >= 20.0) dynamicUnrealisticYield = fullMatch
            }
        }

        // Also inspect extracted compensation claims directly
        val claimedUnrealistic = extracted.compensationClaims.firstOrNull { claim ->
            val cl = claim.lowercase(Locale.ROOT)
            cl.contains("daily") || cl.contains("weekly") || cl.contains("double your") || cl.contains("triple your") || cl.contains("guaranteed")
        }

        val ponziEvidence = matchedYield ?: dynamicUnrealisticYield ?: claimedUnrealistic
        if (ponziEvidence != null) {
            findings.add(
                OpportunityFinding(
                    id = UUID.randomUUID().toString(),
                    category = OpportunityFraudCategory.PONZI_INVESTMENT_FRAUD,
                    severity = OpportunityFindingSeverity.CRITICAL,
                    title = "Impossible Guaranteed Yield Signature",
                    explanation = "The opportunity guarantees financial returns or promises risk-free profits. In legitimate finance, risk and return are inseparable; guaranteed high yields are hallmark signatures of Ponzi schemes.",
                    evidence = "Detected claim: \"$ponziEvidence\"",
                    riskContribution = 50
                )
            )
        }

        val referralInvestment = listOf(
            "earn on every investor you bring", "referral commission on deposits",
            "deposit bonus for recruiting", "multi-tier investment referral",
            "invite friends to increase daily yield"
        )
        val matchedRef = referralInvestment.firstOrNull { lower.contains(it) }
        if (matchedRef != null) {
            findings.add(
                OpportunityFinding(
                    id = UUID.randomUUID().toString(),
                    category = OpportunityFraudCategory.PONZI_INVESTMENT_FRAUD,
                    severity = OpportunityFindingSeverity.HIGH,
                    title = "Deposit-Dependent Referral Yield Scheme",
                    explanation = "Returns are funded or amplified by recruiting new investor deposits, a fundamental indicator of Ponzi capital recycling.",
                    evidence = "Detected referral investment term: \"$matchedRef\"",
                    riskContribution = 35
                )
            )
        }
    }

    // --- 3. Vector B: Advance-Fee Employment Fraud & Fake Checks ---

    private fun evaluateAdvanceFeeAndEquipment(
        lower: String,
        extracted: ExtractedOpportunityData,
        findings: MutableList<OpportunityFinding>
    ) {
        // Upfront fees demanded from applicant
        val upfrontFeeTokens = listOf(
            "registration fee", "onboarding fee", "onboarding charge",
            "training fee", "training kit fee", "starter kit fee", "starter kit payment",
            "pay for background check", "laptop deposit fee", "laptop deposit",
            "equipment deposit", "hardware security deposit", "refundable equipment fee",
            "application fee", "pay registration", "pay application"
        )
        val matchedUpfront = upfrontFeeTokens.firstOrNull { lower.contains(it) }
            ?: extracted.feeDemands.firstOrNull()
        if (matchedUpfront != null) {
            findings.add(
                OpportunityFinding(
                    id = UUID.randomUUID().toString(),
                    category = OpportunityFraudCategory.ADVANCE_FEE_EMPLOYMENT,
                    severity = OpportunityFindingSeverity.CRITICAL,
                    title = "Upfront Employment Fee Demanded",
                    explanation = "Legitimate employers never require applicants to pay registration fees, onboarding charges, or equipment deposits. Demanding upfront payments is standard advance-fee recruitment fraud.",
                    evidence = "Detected fee requirement: \"$matchedUpfront\"",
                    riskContribution = 50
                )
            )
        }

        // Fake Check Overpayment / Approved-Vendor Scam
        val fakeCheckTokens = listOf(
            "check to purchase equipment", "cheque to purchase equipment",
            "send you a check for home office", "mail you a cashier's check",
            "deposit the check and wire", "approved vendor equipment",
            "designated supplier check", "reimbursement check for equipment"
        )
        val matchedCheck = fakeCheckTokens.firstOrNull { lower.contains(it) }
        if (matchedCheck != null) {
            findings.add(
                OpportunityFinding(
                    id = UUID.randomUUID().toString(),
                    category = OpportunityFraudCategory.ADVANCE_FEE_EMPLOYMENT,
                    severity = OpportunityFindingSeverity.CRITICAL,
                    title = "Fake Check & Vendor Equipment Reversal Scam",
                    explanation = "Scammers send counterfeit cashier's checks to victims, instructing them to purchase equipment from an 'approved vendor' or wire back overpaid funds. The bank later bounces the fraudulent check, leaving the candidate liable for all transferred funds.",
                    evidence = "Detected fake check pretext: \"$matchedCheck\"",
                    riskContribution = 50
                )
            )
        }

        // Crypto, Gift Card, or UPI Payment Requirement for Employment
        val hasCryptoPayment = extracted.paymentDetails.any { it.type == OpportunityPaymentType.CRYPTO }
        val hasGiftCard = extracted.paymentDetails.any { it.type == OpportunityPaymentType.GIFT_CARD }
        val hasUpiPayment = extracted.paymentDetails.any { it.type == OpportunityPaymentType.UPI }

        if (hasGiftCard) {
            findings.add(
                OpportunityFinding(
                    id = UUID.randomUUID().toString(),
                    category = OpportunityFraudCategory.ADVANCE_FEE_EMPLOYMENT,
                    severity = OpportunityFindingSeverity.CRITICAL,
                    title = "Gift Card Payment Requirement",
                    explanation = "Requesting gift cards (e.g. Apple, Steam, Google Play) for job applications, verification, or office supplies is an irreversible, untraceable fraudulent payment demand.",
                    evidence = "Gift card instruction identified in pitch",
                    riskContribution = 45
                )
            )
        }
        if (hasCryptoPayment && (lower.contains("fee") || lower.contains("deposit") || lower.contains("training") || lower.contains("job") || lower.contains("payment"))) {
            findings.add(
                OpportunityFinding(
                    id = UUID.randomUUID().toString(),
                    category = OpportunityFraudCategory.ADVANCE_FEE_EMPLOYMENT,
                    severity = OpportunityFindingSeverity.HIGH,
                    title = "Cryptocurrency Deposit Mandate for Employment",
                    explanation = "Demanding cryptocurrency transfers to secure a job or complete training eliminates legal payment chargebacks and shields fraudulent recruiters.",
                    evidence = "Cryptocurrency wallet specified for candidate transaction",
                    riskContribution = 40
                )
            )
        }
        if (hasUpiPayment && (lower.contains("fee") || lower.contains("registration") || lower.contains("deposit") || lower.contains("equipment") || lower.contains("onboarding"))) {
            findings.add(
                OpportunityFinding(
                    id = UUID.randomUUID().toString(),
                    category = OpportunityFraudCategory.ADVANCE_FEE_EMPLOYMENT,
                    severity = OpportunityFindingSeverity.HIGH,
                    title = "UPI Payment Demanded for Employment",
                    explanation = "Demanding peer-to-peer UPI transfers for candidate registration or equipment processing is an untraceable advance-fee recruitment pattern.",
                    evidence = "UPI VPA specified for job processing",
                    riskContribution = 35
                )
            )
        }
    }

    // --- 4. Vector C: MLM and Pyramid Scheme Structures ---

    private fun evaluateMlmAndPyramid(
        lower: String,
        extracted: ExtractedOpportunityData,
        findings: MutableList<OpportunityFinding>
    ) {
        val pyramidTokens = listOf(
            "recruit 3 people", "recruit 5 people", "recruit 3 friends", "recruit 5 friends",
            "downline bonus", "downline commission", "upline commission", "upline sponsor",
            "binary matrix", "binary plan", "matrix compensation", "passive income matrix",
            "multi-level recruitment", "primary income comes from recruiting",
            "earn from your team's recruits", "pyramid scheme"
        )
        val matchedPyramid = pyramidTokens.firstOrNull { lower.contains(it) }
            ?: extracted.referralTerms.firstOrNull { !it.contains("employee referral bonus", ignoreCase = true) }

        val recruitNumberPattern = Pattern.compile("\\brecruit\\s+\\d+\\s+(?:people|friends|members|downlines?|participants?)\\b", Pattern.CASE_INSENSITIVE)
        val recruitMatcher = recruitNumberPattern.matcher(lower)
        val matchedRecruitQuota = if (recruitMatcher.find()) recruitMatcher.group() else null

        val mlmTrigger = matchedPyramid ?: matchedRecruitQuota

        // Distinguish from legitimate employee referral bonus
        val isLegitimateEmployeeReferral = (lower.contains("employee referral bonus") || lower.contains("referral bonus for qualified hire")) &&
                (lower.contains("software engineer") || lower.contains("qualified candidate") || lower.contains("hire") || lower.contains("technical interview"))

        if (mlmTrigger != null && !isLegitimateEmployeeReferral) {
            findings.add(
                OpportunityFinding(
                    id = UUID.randomUUID().toString(),
                    category = OpportunityFraudCategory.MLM_PYRAMID_SCHEME,
                    severity = OpportunityFindingSeverity.CRITICAL,
                    title = "Recruitment-Dependent Pyramid / MLM Structure",
                    explanation = "The compensation model is predominantly tied to recruiting subordinate members rather than providing marketable goods or services. Such structures are mathematically unsustainable pyramid schemes.",
                    evidence = "Detected MLM hierarchy terminology: \"$mlmTrigger\"",
                    riskContribution = 45
                )
            )
        }
    }

    // --- 5. Vector D: Recruiter and Corporate Identity Risks ---

    private fun evaluateIdentityAndRecruiter(
        lower: String,
        explicitCompany: String?,
        extracted: ExtractedOpportunityData,
        findings: MutableList<OpportunityFinding>
    ) {
        val allCompanies = (extracted.companyNames + listOfNotNull(explicitCompany))
            .map { it.lowercase(Locale.ROOT).trim() }

        val claimedMajorEnterprise = MAJOR_ENTERPRISES.firstOrNull { major ->
            allCompanies.any { it.contains(major) } || lower.contains("at $major") || lower.contains("representing $major")
        }

        val hasFreeWebmail = extracted.recruiterEmails.any { email ->
            val domain = email.substringAfter("@")
            FREE_WEBMAIL_DOMAINS.contains(domain)
        }

        val hasDisposableMail = extracted.recruiterEmails.any { email ->
            val domain = email.substringAfter("@")
            DISPOSABLE_EMAIL_DOMAINS.contains(domain)
        }

        // Impersonation: Claims major enterprise but uses free or disposable email
        if (claimedMajorEnterprise != null && (hasFreeWebmail || hasDisposableMail)) {
            val emailUsed = extracted.recruiterEmails.firstOrNull() ?: "free webmail address"
            findings.add(
                OpportunityFinding(
                    id = UUID.randomUUID().toString(),
                    category = OpportunityFraudCategory.IDENTITY_IMPERSONATION,
                    severity = OpportunityFindingSeverity.CRITICAL,
                    title = "Enterprise Impersonation via Public Webmail",
                    explanation = "Recruiter claims to represent $claimedMajorEnterprise, but conducts official communication via a public or disposable email domain ($emailUsed). Major enterprises never hire through unauthenticated consumer accounts.",
                    evidence = "Claimed Entity: $claimedMajorEnterprise | Recruiter Email: $emailUsed",
                    riskContribution = 45
                )
            )
        } else if (hasDisposableMail) {
            findings.add(
                OpportunityFinding(
                    id = UUID.randomUUID().toString(),
                    category = OpportunityFraudCategory.IDENTITY_IMPERSONATION,
                    severity = OpportunityFindingSeverity.HIGH,
                    title = "Disposable Recruiter Email Domain",
                    explanation = "Recruiter utilizes a temporary or disposable mailbox, preventing accountability and audit trails.",
                    evidence = "Disposable domain detected in recruiter contact",
                    riskContribution = 30
                )
            )
        } else if (hasFreeWebmail && allCompanies.isNotEmpty()) {
            findings.add(
                OpportunityFinding(
                    id = UUID.randomUUID().toString(),
                    category = OpportunityFraudCategory.IDENTITY_IMPERSONATION,
                    severity = OpportunityFindingSeverity.MEDIUM,
                    title = "Commercial Entity Using Free Consumer Email",
                    explanation = "Recruiter presents an established commercial entity but relies on free consumer email (Gmail/Outlook). While small businesses occasionally do, this is an unverified identity risk signal.",
                    evidence = "Organization: ${allCompanies.first()} | Consumer Webmail: ${extracted.recruiterEmails.firstOrNull()}",
                    riskContribution = 20
                )
            )
        }

        // Recruiter Domain Mismatch
        if (allCompanies.isNotEmpty() && extracted.recruiterDomains.isNotEmpty()) {
            val company = allCompanies.first()
            val domain = extracted.recruiterDomains.first()
            val isFreeOrDisposable = FREE_WEBMAIL_DOMAINS.contains(domain) || DISPOSABLE_EMAIL_DOMAINS.contains(domain)
            if (!isFreeOrDisposable && !isCorporateDomainCorroborated(company, domain)) {
                // Domain doesn't corroborate company name
                findings.add(
                    OpportunityFinding(
                        id = UUID.randomUUID().toString(),
                        category = OpportunityFraudCategory.IDENTITY_IMPERSONATION,
                        severity = OpportunityFindingSeverity.MEDIUM,
                        title = "Recruiter Domain & Organization Mismatch",
                        explanation = "The email domain ($domain) does not correspond to the claimed entity ($company). May indicate an unauthorized third-party or domain spoofing.",
                        evidence = "Claimed: $company vs Email Domain: $domain",
                        riskContribution = 25
                    )
                )
            }
        }

        // Missing verifiable organization details (Anonymous Recruiter Identity)
        if (allCompanies.isEmpty() && extracted.recruiterDomains.isEmpty() &&
            (extracted.compensationClaims.isNotEmpty() || extracted.feeDemands.isNotEmpty() ||
             extracted.communicationChannels.isNotEmpty() || lower.contains("earn") || lower.contains("hiring") || lower.contains("job"))
        ) {
            findings.add(
                OpportunityFinding(
                    id = UUID.randomUUID().toString(),
                    category = OpportunityFraudCategory.IDENTITY_IMPERSONATION,
                    severity = OpportunityFindingSeverity.LOW,
                    title = "Unverified Anonymous Recruiter Identity",
                    explanation = "The opportunity offers financial compensation or employment without identifying an established corporate entity, verified employer, or official corporate email domain.",
                    evidence = "No company name or authentic corporate domain provided in pitch",
                    riskContribution = 20
                )
            )
        }
    }

    // --- 6. Vector E: Suspicious Off-Platform Redirection ---

    private fun evaluateOffPlatformRedirection(
        lower: String,
        extracted: ExtractedOpportunityData,
        findings: MutableList<OpportunityFinding>
    ) {
        val offPlatformLures = listOf(
            "contact on telegram", "message on telegram", "reach out on telegram",
            "contact hiring manager on telegram", "add recruiter on telegram",
            "interview on telegram", "interview via telegram", "interview on whatsapp",
            "contact on whatsapp only", "do not reply here message on whatsapp",
            "reach out on signal", "interview via signal", "add on signal"
        )
        val matchedLure = offPlatformLures.firstOrNull { lower.contains(it) }

        if (matchedLure != null || (extracted.communicationChannels.isNotEmpty() && (lower.contains("interview") || lower.contains("hiring") || lower.contains("job")))) {
            val channelsStr = extracted.communicationChannels.joinToString(", ") { "${it.platform}: ${it.handleOrLink}" }
            findings.add(
                OpportunityFinding(
                    id = UUID.randomUUID().toString(),
                    category = OpportunityFraudCategory.OFF_PLATFORM_REDIRECTION,
                    severity = OpportunityFindingSeverity.MEDIUM,
                    title = "Suspicious Off-Platform Chat Redirection",
                    explanation = "Recruiter applies pressure to shift communications from verified corporate portals or job platforms into unmonitored encrypted messaging apps (Telegram, WhatsApp, Signal) where impersonators evade platform compliance.",
                    evidence = if (matchedLure != null) "Detected redirection prompt: \"$matchedLure\"" else "Channels: $channelsStr",
                    riskContribution = 20
                )
            )
        }
    }

    // --- 7. Vector F: Task and Review Manipulation Scams ---

    private fun evaluateTaskAndReviewManipulation(
        lower: String,
        extracted: ExtractedOpportunityData,
        findings: MutableList<OpportunityFinding>
    ) {
        val taskScamLures = listOf(
            "like youtube videos", "rate 5-star apps", "app rating job",
            "like tiktok videos", "watch videos to earn", "hotel review agent",
            "part-time video task", "review products for daily salary",
            "daily task salary", "complete 30 tasks daily"
        )
        val taskPattern = Pattern.compile("(?i)(?:like|watch|rate|review|follow)\\s+.*(?:video|youtube|tiktok|app|5-star|hotel|product)|\\b(?:task\\s+salary|daily\\s+task|micro-?tasks?|rating\\s+job|review\\s+agent)\\b")
        val taskMatcher = taskPattern.matcher(lower)
        val matchedTask = if (taskMatcher.find()) taskMatcher.group().trim() else taskScamLures.firstOrNull { lower.contains(it) }

        val taskTopUpTokens = listOf(
            "top up your account", "recharge task balance", "prepaid task deposit",
            "unlock next mission", "recharge to withdraw", "pay withdrawal tax",
            "unlocking fee for payout", "recharge your VIP balance", "account top-up"
        )
        val topUpPattern = Pattern.compile("(?i)(?:top-?up|recharge|prepaid\\s+task|unlock(?:ing)?\\s+(?:fee|mission|payout|balance|funds)|deposit\\s+to\\s+withdraw|vip\\s+balance|withdrawal\\s+(?:fee|tax))")
        val topUpMatcher = topUpPattern.matcher(lower)
        val matchedTopUp = if (topUpMatcher.find()) topUpMatcher.group().trim() else taskTopUpTokens.firstOrNull { lower.contains(it) }

        if (matchedTask != null && matchedTopUp != null) {
            findings.add(
                OpportunityFinding(
                    id = UUID.randomUUID().toString(),
                    category = OpportunityFraudCategory.TASK_REVIEW_MANIPULATION,
                    severity = OpportunityFindingSeverity.CRITICAL,
                    title = "Prepaid Task & Account Recharge Manipulation Scam",
                    explanation = "Classic task fraud scam: victim is assigned micro-tasks (video likes, app ratings), then forced to deposit their own funds to 'recharge' their account or pay withdrawal unlocking fees before earnings are released.",
                    evidence = "Lure: \"$matchedTask\" | Top-up Demand: \"$matchedTopUp\"",
                    riskContribution = 50
                )
            )
        } else if (matchedTopUp != null) {
            findings.add(
                OpportunityFinding(
                    id = UUID.randomUUID().toString(),
                    category = OpportunityFraudCategory.TASK_REVIEW_MANIPULATION,
                    severity = OpportunityFindingSeverity.CRITICAL,
                    title = "Account Top-Up / Withdrawal Unlock Demand",
                    explanation = "Demanding funds to unlock account balances or release supposed job earnings is fraudulent task extortion.",
                    evidence = "Detected top-up trigger: \"$matchedTopUp\"",
                    riskContribution = 45
                )
            )
        } else if (matchedTask != null) {
            findings.add(
                OpportunityFinding(
                    id = UUID.randomUUID().toString(),
                    category = OpportunityFraudCategory.TASK_REVIEW_MANIPULATION,
                    severity = OpportunityFindingSeverity.HIGH,
                    title = "Task Manipulation / Artificial Engagement Gig",
                    explanation = "Offers promising high daily salaries for simple micro-tasks (app ratings, video likes) frequently escalate into prepaid deposit traps.",
                    evidence = "Detected task lure: \"$matchedTask\"",
                    riskContribution = 35
                )
            )
        }
    }

    // --- 8. Link Intelligence Integration ---

    private fun evaluateLinkFindings(
        urlAnalyses: List<LinkAnalysisResult>,
        findings: MutableList<OpportunityFinding>
    ) {
        for (analysis in urlAnalyses) {
            if (analysis.riskAssessment.level == LinkRiskLevel.CRITICAL) {
                findings.add(
                    OpportunityFinding(
                        id = UUID.randomUUID().toString(),
                        category = OpportunityFraudCategory.IDENTITY_IMPERSONATION,
                        severity = OpportunityFindingSeverity.CRITICAL,
                        title = "Critical Phishing or Threat URL in Opportunity",
                        explanation = "Embedded link (${analysis.normalizedUrl.fullUrl}) was audited by Link Intelligence and identified as an active phishing portal or weaponized domain.",
                        evidence = "URL: ${analysis.normalizedUrl.fullUrl} (Risk Score: ${analysis.riskAssessment.score})",
                        riskContribution = 45
                    )
                )
            } else if (analysis.riskAssessment.level == LinkRiskLevel.HIGH) {
                findings.add(
                    OpportunityFinding(
                        id = UUID.randomUUID().toString(),
                        category = OpportunityFraudCategory.IDENTITY_IMPERSONATION,
                        severity = OpportunityFindingSeverity.HIGH,
                        title = "High Risk Embedded URL",
                        explanation = "Link Intelligence detected deceptive domain characteristics or suspicious redirection in embedded link.",
                        evidence = "URL: ${analysis.normalizedUrl.fullUrl} (Risk Score: ${analysis.riskAssessment.score})",
                        riskContribution = 30
                    )
                )
            }
        }
    }

    // --- 9. QR & Payment Payload Intelligence Integration ---

    private fun evaluateQrFindings(
        qrAnalyses: List<QrAnalysisResult>,
        findings: MutableList<OpportunityFinding>
    ) {
        for (qr in qrAnalyses) {
            if (qr.riskAssessment.level == QrRiskLevel.CRITICAL) {
                findings.add(
                    OpportunityFinding(
                        id = UUID.randomUUID().toString(),
                        category = OpportunityFraudCategory.ADVANCE_FEE_EMPLOYMENT,
                        severity = OpportunityFindingSeverity.CRITICAL,
                        title = "Critical Malicious QR / Payment Trigger Detected",
                        explanation = "QR Shield detected critical threat payload (${qr.parsedPayload.payloadType.name}) embedded in the opportunity pitch. May execute unauthorized financial transfers or quishing attacks.",
                        evidence = "QR Payload: ${qr.parsedPayload.normalizedContent.take(60)} (Score: ${qr.riskAssessment.score})",
                        riskContribution = 45
                    )
                )
            } else if (qr.riskAssessment.level == QrRiskLevel.HIGH) {
                findings.add(
                    OpportunityFinding(
                        id = UUID.randomUUID().toString(),
                        category = OpportunityFraudCategory.ADVANCE_FEE_EMPLOYMENT,
                        severity = OpportunityFindingSeverity.HIGH,
                        title = "High Risk QR / Payment Intent in Opportunity",
                        explanation = "QR Shield identified deceptive payment intent or suspicious URI schemes in embedded QR payload.",
                        evidence = "QR Payload: ${qr.parsedPayload.normalizedContent.take(60)} (Score: ${qr.riskAssessment.score})",
                        riskContribution = 30
                    )
                )
            }
        }
    }
}
