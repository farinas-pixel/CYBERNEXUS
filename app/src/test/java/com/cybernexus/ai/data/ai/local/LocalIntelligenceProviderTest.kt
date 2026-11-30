package com.cybernexus.ai.data.ai.local

import com.cybernexus.ai.domain.ai.model.AiRequest
import com.cybernexus.ai.domain.ai.model.AiResponseStatus
import com.cybernexus.ai.domain.ai.model.AiTaskCategory
import com.cybernexus.ai.domain.ai.model.ProviderType
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalIntelligenceProviderTest {

    private val provider = LocalIntelligenceProviderImpl()

    @Test
    fun test_providerMetadata() {
        assertEquals(ProviderType.LOCAL, provider.type)
        assertEquals("CYBERNEXUS Offline Heuristics Engine", provider.name)
        assertTrue(provider.capabilities.isOfflineCapable)
        assertEquals(64, provider.getActiveRuleCount())
    }

    @Test
    fun test_analyzeUrl_flagsHomographPunycode() = runBlocking {
        val request = AiRequest(
            taskCategory = AiTaskCategory.LINK,
            inputContent = "https://xn--pypal-4ve.com/login"
        )
        val response = provider.execute(request)

        assertEquals(AiResponseStatus.SUCCESS, response.status)
        assertNotNull(response.resultContent)
        assertTrue(response.resultContent!!.contains("Punycode / Homograph"))
        assertTrue(response.confidenceScore >= 0.40f)
    }

    @Test
    fun test_analyzeUrl_flagsDirectIpHost() = runBlocking {
        val request = AiRequest(
            taskCategory = AiTaskCategory.LINK,
            inputContent = "http://198.51.100.22/verify.php"
        )
        val response = provider.execute(request)

        assertEquals(AiResponseStatus.SUCCESS, response.status)
        assertTrue(response.resultContent!!.contains("Direct IP address"))
    }

    @Test
    fun test_analyzeUrl_safeDomain() = runBlocking {
        val request = AiRequest(
            taskCategory = AiTaskCategory.LINK,
            inputContent = "https://cybernexus.ai/about"
        )
        val response = provider.execute(request)

        assertEquals(AiResponseStatus.SUCCESS, response.status)
        assertTrue(response.resultContent!!.contains("VERIFIED SAFE"))
    }

    @Test
    fun test_analyzeMessage_flagsSmishing() = runBlocking {
        val request = AiRequest(
            taskCategory = AiTaskCategory.MESSAGE,
            inputContent = "Urgent action required! Your account suspended within 24 hours. Click link to unlock."
        )
        val response = provider.execute(request)

        assertEquals(AiResponseStatus.SUCCESS, response.status)
        assertTrue(response.resultContent!!.contains("SMISHING THREAT IDENTIFIED"))
    }

    @Test
    fun test_analyzeQr_flagsTelephonyIntent() = runBlocking {
        val request = AiRequest(
            taskCategory = AiTaskCategory.QR,
            inputContent = "SMSTO:+15551234567:PAY NOW"
        )
        val response = provider.execute(request)

        assertEquals(AiResponseStatus.SUCCESS, response.status)
        assertTrue(response.resultContent!!.contains("QUISHING ALERT"))
    }

    @Test
    fun test_analyzeOpportunity_flagsPonziSignatures() = runBlocking {
        val request = AiRequest(
            taskCategory = AiTaskCategory.OPPORTUNITY,
            inputContent = "Invest today! 100% guaranteed risk free return with 500% daily profit!"
        )
        val response = provider.execute(request)

        assertEquals(AiResponseStatus.SUCCESS, response.status)
        assertTrue(response.resultContent!!.contains("HIGH FRAUD RISK"))
    }

    @Test
    fun test_generateAssistantResponse_providesHygieneGuidance() = runBlocking {
        val request = AiRequest(
            taskCategory = AiTaskCategory.ASSISTANT,
            inputContent = "How do I defend against phishing?"
        )
        val response = provider.execute(request)

        assertEquals(AiResponseStatus.SUCCESS, response.status)
        assertTrue(response.resultContent!!.contains("Phishing attacks use deceptive communications"))
    }
}
