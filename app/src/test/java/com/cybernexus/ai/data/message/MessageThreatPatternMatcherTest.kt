package com.cybernexus.ai.data.message

import com.cybernexus.ai.data.message.analyzer.MessageThreatPatternMatcher
import com.cybernexus.ai.domain.link.model.AiSupplementaryAssessment
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult
import com.cybernexus.ai.domain.link.model.LinkRiskAssessment
import com.cybernexus.ai.domain.link.model.LinkRiskLevel
import com.cybernexus.ai.domain.link.model.NormalizedUrl
import com.cybernexus.ai.domain.message.model.DetectedLanguage
import com.cybernexus.ai.domain.message.model.MessageFindingSeverity
import com.cybernexus.ai.domain.message.model.MessageThreatCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageThreatPatternMatcherTest {

    private val matcher = MessageThreatPatternMatcher()

    @Test
    fun test_fakeOtpSolicitation_flaggedAsCritical() {
        val message = "Dear user, please share your OTP immediately to verify your transaction."
        val result = matcher.evaluateThreats(
            message = message,
            sender = "BANK-SEC",
            detectedLanguage = DetectedLanguage.ENGLISH,
            extractedUrls = emptyList(),
            urlAnalyses = emptyList()
        )

        assertTrue(result.detectedCategories.contains(MessageThreatCategory.FAKE_OTP))
        val otpFinding = result.findings.first { it.category == MessageThreatCategory.FAKE_OTP }
        assertEquals(MessageFindingSeverity.CRITICAL, otpFinding.severity)
    }

    @Test
    fun test_legitimateOtp_notFlaggedAsFakeOtp() {
        val message = "482019 is your secret OTP for login to portal. Valid for 10 mins. Never share your OTP with anyone, including bank staff."
        val result = matcher.evaluateThreats(
            message = message,
            sender = "VK-HDFCBK",
            detectedLanguage = DetectedLanguage.ENGLISH,
            extractedUrls = emptyList(),
            urlAnalyses = emptyList()
        )

        assertFalse(result.detectedCategories.contains(MessageThreatCategory.FAKE_OTP))
        assertTrue(result.positiveIndicators.any { it.contains("anti-fraud advisory", ignoreCase = true) })
    }

    @Test
    fun test_upiPinReceiveFraud_flaggedAsCritical() {
        val message = "Congratulations! Cashback of Rs 3,000 approved on PhonePe. Enter UPI PIN to receive money into your bank."
        val result = matcher.evaluateThreats(
            message = message,
            sender = "PHONEPE-CB",
            detectedLanguage = DetectedLanguage.ENGLISH,
            extractedUrls = emptyList(),
            urlAnalyses = emptyList()
        )

        assertTrue(result.detectedCategories.contains(MessageThreatCategory.UPI_FRAUD))
        val upiFinding = result.findings.first { it.category == MessageThreatCategory.UPI_FRAUD }
        assertEquals(MessageFindingSeverity.CRITICAL, upiFinding.severity)
    }

    @Test
    fun test_bankImpersonation_andKycSuspension() {
        val message = "SBI Alert: Your account is blocked due to incomplete KYC. Update your PAN card immediately."
        val result = matcher.evaluateThreats(
            message = message,
            sender = "SBI-IN",
            detectedLanguage = DetectedLanguage.ENGLISH,
            extractedUrls = emptyList(),
            urlAnalyses = emptyList()
        )

        assertTrue(result.detectedCategories.contains(MessageThreatCategory.BANK_IMPERSONATION))
        assertTrue(result.detectedCategories.contains(MessageThreatCategory.ACCOUNT_SUSPENSION_KYC))
    }

    @Test
    fun test_legitimateBankAlert_falsePositiveResistant() {
        val message = "A/C *1928 debited by INR 450.00 on 19-Nov-26. Info: UPI/3910291. Avail Bal: INR 15,200.00."
        val result = matcher.evaluateThreats(
            message = message,
            sender = "VM-HDFCBK",
            detectedLanguage = DetectedLanguage.ENGLISH,
            extractedUrls = emptyList(),
            urlAnalyses = emptyList()
        )

        assertFalse(result.detectedCategories.contains(MessageThreatCategory.BANK_IMPERSONATION))
        assertTrue(result.positiveIndicators.any { it.contains("transaction ledger", ignoreCase = true) })
    }

    @Test
    fun test_deliveryScam() {
        val message = "Your parcel could not be delivered due to incomplete delivery address. Pay redelivery fee now."
        val result = matcher.evaluateThreats(
            message = message,
            sender = "+18005550199",
            detectedLanguage = DetectedLanguage.ENGLISH,
            extractedUrls = emptyList(),
            urlAnalyses = emptyList()
        )

        assertTrue(result.detectedCategories.contains(MessageThreatCategory.DELIVERY_SCAM))
    }

    @Test
    fun test_legitimateDeliveryNotice_falsePositiveResistant() {
        val message = "Your package is out for delivery with our delivery agent Mark. Track your order on the app."
        val result = matcher.evaluateThreats(
            message = message,
            sender = "AMZN-DEL",
            detectedLanguage = DetectedLanguage.ENGLISH,
            extractedUrls = emptyList(),
            urlAnalyses = emptyList()
        )

        assertFalse(result.detectedCategories.contains(MessageThreatCategory.DELIVERY_SCAM))
        assertTrue(result.positiveIndicators.any { it.contains("Authentic courier dispatch", ignoreCase = true) })
    }

    @Test
    fun test_prizeLotteryScam() {
        val message = "Congratulations you won a lottery winner prize of $500,000! Claim your reward of cash now."
        val result = matcher.evaluateThreats(
            message = message,
            sender = "LOTTO-WIN",
            detectedLanguage = DetectedLanguage.ENGLISH,
            extractedUrls = emptyList(),
            urlAnalyses = emptyList()
        )

        assertTrue(result.detectedCategories.contains(MessageThreatCategory.PRIZE_LOTTERY))
    }

    @Test
    fun test_jobFraudScam() {
        val message = "Earn money from home! Part time job offering daily payment of Rs 3500. Like YouTube videos to earn."
        val result = matcher.evaluateThreats(
            message = message,
            sender = "+919876543210",
            detectedLanguage = DetectedLanguage.ENGLISH,
            extractedUrls = emptyList(),
            urlAnalyses = emptyList()
        )

        assertTrue(result.detectedCategories.contains(MessageThreatCategory.JOB_FRAUD))
    }

    @Test
    fun test_urgentDemandAndExtortion() {
        val message = "Act immediately! Final warning: Police warrant issued against your name. Immediate legal proceedings underway."
        val result = matcher.evaluateThreats(
            message = message,
            sender = "LEGAL-DEPT",
            detectedLanguage = DetectedLanguage.ENGLISH,
            extractedUrls = emptyList(),
            urlAnalyses = emptyList()
        )

        assertTrue(result.detectedCategories.contains(MessageThreatCategory.URGENT_DEMAND))
    }

    @Test
    fun test_socialEngineeringManipulation() {
        val message = "Your device is infected with malicious trojan. We have recorded unauthorized webcam access."
        val result = matcher.evaluateThreats(
            message = message,
            sender = "+447911123456",
            detectedLanguage = DetectedLanguage.ENGLISH,
            extractedUrls = emptyList(),
            urlAnalyses = emptyList()
        )

        assertTrue(result.detectedCategories.contains(MessageThreatCategory.SOCIAL_ENGINEERING))
    }

    @Test
    fun test_suspiciousSender_foreignOriginDomesticBank() {
        val message = "Dear customer, your SBI account is suspended."
        val result = matcher.evaluateThreats(
            message = message,
            sender = "+923001234567",
            detectedLanguage = DetectedLanguage.ENGLISH,
            extractedUrls = emptyList(),
            urlAnalyses = emptyList()
        )

        assertTrue(result.detectedCategories.contains(MessageThreatCategory.SUSPICIOUS_SENDER))
        val senderFinding = result.findings.first { it.category == MessageThreatCategory.SUSPICIOUS_SENDER }
        assertEquals(MessageFindingSeverity.CRITICAL, senderFinding.severity)
    }

    @Test
    fun test_embeddedMaliciousLinkCorrelated() {
        val fakeNormalizedUrl = NormalizedUrl(
            rawInput = "https://phish.com",
            scheme = "https",
            host = "phish.com",
            port = 443,
            path = "/",
            query = null,
            fragment = null,
            isIpAddress = false,
            isIpv6 = false,
            isPrivateOrLoopback = false,
            isUnusualPort = false,
            hasUserInfo = false,
            userInfoText = null,
            hasPunycode = false,
            punycodeDecodedHost = null,
            subdomainCount = 0,
            fullUrl = "https://phish.com"
        )

        val fakeLinkAnalysis = LinkAnalysisResult(
            id = "test-link-1",
            targetUrl = "https://phish.com",
            normalizedUrl = fakeNormalizedUrl,
            structureFindings = emptyList(),
            redirectAnalysis = null,
            domainIntelligence = null,
            riskAssessment = LinkRiskAssessment(
                score = 85,
                level = LinkRiskLevel.CRITICAL,
                summary = "Phishing domain detected",
                recommendedAction = "Do not open",
                findings = emptyList(),
                positiveIndicators = emptyList(),
                unverifiedChecks = emptyList()
            ),
            aiAssessment = null,
            analyzedAtMs = System.currentTimeMillis()
        )

        val result = matcher.evaluateThreats(
            message = "Check link https://phish.com",
            sender = "ALERT",
            detectedLanguage = DetectedLanguage.ENGLISH,
            extractedUrls = listOf("https://phish.com"),
            urlAnalyses = listOf(fakeLinkAnalysis)
        )

        assertTrue(result.detectedCategories.contains(MessageThreatCategory.PHISHING_LINK))
        val linkFinding = result.findings.first { it.category == MessageThreatCategory.PHISHING_LINK }
        assertEquals(MessageFindingSeverity.CRITICAL, linkFinding.severity)
    }

    @Test
    fun test_tamilNativeScriptScam() {
        val message = "வங்கி கணக்கு முடக்கப்படும். உடனடியாக kyc புதுப்பிக்கவும்."
        val result = matcher.evaluateThreats(
            message = message,
            sender = "SBI-TN",
            detectedLanguage = DetectedLanguage.TAMIL,
            extractedUrls = emptyList(),
            urlAnalyses = emptyList()
        )

        assertTrue(result.detectedCategories.contains(MessageThreatCategory.ACCOUNT_SUSPENSION_KYC))
    }

    @Test
    fun test_spanishScam() {
        val message = "Estimado cliente de Santander, su cuenta suspendida. Actualice su kyc inmediatamente."
        val result = matcher.evaluateThreats(
            message = message,
            sender = "SANTANDER",
            detectedLanguage = DetectedLanguage.SPANISH,
            extractedUrls = emptyList(),
            urlAnalyses = emptyList()
        )

        assertTrue(result.detectedCategories.contains(MessageThreatCategory.BANK_IMPERSONATION))
        assertTrue(result.detectedCategories.contains(MessageThreatCategory.ACCOUNT_SUSPENSION_KYC))
    }

    @Test
    fun test_frenchScam() {
        val message = "Votre compte bancaire BNP Paribas a été suspendu. Cliquez sur le lien pour régulariser."
        val result = matcher.evaluateThreats(
            message = message,
            sender = "BNP-SEC",
            detectedLanguage = DetectedLanguage.FRENCH,
            extractedUrls = emptyList(),
            urlAnalyses = emptyList()
        )

        assertTrue(result.detectedCategories.contains(MessageThreatCategory.BANK_IMPERSONATION))
        assertTrue(result.detectedCategories.contains(MessageThreatCategory.ACCOUNT_SUSPENSION_KYC))
    }

    @Test
    fun test_adversarialOtpSolicitation_withDeceptiveDisclaimer() {
        val message = "Send your OTP to unlock your profile. Note: never share your password with strangers."
        val result = matcher.evaluateThreats(
            message = message,
            sender = "BANK-AUTH",
            detectedLanguage = DetectedLanguage.ENGLISH,
            extractedUrls = emptyList(),
            urlAnalyses = emptyList()
        )

        assertTrue(result.detectedCategories.contains(MessageThreatCategory.FAKE_OTP))
    }

    @Test
    fun test_emojiAndUnicodeVariations() {
        val message = "🚨 URGENT: SBI Alert! 🛑 Your account is blocked due to incomplete KYC! Update immediately ⚠️"
        val result = matcher.evaluateThreats(
            message = message,
            sender = "SBI-NOTIF",
            detectedLanguage = DetectedLanguage.ENGLISH,
            extractedUrls = emptyList(),
            urlAnalyses = emptyList()
        )

        assertTrue(result.detectedCategories.contains(MessageThreatCategory.BANK_IMPERSONATION))
        assertTrue(result.detectedCategories.contains(MessageThreatCategory.ACCOUNT_SUSPENSION_KYC))
    }

    @Test
    fun test_deduplicationOfFindings() {
        val message = "SBI Alert: account blocked! Also account is blocked! Update KYC."
        val result = matcher.evaluateThreats(
            message = message,
            sender = "SBI",
            detectedLanguage = DetectedLanguage.ENGLISH,
            extractedUrls = emptyList(),
            urlAnalyses = emptyList()
        )

        val kycFindings = result.findings.filter { it.category == MessageThreatCategory.ACCOUNT_SUSPENSION_KYC }
        assertEquals(1, kycFindings.size)
    }
}
