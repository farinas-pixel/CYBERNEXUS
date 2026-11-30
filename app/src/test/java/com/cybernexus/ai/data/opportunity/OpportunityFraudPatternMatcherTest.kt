package com.cybernexus.ai.data.opportunity

import com.cybernexus.ai.data.opportunity.analyzer.OpportunityFraudPatternMatcher
import com.cybernexus.ai.data.opportunity.analyzer.OpportunityTextExtractor
import com.cybernexus.ai.domain.link.model.FindingSeverity
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult
import com.cybernexus.ai.domain.link.model.LinkRiskAssessment
import com.cybernexus.ai.domain.link.model.LinkRiskLevel
import com.cybernexus.ai.domain.link.model.NormalizedUrl
import com.cybernexus.ai.domain.opportunity.model.OpportunityFindingSeverity
import com.cybernexus.ai.domain.opportunity.model.OpportunityFraudCategory
import com.cybernexus.ai.domain.qr.model.ParsedQrPayload
import com.cybernexus.ai.domain.qr.model.QrAnalysisResult
import com.cybernexus.ai.domain.qr.model.QrPayloadType
import com.cybernexus.ai.domain.qr.model.QrRiskAssessment
import com.cybernexus.ai.domain.qr.model.QrRiskLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class OpportunityFraudPatternMatcherTest {

    private lateinit var matcher: OpportunityFraudPatternMatcher
    private lateinit var extractor: OpportunityTextExtractor

    @Before
    fun setUp() {
        matcher = OpportunityFraudPatternMatcher()
        extractor = OpportunityTextExtractor()
    }

    @Test
    fun evaluate_guaranteedReturnsAndPonzi_detectedAsCritical() {
        val pitch = "Invest with Apex Capital! 100% guaranteed risk-free return of 50% daily profit. Double your money in 48 hours."
        val extracted = extractor.extract(pitch)
        val result = matcher.evaluate(pitch, "Apex Capital", extracted, emptyList())

        assertTrue(result.detectedCategories.contains(OpportunityFraudCategory.PONZI_INVESTMENT_FRAUD))
        val ponziFinding = result.findings.first { it.category == OpportunityFraudCategory.PONZI_INVESTMENT_FRAUD }
        assertEquals(OpportunityFindingSeverity.CRITICAL, ponziFinding.severity)
        assertTrue(ponziFinding.riskContribution >= 50)
    }

    @Test
    fun evaluate_referralDrivenInvestment_detectedAsHigh() {
        val pitch = "Earn on every investor you bring to our high-frequency trading platform. Multi-tier investment referral program."
        val extracted = extractor.extract(pitch)
        val result = matcher.evaluate(pitch, "Quant Trader", extracted, emptyList())

        assertTrue(result.detectedCategories.contains(OpportunityFraudCategory.PONZI_INVESTMENT_FRAUD))
        assertTrue(result.findings.any { it.severity == OpportunityFindingSeverity.HIGH })
    }

    @Test
    fun evaluate_advanceFeeEmployment_upfrontRegistrationAndEquipmentDeposit() {
        val pitch = "Congratulations on your job offer! A refundable equipment deposit of $250 and registration fee of $50 is required before shipping your work laptop."
        val extracted = extractor.extract(pitch)
        val result = matcher.evaluate(pitch, "Tech Logistics", extracted, emptyList())

        assertTrue(result.detectedCategories.contains(OpportunityFraudCategory.ADVANCE_FEE_EMPLOYMENT))
        val feeFinding = result.findings.first { it.category == OpportunityFraudCategory.ADVANCE_FEE_EMPLOYMENT }
        assertEquals(OpportunityFindingSeverity.CRITICAL, feeFinding.severity)
    }

    @Test
    fun evaluate_fakeCheckVendorEquipmentScam_detectedAsCritical() {
        val pitch = "We will send you a check to purchase equipment from our approved vendor. Deposit the check and wire the remaining funds back."
        val extracted = extractor.extract(pitch)
        val result = matcher.evaluate(pitch, "Apex Global", extracted, emptyList())

        assertTrue(result.detectedCategories.contains(OpportunityFraudCategory.ADVANCE_FEE_EMPLOYMENT))
        val checkFinding = result.findings.first { it.title.contains("Fake Check") }
        assertEquals(OpportunityFindingSeverity.CRITICAL, checkFinding.severity)
    }

    @Test
    fun evaluate_giftCardPaymentRequirement_detectedAsCritical() {
        val pitch = "To complete your remote onboarding verification, purchase an Apple gift card of $100 and send photos of the back."
        val extracted = extractor.extract(pitch)
        val result = matcher.evaluate(pitch, "HR Verification", extracted, emptyList())

        assertTrue(result.detectedCategories.contains(OpportunityFraudCategory.ADVANCE_FEE_EMPLOYMENT))
        val gcFinding = result.findings.first { it.title.contains("Gift Card") }
        assertEquals(OpportunityFindingSeverity.CRITICAL, gcFinding.severity)
    }

    @Test
    fun evaluate_mlmPyramidScheme_detectedAsCritical() {
        val pitch = "Join our network! Recruit 3 people to unlock downline commission and binary matrix bonuses. Primary income comes from recruiting new distributors."
        val extracted = extractor.extract(pitch)
        val result = matcher.evaluate(pitch, "Matrix Wealth", extracted, emptyList())

        assertTrue(result.detectedCategories.contains(OpportunityFraudCategory.MLM_PYRAMID_SCHEME))
        val mlmFinding = result.findings.first { it.category == OpportunityFraudCategory.MLM_PYRAMID_SCHEME }
        assertEquals(OpportunityFindingSeverity.CRITICAL, mlmFinding.severity)
    }

    @Test
    fun evaluate_legitimateEmployeeReferralBonus_notFlaggedAsMlm() {
        val pitch = """
            We are hiring software engineers at Google LLC.
            Current staff are eligible for our standard employee referral bonus of $2,000 for each qualified hire.
            Technical interview rounds required. Health insurance and 401(k) included.
        """.trimIndent()
        val extracted = extractor.extract(pitch, "Google LLC")
        val result = matcher.evaluate(pitch, "Google LLC", extracted, emptyList())

        assertFalse(result.detectedCategories.contains(OpportunityFraudCategory.MLM_PYRAMID_SCHEME))
        assertTrue(result.positiveIndicators.any { it.contains("interview") || it.contains("benefits") })
    }

    @Test
    fun evaluate_enterpriseImpersonation_majorCompanyOnFreeWebmail() {
        val pitch = "I am a Senior Recruiter at Microsoft Corporation. Send your resume to microsoft.recruitment.team@gmail.com."
        val extracted = extractor.extract(pitch, "Microsoft")
        val result = matcher.evaluate(pitch, "Microsoft", extracted, emptyList())

        assertTrue(result.detectedCategories.contains(OpportunityFraudCategory.IDENTITY_IMPERSONATION))
        val impersonationFinding = result.findings.first { it.title.contains("Enterprise Impersonation") }
        assertEquals(OpportunityFindingSeverity.CRITICAL, impersonationFinding.severity)
    }

    @Test
    fun evaluate_disposableRecruiterEmail_detectedAsHigh() {
        val pitch = "Apply for our remote data role by sending details to jobs-fast@tempmail.com."
        val extracted = extractor.extract(pitch)
        val result = matcher.evaluate(pitch, null, extracted, emptyList())

        assertTrue(result.detectedCategories.contains(OpportunityFraudCategory.IDENTITY_IMPERSONATION))
        assertTrue(result.findings.any { it.title.contains("Disposable") && it.severity == OpportunityFindingSeverity.HIGH })
    }

    @Test
    fun evaluate_recruiterDomainMismatch() {
        val pitch = "Official position at Amazon Web Services. Recruiter email: careers@amazon-global-portal-jobs.xyz."
        val extracted = extractor.extract(pitch, "Amazon Web Services")
        val result = matcher.evaluate(pitch, "Amazon Web Services", extracted, emptyList())

        assertTrue(result.detectedCategories.contains(OpportunityFraudCategory.IDENTITY_IMPERSONATION))
        assertTrue(result.findings.any { it.title.contains("Mismatch") })
    }

    @Test
    fun evaluate_offPlatformRedirection_telegramPressure() {
        val pitch = "Urgent opening for Executive Assistant! Do not apply on portal, contact hiring manager on Telegram @ApexManager for instant interview."
        val extracted = extractor.extract(pitch)
        val result = matcher.evaluate(pitch, "Apex Executive", extracted, emptyList())

        assertTrue(result.detectedCategories.contains(OpportunityFraudCategory.OFF_PLATFORM_REDIRECTION))
        assertTrue(result.findings.any { it.category == OpportunityFraudCategory.OFF_PLATFORM_REDIRECTION })
    }

    @Test
    fun evaluate_taskScamAndAccountTopUp_detectedAsCritical() {
        val pitch = "Earn $300 daily! Like YouTube videos and rate 5-star apps. Top up your account with $50 to unlock next VIP mission and withdraw your earnings."
        val extracted = extractor.extract(pitch)
        val result = matcher.evaluate(pitch, "Media Boost", extracted, emptyList())

        assertTrue(result.detectedCategories.contains(OpportunityFraudCategory.TASK_REVIEW_MANIPULATION))
        val taskFinding = result.findings.first { it.category == OpportunityFraudCategory.TASK_REVIEW_MANIPULATION }
        assertEquals(OpportunityFindingSeverity.CRITICAL, taskFinding.severity)
    }

    @Test
    fun evaluate_legitimateCorporateOffer_activatesGuardrailsWithoutCriticalFindings() {
        val pitch = """
            We are pleased to extend an offer for Senior Cloud Engineer at Oracle Corporation.
            Annual base salary: $155,000 with 401(k) matching, health insurance, and 20 days paid time off.
            This offer is contingent upon passing our standard technical interview and background check.
            No fees will ever be requested during recruitment.
            Contact: hr-talent@oracle.com.
        """.trimIndent()
        val extracted = extractor.extract(pitch, "Oracle Corporation")
        val result = matcher.evaluate(pitch, "Oracle Corporation", extracted, emptyList())

        assertFalse(result.detectedCategories.contains(OpportunityFraudCategory.PONZI_INVESTMENT_FRAUD))
        assertFalse(result.detectedCategories.contains(OpportunityFraudCategory.ADVANCE_FEE_EMPLOYMENT))
        assertFalse(result.detectedCategories.contains(OpportunityFraudCategory.TASK_REVIEW_MANIPULATION))
        assertFalse(result.detectedCategories.contains(OpportunityFraudCategory.IDENTITY_IMPERSONATION))
        assertTrue(result.positiveIndicators.any { it.contains("corroborates") })
        assertTrue(result.positiveIndicators.size >= 2)
    }

    @Test
    fun evaluate_googleLlc_corroboratesDomainWithoutMismatch() {
        val pitch = "We are hiring engineers at Google LLC. Apply to recruiting@google.com."
        val extracted = extractor.extract(pitch, "Google LLC")
        val result = matcher.evaluate(pitch, "Google LLC", extracted, emptyList())

        assertFalse(result.findings.any { it.title.contains("Mismatch") })
        assertTrue(result.positiveIndicators.any { it.contains("directly corroborates") })
    }

    @Test
    fun evaluate_dynamicUnrealisticReturns_detectedAsCriticalPonzi() {
        val pitch = "Invest $1,000 for a guaranteed 5% daily return on our automated fund."
        val extracted = extractor.extract(pitch)
        val result = matcher.evaluate(pitch, "Alpha Fund", extracted, emptyList())

        assertTrue(result.detectedCategories.contains(OpportunityFraudCategory.PONZI_INVESTMENT_FRAUD))
        val ponzi = result.findings.first { it.category == OpportunityFraudCategory.PONZI_INVESTMENT_FRAUD }
        assertEquals(OpportunityFindingSeverity.CRITICAL, ponzi.severity)
    }

    @Test
    fun evaluate_maliciousQrPayloadFromQrShield_integratedIntoFindings() {
        val pitch = "Scan the QR code to process your registration payment."
        val extracted = extractor.extract(pitch)

        val criticalQrResult = QrAnalysisResult(
            id = "qr-crit-1",
            parsedPayload = ParsedQrPayload(
                rawPayload = "upi://pay?pa=fake@upi&am=500",
                payloadType = QrPayloadType.UPI_PAYMENT,
                normalizedContent = "upi://pay?pa=fake@upi&am=500"
            ),
            urlAnalyses = emptyList(),
            findings = emptyList(),
            riskAssessment = QrRiskAssessment(
                score = 88,
                level = QrRiskLevel.CRITICAL,
                summary = "Critical malicious QR trigger",
                recommendedAction = "Block",
                findings = emptyList(),
                positiveIndicators = emptyList(),
                threatCategoriesDetected = emptySet()
            ),
            aiAssessment = null,
            analyzedAtMs = System.currentTimeMillis()
        )

        val result = matcher.evaluate(pitch, null, extracted, emptyList(), listOf(criticalQrResult))
        assertTrue(result.findings.any { it.title.contains("Critical Malicious QR") && it.severity == OpportunityFindingSeverity.CRITICAL })
    }

    @Test
    fun evaluate_anonymousRecruiterWithoutOrganization_detectedAsUnverifiedIdentity() {
        val pitch = "Urgent online vacancies! Earn $500 per day working 2 hours from home. Message recruiter on WhatsApp."
        val extracted = extractor.extract(pitch)
        val result = matcher.evaluate(pitch, null, extracted, emptyList())

        assertTrue(result.findings.any { it.title.contains("Unverified Anonymous Recruiter Identity") })
    }

    @Test
    fun evaluate_upiFeeDemandForCandidateOnboarding_detectedAsHigh() {
        val pitch = "Congratulations on being selected! Transfer your $50 registration fee via UPI to hr@okhdfcbank."
        val extracted = extractor.extract(pitch)
        val result = matcher.evaluate(pitch, "Fast Hire", extracted, emptyList())

        assertTrue(result.findings.any { it.title.contains("UPI Payment Demanded") && it.severity == OpportunityFindingSeverity.HIGH })
    }

    @Test
    fun evaluate_maliciousUrlFromLinkIntelligence_integratedIntoFindings() {
        val pitch = "Check out our company portal: https://phishing-login.com"
        val extracted = extractor.extract(pitch)

        val fakeCriticalLinkResult = LinkAnalysisResult(
            id = "test-1",
            targetUrl = "https://phishing-login.com",
            normalizedUrl = NormalizedUrl(
                rawInput = "https://phishing-login.com",
                scheme = "https",
                host = "phishing-login.com",
                port = 443,
                path = "",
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
                subdomainCount = 1,
                fullUrl = "https://phishing-login.com"
            ),
            structureFindings = emptyList(),
            redirectAnalysis = null,
            domainIntelligence = null,
            riskAssessment = LinkRiskAssessment(
                score = 90,
                level = LinkRiskLevel.CRITICAL,
                summary = "Active credential phishing",
                recommendedAction = "Block",
                findings = emptyList(),
                positiveIndicators = emptyList(),
                unverifiedChecks = emptyList()
            ),
            aiAssessment = null,
            analyzedAtMs = System.currentTimeMillis()
        )

        val result = matcher.evaluate(pitch, null, extracted, listOf(fakeCriticalLinkResult))
        assertTrue(result.findings.any { it.title.contains("Critical Phishing") && it.severity == OpportunityFindingSeverity.CRITICAL })
    }

    @Test
    fun evaluate_findingsDeduplication() {
        val pitch = "100% guaranteed profit! Double your money. 100% guaranteed profit! Double your money."
        val extracted = extractor.extract(pitch)
        val result = matcher.evaluate(pitch, null, extracted, emptyList())

        // Multiple repeated occurrences should not duplicate the exact same finding title/category
        val ponziFindings = result.findings.filter { it.category == OpportunityFraudCategory.PONZI_INVESTMENT_FRAUD }
        assertEquals(1, ponziFindings.size)
    }
}
