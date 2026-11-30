package com.cybernexus.ai.data.opportunity.analyzer

import com.cybernexus.ai.domain.opportunity.model.ExtractedOpportunityData
import com.cybernexus.ai.domain.opportunity.model.OpportunityCommunicationChannel
import com.cybernexus.ai.domain.opportunity.model.OpportunityPaymentDetail
import com.cybernexus.ai.domain.opportunity.model.OpportunityPaymentType
import java.net.URI
import java.util.Locale
import java.util.regex.Pattern

/**
 * Text extraction and entity normalization engine for opportunity pitches,
 * job listings, and investment proposals.
 */
class OpportunityTextExtractor {

    companion object {
        private val URL_PATTERN = Pattern.compile(
            "(?:https?://|www\\.)[a-zA-Z0-9-._~:/?#\\[\\]@!$&'()*+,;=%]+",
            Pattern.CASE_INSENSITIVE
        )

        private val EMAIL_PATTERN = Pattern.compile(
            "\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\\b"
        )

        private val UPI_PATTERN = Pattern.compile(
            "\\b[a-zA-Z0-9.\\-_]{2,64}@(okhdfcbank|oksbi|okaxis|okicici|paytm|upi|ybl|axl|ibl|barodampay|federal|postbank|airtel|gpay|phonepe)\\b",
            Pattern.CASE_INSENSITIVE
        )

        private val BTC_PATTERN = Pattern.compile(
            "\\b(?:1[a-km-zA-HJ-NP-Z1-9]{25,34}|3[a-km-zA-HJ-NP-Z1-9]{25,34}|bc1[a-zA-HJ-NP-Z0-9]{39,59})\\b"
        )

        private val ETH_PATTERN = Pattern.compile(
            "\\b0x[a-fA-F0-9]{40}\\b"
        )

        private val TRON_PATTERN = Pattern.compile(
            "\\bT[a-zA-Z0-9]{33}\\b"
        )

        private val TELEGRAM_PATTERN = Pattern.compile(
            "(?:t\\.me/|@)([A-Za-z0-9_]{5,32})|telegram\\s*[:=-]?\\s*@?([A-Za-z0-9_]{5,32})",
            Pattern.CASE_INSENSITIVE
        )

        private val WHATSAPP_PATTERN = Pattern.compile(
            "(?:wa\\.me/|whatsapp\\s*[:=-]?\\s*)(\\+?[0-9\\s-]{7,18})",
            Pattern.CASE_INSENSITIVE
        )

        private val SIGNAL_PATTERN = Pattern.compile(
            "signal\\s*[:=-]?\\s*(\\+?[0-9\\s-]{7,18})",
            Pattern.CASE_INSENSITIVE
        )

        private val WECHAT_PATTERN = Pattern.compile(
            "wechat\\s*(?:id)?\\s*[:=-]?\\s*([A-Za-z0-9_-]{4,24})",
            Pattern.CASE_INSENSITIVE
        )

        private val SALARY_OR_RETURN_PATTERN = Pattern.compile(
            "(?:\\$\\s*\\d+(?:,\\d+)*(?:\\.\\d+)?(?:\\s*-\\s*\\$?\\s*\\d+(?:,\\d+)*(?:\\.\\d+)?)?(?:\\s*(?:per|/)\\s*(?:hour|hr|day|week|month|yr|year|annum))?)|(?:\\b\\d+(?:\\.\\d+)?%\\s*(?:daily|weekly|monthly|guaranteed|roi|profit|return|per\\s+day|per\\s+week)\\b)|(?:double\\s+your\\s+(?:money|investment|capital|funds?))|(?:triple\\s+your\\s+(?:money|investment|capital))",
            Pattern.CASE_INSENSITIVE
        )

        private val FEE_DEMAND_PATTERN = Pattern.compile(
            "(?:registration|onboarding|training|starter\\s+kit|equipment|deposit|verification|application|unlocking|home\\s+office)\\s*(?:fee|charge|cost|deposit|payment)?\\s*(?:of)?\\s*(?:\\$\\s*\\d+|\\d+\\s*(?:usd|eur|usdt|inr))?",
            Pattern.CASE_INSENSITIVE
        )

        private val REFERRAL_STRUCTURE_PATTERN = Pattern.compile(
            "(?:downline|upline|binary\\s+(?:matrix|plan|tree)|pyramid|matrix\\s+commission|recruit\\s+\\d+|referral\\s+(?:bonus|commission)|level\\s+\\d+\\s+commission)",
            Pattern.CASE_INSENSITIVE
        )

        private val QR_URI_PATTERN = Pattern.compile(
            "(?:upi://pay\\?[^\\s]+|bitcoin:[^\\s]+|ethereum:[^\\s]+)",
            Pattern.CASE_INSENSITIVE
        )
    }

    /**
     * Parses and structures opportunity content, extracting identity, monetary,
     * channel, and payment artifacts safely.
     */
    fun extract(content: String, explicitCompanyName: String? = null): ExtractedOpportunityData {
        if (content.isBlank() && explicitCompanyName.isNullOrBlank()) {
            return ExtractedOpportunityData()
        }

        val text = content.trim()
        val companies = mutableListOf<String>()
        explicitCompanyName?.trim()?.takeIf { it.isNotBlank() }?.let { companies.add(it) }

        // 1. Company Name Heuristics (if not explicitly provided)
        extractCompanyMentions(text, companies)

        // 2. Recruiter Name, Job Title & Responsibilities Extraction
        val recruiterNames = extractRecruiterNames(text)
        val jobTitles = extractJobTitles(text)
        val jobDescriptions = extractResponsibilities(text)

        // 3. Email & Domain Extraction
        val emails = mutableListOf<String>()
        val domains = mutableListOf<String>()
        val emailMatcher = EMAIL_PATTERN.matcher(text)
        while (emailMatcher.find()) {
            val email = emailMatcher.group().lowercase(Locale.ROOT)
            if (!emails.contains(email)) {
                emails.add(email)
                val domain = email.substringAfter("@")
                if (!domains.contains(domain)) {
                    domains.add(domain)
                }
            }
        }

        // 4. Monetary Claims: Compensation, Yield, Guaranteed Returns
        val compensations = mutableListOf<String>()
        val compMatcher = SALARY_OR_RETURN_PATTERN.matcher(text)
        while (compMatcher.find()) {
            val claim = compMatcher.group().trim()
            if (!compensations.contains(claim)) {
                compensations.add(claim)
            }
        }

        // 5. Fee Demands (Onboarding, Equipment, Kits)
        val feeDemands = mutableListOf<String>()
        val feeMatcher = FEE_DEMAND_PATTERN.matcher(text)
        while (feeMatcher.find()) {
            val fee = feeMatcher.group().trim()
            if (fee.length > 3 && !feeDemands.contains(fee)) {
                feeDemands.add(fee)
            }
        }

        // 6. Payment Instruments & Instructions
        val paymentDetails = mutableListOf<OpportunityPaymentDetail>()
        extractPaymentDetails(text, paymentDetails)

        // 7. Embedded URLs
        val extractedUrls = mutableListOf<String>()
        val urlMatcher = URL_PATTERN.matcher(text)
        while (urlMatcher.find()) {
            var url = urlMatcher.group().trim()
            // Strip trailing sentence boundary punctuation
            while (url.isNotEmpty() && (url.endsWith(".") || url.endsWith(",") || url.endsWith(";") || url.endsWith(":") || url.endsWith("!") || url.endsWith("?") || url.endsWith(")") || url.endsWith(">") || url.endsWith("]"))) {
                url = url.substring(0, url.length - 1)
            }
            if (url.startsWith("www.", ignoreCase = true)) {
                url = "https://$url"
            }
            if (url.length >= 8 && !extractedUrls.contains(url)) {
                extractedUrls.add(url)
            }
        }

        // 8. Communication Channels (Telegram, WhatsApp, Signal, WeChat)
        val channels = mutableListOf<OpportunityCommunicationChannel>()
        extractCommunicationChannels(text, channels)

        // 9. Referral & MLM structures
        val referralTerms = mutableListOf<String>()
        val refMatcher = REFERRAL_STRUCTURE_PATTERN.matcher(text)
        while (refMatcher.find()) {
            val term = refMatcher.group().trim()
            if (!referralTerms.contains(term)) {
                referralTerms.add(term)
            }
        }

        // 10. QR / Embedded Payment Payload URIs
        val qrPayloads = mutableListOf<String>()
        val qrMatcher = QR_URI_PATTERN.matcher(text)
        while (qrMatcher.find()) {
            val payload = qrMatcher.group().trim()
            if (!qrPayloads.contains(payload)) {
                qrPayloads.add(payload)
            }
        }

        return ExtractedOpportunityData(
            companyNames = companies.distinct(),
            recruiterNames = recruiterNames.distinct(),
            jobTitles = jobTitles.distinct(),
            jobDescriptions = jobDescriptions.distinct(),
            recruiterEmails = emails.distinct(),
            recruiterDomains = domains.distinct(),
            compensationClaims = compensations.distinct(),
            feeDemands = feeDemands.distinct(),
            paymentDetails = paymentDetails.distinct(),
            extractedUrls = extractedUrls.distinct(),
            communicationChannels = channels.distinct(),
            referralTerms = referralTerms.distinct(),
            qrOrPaymentPayloads = qrPayloads.distinct()
        )
    }

    private fun extractCompanyMentions(text: String, output: MutableList<String>) {
        val companyPattern = Pattern.compile(
            "(?i)(?:company|organization|firm|employer|representing|recruiting for|welcome to)\\s*[:=-]?\\s*([A-Z0-9][A-Za-z0-9&.\\s]{2,35}(?:Inc|LLC|Corp|Corporation|Ltd|Limited|Group|Technologies|Enterprises)?)",
            Pattern.CASE_INSENSITIVE
        )
        val matcher = companyPattern.matcher(text)
        while (matcher.find()) {
            val cand = matcher.group(1)?.trim()
            if (!cand.isNullOrBlank() && cand.length in 3..40 && !output.contains(cand)) {
                output.add(cand)
            }
        }
    }

    private fun extractRecruiterNames(text: String): List<String> {
        val results = mutableListOf<String>()
        val namePattern = Pattern.compile(
            "(?i)(?:i am|my name is|recruiter|hiring manager|talent acquisition)\\s*[:=-]?\\s*([A-Z][a-z]+(?:\\s+[A-Z][a-z]+)?)",
            Pattern.CASE_INSENSITIVE
        )
        val matcher = namePattern.matcher(text)
        while (matcher.find()) {
            val name = matcher.group(1)?.trim()
            if (!name.isNullOrBlank() && name.length in 3..30) {
                results.add(name)
            }
        }
        return results
    }

    private fun extractJobTitles(text: String): List<String> {
        val results = mutableListOf<String>()
        val titlePattern = Pattern.compile(
            "(?i)(?:role|position|job title|hiring for)\\s*[:=-]?\\s*([A-Za-z0-9\\s-]{3,40})(?:\n|,|\\.|\$)",
            Pattern.CASE_INSENSITIVE
        )
        val matcher = titlePattern.matcher(text)
        while (matcher.find()) {
            val title = matcher.group(1)?.trim()
            if (!title.isNullOrBlank() && title.length in 3..40) {
                results.add(title)
            }
        }
        return results
    }

    private fun extractResponsibilities(text: String): List<String> {
        val results = mutableListOf<String>()
        val respPattern = Pattern.compile(
            "(?i)(?:responsibilities|duties|requirements|tasks|role overview)\\s*[:=-]?\\s*([^\\n.]{10,120})",
            Pattern.CASE_INSENSITIVE
        )
        val matcher = respPattern.matcher(text)
        while (matcher.find()) {
            val resp = matcher.group(1)?.trim()
            if (!resp.isNullOrBlank() && resp.length >= 10 && !results.contains(resp)) {
                results.add(resp)
            }
        }
        return results
    }

    private fun extractPaymentDetails(text: String, output: MutableList<OpportunityPaymentDetail>) {
        // UPI VPAs
        val upiMatcher = UPI_PATTERN.matcher(text)
        while (upiMatcher.find()) {
            output.add(
                OpportunityPaymentDetail(
                    type = OpportunityPaymentType.UPI,
                    addressOrInstruction = upiMatcher.group().trim(),
                    isQuarantinedAsStrictlyLocal = true
                )
            )
        }

        // Bitcoin
        val btcMatcher = BTC_PATTERN.matcher(text)
        while (btcMatcher.find()) {
            val addr = btcMatcher.group().trim()
            // Avoid matching regular short words
            if (addr.length >= 26) {
                output.add(
                    OpportunityPaymentDetail(
                        type = OpportunityPaymentType.CRYPTO,
                        addressOrInstruction = "BTC: $addr",
                        isQuarantinedAsStrictlyLocal = true
                    )
                )
            }
        }

        // Ethereum
        val ethMatcher = ETH_PATTERN.matcher(text)
        while (ethMatcher.find()) {
            output.add(
                OpportunityPaymentDetail(
                    type = OpportunityPaymentType.CRYPTO,
                    addressOrInstruction = "ETH: ${ethMatcher.group().trim()}",
                    isQuarantinedAsStrictlyLocal = true
                )
            )
        }

        // TRON / USDT
        val tronMatcher = TRON_PATTERN.matcher(text)
        while (tronMatcher.find()) {
            val addr = tronMatcher.group().trim()
            if (addr.startsWith("T") && addr.length == 34) {
                output.add(
                    OpportunityPaymentDetail(
                        type = OpportunityPaymentType.CRYPTO,
                        addressOrInstruction = "TRC20: $addr",
                        isQuarantinedAsStrictlyLocal = true
                    )
                )
            }
        }

        // Gift Cards
        val giftCardPattern = Pattern.compile(
            "(?i)(apple|google play|steam|razer gold|vanilla visa|amazon|target)\\s+gift\\s+card",
            Pattern.CASE_INSENSITIVE
        )
        val gcMatcher = giftCardPattern.matcher(text)
        while (gcMatcher.find()) {
            output.add(
                OpportunityPaymentDetail(
                    type = OpportunityPaymentType.GIFT_CARD,
                    addressOrInstruction = gcMatcher.group().trim(),
                    isQuarantinedAsStrictlyLocal = false
                )
            )
        }

        // Cheque / Check Scam Patterns
        val chequePattern = Pattern.compile(
            "(?i)(?:send|mail|provide|issue)\\s+(?:you\\s+)?(?:a\\s+)?(?:cashier's\\s+|reimbursement\\s+|vendor\\s+)?(?:check|cheque)\\s+(?:to\\s+purchase|for\\s+equipment|for\\s+supplies)",
            Pattern.CASE_INSENSITIVE
        )
        val chqMatcher = chequePattern.matcher(text)
        while (chqMatcher.find()) {
            output.add(
                OpportunityPaymentDetail(
                    type = OpportunityPaymentType.CHEQUE,
                    addressOrInstruction = chqMatcher.group().trim(),
                    isQuarantinedAsStrictlyLocal = false
                )
            )
        }
    }

    private fun extractCommunicationChannels(text: String, output: MutableList<OpportunityCommunicationChannel>) {
        val tgMatcher = TELEGRAM_PATTERN.matcher(text)
        while (tgMatcher.find()) {
            val handle = tgMatcher.group(1) ?: tgMatcher.group(2)
            if (!handle.isNullOrBlank()) {
                output.add(OpportunityCommunicationChannel("Telegram", "@$handle"))
            }
        }

        val waMatcher = WHATSAPP_PATTERN.matcher(text)
        while (waMatcher.find()) {
            val phone = waMatcher.group(1)?.trim()
            if (!phone.isNullOrBlank()) {
                output.add(OpportunityCommunicationChannel("WhatsApp", phone))
            }
        }

        val sigMatcher = SIGNAL_PATTERN.matcher(text)
        while (sigMatcher.find()) {
            val phone = sigMatcher.group(1)?.trim()
            if (!phone.isNullOrBlank()) {
                output.add(OpportunityCommunicationChannel("Signal", phone))
            }
        }

        val wcMatcher = WECHAT_PATTERN.matcher(text)
        while (wcMatcher.find()) {
            val id = wcMatcher.group(1)?.trim()
            if (!id.isNullOrBlank()) {
                output.add(OpportunityCommunicationChannel("WeChat", id))
            }
        }
    }
}
