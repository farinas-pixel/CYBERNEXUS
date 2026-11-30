package com.cybernexus.ai.data.opportunity

import com.cybernexus.ai.data.opportunity.analyzer.OpportunityTextExtractor
import com.cybernexus.ai.domain.opportunity.model.OpportunityPaymentType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class OpportunityTextExtractorTest {

    private lateinit var extractor: OpportunityTextExtractor

    @Before
    fun setUp() {
        extractor = OpportunityTextExtractor()
    }

    @Test
    fun extract_emptyOrBlankInput_returnsEmptyData() {
        val emptyResult = extractor.extract("", null)
        assertTrue(emptyResult.companyNames.isEmpty())
        assertTrue(emptyResult.extractedUrls.isEmpty())
        assertTrue(emptyResult.recruiterEmails.isEmpty())

        val blankResult = extractor.extract("   \n\t  ", "   ")
        assertTrue(blankResult.companyNames.isEmpty())
    }

    @Test
    fun extract_explicitAndInlineCompanyNames_normalized() {
        val text = "Welcome to CyberTech Solutions Inc! We are hiring talented professionals."
        val result = extractor.extract(text, "CyberTech Solutions")

        assertTrue(result.companyNames.contains("CyberTech Solutions"))
        assertTrue(result.companyNames.any { it.contains("CyberTech") })
    }

    @Test
    fun extract_recruiterNamesAndJobTitles() {
        val text = """
            I am Sarah Jenkins, Senior Talent Acquisition at Apex Global.
            We have an opening for role: Data Entry Specialist.
        """.trimIndent()
        val result = extractor.extract(text)

        assertTrue(result.recruiterNames.any { it.contains("Sarah Jenkins") })
        assertTrue(result.jobTitles.any { it.contains("Data Entry Specialist") })
    }

    @Test
    fun extract_recruiterEmailsAndDomains() {
        val text = "Send your CV to hr-recruiting@global-apex.com and cc careers@gmail.com for review."
        val result = extractor.extract(text)

        assertEquals(2, result.recruiterEmails.size)
        assertTrue(result.recruiterEmails.contains("hr-recruiting@global-apex.com"))
        assertTrue(result.recruiterEmails.contains("careers@gmail.com"))
        assertTrue(result.recruiterDomains.contains("global-apex.com"))
        assertTrue(result.recruiterDomains.contains("gmail.com"))
    }

    @Test
    fun extract_compensationAndGuaranteedReturnClaims() {
        val text = """
            Earn $500 per day working from home!
            Or invest in our fund for a 20% daily return guaranteed.
            We double your investment in 72 hours.
        """.trimIndent()
        val result = extractor.extract(text)

        assertTrue(result.compensationClaims.any { it.contains("$500") || it.contains("day") })
        assertTrue(result.compensationClaims.any { it.contains("20%") || it.contains("daily") })
        assertTrue(result.compensationClaims.any { it.contains("double your investment") })
    }

    @Test
    fun extract_feeDemands_identified() {
        val text = """
            Mandatory registration fee of $50 required before interview.
            Starter kit fee: $120. Laptop equipment deposit required.
        """.trimIndent()
        val result = extractor.extract(text)

        assertTrue(result.feeDemands.any { it.contains("registration", ignoreCase = true) })
        assertTrue(result.feeDemands.any { it.contains("starter kit", ignoreCase = true) })
        assertTrue(result.feeDemands.any { it.contains("equipment deposit", ignoreCase = true) })
    }

    @Test
    fun extract_paymentDetails_upiCryptoGiftCardsAndChecks() {
        val text = """
            Transfer registration fee to merchant@okhdfcbank or send $100 BTC to
            1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa.
            Alternatively, pay using Apple gift card.
            We will also send you a cashier's check to purchase equipment from our supplier.
        """.trimIndent()
        val result = extractor.extract(text)

        assertTrue(result.paymentDetails.any { it.type == OpportunityPaymentType.UPI && it.addressOrInstruction.contains("okhdfcbank") })
        assertTrue(result.paymentDetails.any { it.type == OpportunityPaymentType.CRYPTO && it.addressOrInstruction.contains("1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa") })
        assertTrue(result.paymentDetails.any { it.type == OpportunityPaymentType.GIFT_CARD && it.addressOrInstruction.contains("Apple", ignoreCase = true) })
        assertTrue(result.paymentDetails.any { it.type == OpportunityPaymentType.CHEQUE })

        // Check privacy quarantine flag
        val upiPayment = result.paymentDetails.first { it.type == OpportunityPaymentType.UPI }
        assertTrue(upiPayment.isQuarantinedAsStrictlyLocal)
    }

    @Test
    fun extract_embeddedUrls_normalizedAndDeduplicated() {
        val text = "Apply at https://careers.example.com/job1 or visit www.apply-job.org or https://careers.example.com/job1"
        val result = extractor.extract(text)

        assertEquals(2, result.extractedUrls.size)
        assertTrue(result.extractedUrls.contains("https://careers.example.com/job1"))
        assertTrue(result.extractedUrls.contains("https://www.apply-job.org"))
    }

    @Test
    fun extract_embeddedUrls_stripsTrailingSentencePunctuation() {
        val text = "Check out https://careers.example.com/job1. Also visit https://company.org/careers, or https://company.org/faq!"
        val result = extractor.extract(text)

        assertTrue(result.extractedUrls.contains("https://careers.example.com/job1"))
        assertTrue(result.extractedUrls.contains("https://company.org/careers"))
        assertTrue(result.extractedUrls.contains("https://company.org/faq"))
        assertFalse(result.extractedUrls.any { it.endsWith(".") || it.endsWith(",") || it.endsWith("!") })
    }

    @Test
    fun extract_responsibilitiesAndJobDescriptions() {
        val text = """
            Position: Android Security Engineer
            Responsibilities: Design end-to-end cryptographic protocols and implement secure key storage.
            Requirements: 5+ years Kotlin and Android SDK experience.
        """.trimIndent()
        val result = extractor.extract(text)

        assertTrue(result.jobDescriptions.any { it.contains("Design end-to-end cryptographic protocols") })
    }

    @Test
    fun extract_communicationChannels_telegramWhatsAppSignalWeChat() {
        val text = """
            Contact manager on Telegram: @ApexRecruiter
            WhatsApp: +1-555-0199
            Signal: +44 20 7946 0991
            WeChat ID: apex_hr_asia
        """.trimIndent()
        val result = extractor.extract(text)

        assertTrue(result.communicationChannels.any { it.platform == "Telegram" && it.handleOrLink.contains("ApexRecruiter") })
        assertTrue(result.communicationChannels.any { it.platform == "WhatsApp" && it.handleOrLink.contains("555-0199") })
        assertTrue(result.communicationChannels.any { it.platform == "Signal" && it.handleOrLink.contains("7946") })
        assertTrue(result.communicationChannels.any { it.platform == "WeChat" && it.handleOrLink == "apex_hr_asia" })
    }

    @Test
    fun extract_qrAndPaymentUris() {
        val text = "Scan to deposit: upi://pay?pa=hr@upi&pn=ApexJobs&am=50.00 or bitcoin:1BoatSLRHtKNngkdXEeobR76b53LETtpyT?amount=0.01"
        val result = extractor.extract(text)

        assertTrue(result.qrOrPaymentPayloads.any { it.startsWith("upi://pay") })
        assertTrue(result.qrOrPaymentPayloads.any { it.startsWith("bitcoin:") })
    }

    @Test
    fun extract_referralStructureKeywords() {
        val text = "Build your downline commission and unlock binary matrix commissions by recruiting 3 members."
        val result = extractor.extract(text)

        assertTrue(result.referralTerms.any { it.contains("downline", ignoreCase = true) })
        assertTrue(result.referralTerms.any { it.contains("binary", ignoreCase = true) })
    }
}
